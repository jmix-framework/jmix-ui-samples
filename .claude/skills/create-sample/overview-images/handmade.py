import argparse
import subprocess
import sys

sys.dont_write_bytecode = True
import tempfile
from pathlib import Path

from PIL import Image, ImageChops, ImageDraw, ImageFilter

from overview_images import CYCLE, ICONS, SURFACE, card_positions

HERE = Path(__file__).resolve().parent
SS = 2
POSITIONS = card_positions()
THEME = 'aura'
RAW = None


def widget(name, scale, crop=None, trim=True, margin=0):
    im = Image.open(RAW / f'widget__{name}.png').convert('RGB')
    if crop:
        im = im.crop(crop)
    if trim:
        diff = ImageChops.difference(im, Image.new('RGB', im.size, SURFACE[THEME])).convert('L').point(lambda v: 255 if v > 6 else 0)
        bb = diff.getbbox()
        if bb:
            im = im.crop((max(0, bb[0] - margin), max(0, bb[1] - margin), min(im.width, bb[2] + margin), min(im.height, bb[3] + margin)))
    return im.resize((round(im.width * scale * SS), round(im.height * scale * SS)), Image.LANCZOS)


class Stage:
    def __init__(self, image):
        self.target = ICONS / (image.replace('/', f'/{THEME}/', 1) + '.png')
        colour = CYCLE[(POSITIONS[image] - 1) % len(CYCLE)]
        self.bg = Image.open(ICONS / f'backgrounds/{colour}.png').convert('RGBA')
        self.im = self.bg.resize((self.bg.width * SS, self.bg.height * SS), Image.LANCZOS)

    def card(self, x, y, w, h, fill=None, radius=10):
        fill = fill or SURFACE[THEME]
        x, y, w, h = [round(v * SS) for v in (x, y, w, h)]
        r = radius * SS
        shadow = Image.new('L', self.im.size, 0)
        ImageDraw.Draw(shadow).rounded_rectangle((x, y + 6 * SS, x + w, y + h + 6 * SS), radius=r, fill=70)
        shadow = shadow.filter(ImageFilter.GaussianBlur(12 * SS))
        tint = Image.new('RGBA', self.im.size, (60, 72, 110, 0))
        tint.putalpha(shadow)
        self.im = Image.alpha_composite(self.im, tint)
        mask = Image.new('L', self.im.size, 0)
        ImageDraw.Draw(mask).rounded_rectangle((x, y, x + w, y + h), radius=r, fill=255)
        self.im.paste(Image.new('RGBA', self.im.size, fill + (255,)), (0, 0), mask)
        return mask

    def put(self, img, x, y, clip=None):
        layer = Image.new('RGBA', self.im.size, (0, 0, 0, 0))
        layer.paste(img.convert('RGBA'), (round(x * SS), round(y * SS)))
        if clip is not None:
            layer.putalpha(ImageChops.multiply(layer.getchannel('A'), clip))
        self.im = Image.alpha_composite(self.im, layer)

    def boxed(self, img, x, y, pad=14, radius=10, fill=None):
        w, h = img.width / SS, img.height / SS
        clip = self.card(x, y, w + 2 * pad, h + 2 * pad, fill, radius)
        self.put(img, x + pad, y + pad, clip)

    def save(self):
        out = self.im.resize(self.bg.size, Image.LANCZOS)
        out.putalpha(ImageChops.multiply(out.getchannel('A'), self.bg.getchannel('A')))
        self.target.parent.mkdir(parents=True, exist_ok=True)
        out.save(self.target, optimize=True)


def interaction():
    s = Stage('components/interactionBackground')
    s.boxed(widget('radio', 0.74), 60, 30, pad=12)
    s.boxed(widget('checkbox', 0.95), 40, 128, pad=14)
    s.boxed(widget('tabs', 0.66, crop=(0, 0, 440, 80)), 290, 112, pad=12)
    s.boxed(widget('buttons', 0.74), 92, 212, pad=16)
    s.save()

def visualization():
    s = Stage('components/visualizationBackground')
    clip = s.card(34, 34, 544, 256)
    s.put(widget('badges', 0.8), 62, 64, clip)
    s.put(widget('icons', 0.8), 62, 132, clip)
    s.put(widget('progress', 0.42, trim=False), 62, 226, clip)
    s.save()

def input_fields():
    s = Stage('components/inputFieldsBackground')
    s.boxed(widget('textarea', 0.8, margin=2), 44, 26, pad=16)
    s.boxed(widget('password', 0.78, margin=2), 320, 24, pad=14)
    s.boxed(widget('upload', 0.72, margin=2), 214, 196, pad=14)
    s.save()

def combo_boxes():
    s = Stage('components/comboBoxesBackground')
    s.boxed(widget('entityCombobox', 0.68, crop=(0, 52, 420, 116), margin=2), 280, 64, pad=14)
    s.boxed(widget('combobox', 0.7, crop=(40, 40, 400, 360), margin=4), 30, 20, pad=10)
    s.boxed(widget('multiselect', 0.72, margin=2), 190, 204, pad=14)
    s.save()

def picker_fields():
    s = Stage('components/pickerFieldsBackground')
    clip = s.card(34, 28, 548, 264)
    for name, y in (('entityPicker', 52), ('valuePicker', 130), ('dateTime', 208)):
        img = widget(name, 0.74, trim=False)
        s.put(img, 308 - img.width / SS / 2, y, clip)
    s.save()

def lists_and_tables():
    s = Stage('components/listsAndTablesBackground')
    s.boxed(widget('grid', 0.6, crop=(0, 0, 740, 390), trim=False), 24, 22, pad=6)
    s.boxed(widget('listbox', 0.8, trim=False), 396, 44, pad=6)
    s.save()

def filtering_and_paging():
    s = Stage('components/filteringAndPagingBackground')
    s.boxed(widget('pagination', 0.5, crop=(0, 0, 600, 505), trim=False), 280, 20, pad=6)
    s.boxed(widget('propertyFilter', 0.56, trim=False), 30, 116, pad=16)
    s.save()

def vbox_and_hbox():
    s = Stage('layouts/vboxAndHbox')
    s.boxed(widget('hbox', 0.66, margin=2), 30, 182, pad=14)
    s.boxed(widget('vbox', 0.72, margin=2), 300, 26, pad=16)
    s.save()

def card():
    s = Stage('layouts/card')
    c = widget('card', 0.34, trim=False)
    s.boxed(c, 306 - c.width / SS / 2 - 6, 160 - c.height / SS / 2 - 6, pad=6)
    s.save()

def notifications():
    s = Stage('dialogsandnotifications/notifications')
    for name, x, y in (('nSuccess', 24, 60), ('nPrimary', 318, 118), ('nStandard', 262, 14),
                       ('nComponent', 112, 86), ('nMessage', 24, 176)):
        img = widget(name, 1.0, trim=False)
        clip = s.card(x, y, img.width / SS, img.height / SS, fill=(255, 255, 255), radius=44)
        s.put(img, x, y, clip)
    s.save()


COMPOSITES = [interaction, visualization, input_fields, combo_boxes, picker_fields, lists_and_tables,
              filtering_and_paging, vbox_and_hbox, card, notifications]


def main():
    global THEME, RAW
    parser = argparse.ArgumentParser(description='Draw the handmade overview cards from real widget screenshots.')
    parser.add_argument('--theme', default='aura', choices=list(SURFACE))
    parser.add_argument('--base', default='http://localhost:8080/ui-samples', help='running app URL')
    parser.add_argument('--raw', help='keep widget screenshots in this directory (<raw>/<theme>/)')
    parser.add_argument('--no-capture', action='store_true', help='compose from the screenshots already in --raw')
    args = parser.parse_args()
    THEME = args.theme
    with tempfile.TemporaryDirectory() as tmp:
        RAW = Path(args.raw) / THEME if args.raw else Path(tmp)
        if not args.no_capture:
            cmd = ['node', str(HERE / 'capture.mjs'), '--cards', str(HERE / 'handmade.json'), '--theme', THEME,
                   '--out', str(RAW), '--base', args.base]
            if subprocess.run(cmd).returncode != 0:
                sys.exit(1)
        for composite in COMPOSITES:
            composite()


if __name__ == '__main__':
    main()
