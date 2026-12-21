import argparse
import json
import re
import subprocess
import sys
import tempfile
import xml.etree.ElementTree as ET
from pathlib import Path

from PIL import Image, ImageChops, ImageDraw, ImageFilter

HERE = Path(__file__).resolve().parent
REPO = HERE.parents[3]
RES = REPO / 'src/main/resources'
ICONS = RES / 'META-INF/resources/icons'
MENU = RES / 'io/jmix/uisamples/menu/uisamples-menu.xml'
VIEWS = RES / 'io/jmix/uisamples/view/flowui'
MNS = '{io/jmix/uisamples/menu/uisamples-menu.xsd}'
ONS = '{io/jmix/uisamples/view/overview-page.xsd}'
THEMES = ['lumo', 'aura']
SURFACE = {'lumo': (255, 255, 255), 'aura': (242, 244, 246)}
CYCLE = ['grey', 'blue', 'green', 'purple', 'red', 'yellow', 'orange']
SIZE = (612, 320)
PANEL_OFFSET = (-17, 0)
PANEL_BOTTOM = 303
BOX = (55, 38, 557, 282)
SRC = re.compile(r'icons/([^/]+)/\{themeId\}/([^/]+)\.png$')


def card_positions():
    positions = {}
    for ov in ET.parse(MENU).getroot().iter(MNS + 'overview'):
        for pos, sample in enumerate(ET.parse(VIEWS / ov.get('location')).getroot().iter(ONS + 'sample'), 1):
            image = sample.find(ONS + 'image')
            m = SRC.match(image.get('src', '')) if image is not None else None
            if m:
                positions[f'{m.group(1)}/{m.group(2)}'] = pos
    return positions


def trim(im, bg, bleed, margin=28):
    diff = ImageChops.difference(im, Image.new('RGB', im.size, bg)).convert('L')
    bbox = diff.point(lambda v: 255 if v > 10 else 0).getbbox()
    if not bbox:
        return im, (0, 0, 0, 0)
    x0, y0, x1, y1 = bbox
    box = (max(0, x0 - margin), max(0, y0 - margin), min(im.width, x1 + margin),
           im.height if bleed else min(im.height, y1 + margin))
    return im.crop(box), (x0 - box[0], y0 - box[1], box[2] - x1, 0 if bleed else box[3] - y1)


def feather_mask(size, margins, limit=12):
    w, h = size
    mask = Image.new('L', size, 255)
    px = mask.load()
    left, top, right, bottom = (min(m, limit) for m in margins)
    for y in range(h):
        for x in range(w):
            k = 1.0
            if left and x < left:
                k = min(k, (x + 1) / (left + 1))
            if right and x >= w - right:
                k = min(k, (w - x) / (right + 1))
            if top and y < top:
                k = min(k, (y + 1) / (top + 1))
            if bottom and y >= h - bottom:
                k = min(k, (h - y) / (bottom + 1))
            if k < 1.0:
                px[x, y] = round(255 * k)
    return mask


def compose(raw, colour, target, bg, bleed=False, max_scale=0.72):
    canvas = Image.open(ICONS / f'backgrounds/{colour}.png').convert('RGBA')
    layer = Image.new('RGBA', canvas.size, (0, 0, 0, 0))
    layer.paste(Image.open(ICONS / 'backgrounds/panel.png').convert('RGBA'), PANEL_OFFSET)
    canvas.alpha_composite(layer)
    white = layer.convert('RGB').point(lambda v: 255 if v == 255 else 0).convert('L').point(lambda v: 255 if v == 255 else 0)
    panel_mask = ImageChops.multiply(white, layer.getchannel('A'))

    content, margins = trim(Image.open(raw).convert('RGB'), bg, bleed)
    bw, bh = BOX[2] - BOX[0], BOX[3] - BOX[1]
    if bleed:
        scale = min(bw / content.width, max_scale)
        content = content.crop((0, 0, content.width, min(content.height, int((PANEL_BOTTOM - BOX[1]) / scale) + 2)))
    else:
        scale = min(bw / content.width, bh / content.height, max_scale)
    content = content.resize((max(1, round(content.width * scale)), max(1, round(content.height * scale))), Image.LANCZOS)
    x = BOX[0] + (bw - content.width) // 2
    y = BOX[1] if bleed else BOX[1] + (bh - content.height) // 2

    canvas.paste(Image.new('RGB', canvas.size, bg), (0, 0), panel_mask)
    layer = Image.new('L', canvas.size, 0)
    layer.paste(feather_mask(content.size, [round(m * scale) for m in margins]), (x, y))
    placed = Image.new('RGB', canvas.size, bg)
    placed.paste(content, (x, y))
    canvas.paste(placed, (0, 0), ImageChops.multiply(layer, panel_mask))
    target.parent.mkdir(parents=True, exist_ok=True)
    canvas.save(target, optimize=True)


def detect_panel(path):
    im = Image.open(path).convert('RGBA')
    px = im.load()
    w, h = im.size
    white = lambda p: p[3] == 255 and min(p[:3]) >= 252
    first = lambda seq: next((i for i, p in enumerate(seq) if white(p)), None)
    xs, ys = [], []
    for y in range(int(h * 0.3), int(h * 0.7), 6):
        row = [px[x, y] for x in range(w)]
        if first(row) is not None:
            xs.append((first(row), w - first(row[::-1])))
    for x in range(int(w * 0.3), int(w * 0.7), 6):
        col = [px[x, y] for y in range(h)]
        if first(col) is not None:
            ys.append((first(col), h - first(col[::-1])))
    med = lambda v: sorted(v)[len(v) // 2]
    return med([a for a, _ in xs]), med([a for a, _ in ys]), med([b for _, b in xs]), med([b for _, b in ys])


def compose_template(raw, template, target, crop, bg, panel=None, radius=16):
    canvas = Image.open(template).convert('RGBA')
    x0, y0, x1, y1 = panel or detect_panel(template)
    cx, cy, cw = crop
    ch = cw * (y1 - y0) / (x1 - x0)
    box = [round(v * 2) for v in (cx, cy, cx + cw, cy + ch)]
    shot = Image.open(raw).convert('RGB')
    part = Image.new('RGB', (box[2] - box[0], box[3] - box[1]), bg)
    part.paste(shot.crop((max(0, box[0]), max(0, box[1]), min(shot.width, box[2]), min(shot.height, box[3]))),
               (max(0, -box[0]), max(0, -box[1])))
    layer = Image.new('RGBA', canvas.size, (0, 0, 0, 0))
    layer.paste(part.resize((x1 - x0, y1 - y0), Image.LANCZOS).convert('RGBA'), (x0, y0))
    mask = Image.new('L', canvas.size, 0)
    ImageDraw.Draw(mask).rounded_rectangle((x0, y0, x1 - 1, y1 - 1), radius=radius, fill=255)
    canvas.paste(layer, (0, 0), mask)
    target.parent.mkdir(parents=True, exist_ok=True)
    canvas.save(target, optimize=True)


def drop_shadow(canvas, box, radius, alpha, blur, offset):
    x0, y0, x1, y1 = box
    shadow = Image.new('L', canvas.size, 0)
    ImageDraw.Draw(shadow).rounded_rectangle((x0, y0 + offset, x1, y1 + offset), radius=radius, fill=alpha)
    tint = Image.new('RGBA', canvas.size, (40, 52, 90, 0))
    tint.putalpha(shadow.filter(ImageFilter.GaussianBlur(blur)))
    return Image.alpha_composite(canvas, tint)


def compose_floating(raw, colour, target, crop, rect, bg, radius=12):
    canvas = Image.open(ICONS / f'backgrounds/{colour}.png').convert('RGBA')
    x0, y0, x1, y1 = rect
    cx, cy, cw, ch = crop
    shot = Image.open(raw).convert('RGB')
    part = Image.new('RGB', (round(cw * 2), round(ch * 2)), bg)
    part.paste(shot.crop((round(cx * 2), round(cy * 2), round((cx + cw) * 2), round((cy + ch) * 2))), (0, 0))
    canvas = drop_shadow(canvas, rect, radius, 90, 16, 8)
    layer = Image.new('RGBA', canvas.size, (0, 0, 0, 0))
    layer.paste(part.resize((x1 - x0, y1 - y0), Image.LANCZOS).convert('RGBA'), (x0, y0))
    mask = Image.new('L', canvas.size, 0)
    ImageDraw.Draw(mask).rounded_rectangle((x0, y0, x1 - 1, y1 - 1), radius=radius, fill=255)
    canvas.paste(layer, (0, 0), mask)
    target.parent.mkdir(parents=True, exist_ok=True)
    canvas.save(target, optimize=True)


def overlay(raw, target, width, at):
    canvas = Image.open(target).convert('RGBA')
    alpha = canvas.getchannel('A')
    note = Image.open(raw).convert('RGBA')
    note = note.resize((width, round(note.height * width / note.width)), Image.LANCZOS)
    x, y = at
    canvas = drop_shadow(canvas, (x, y, x + note.width, y + note.height), 8, 80, 6, 3)
    mask = Image.new('L', note.size, 0)
    ImageDraw.Draw(mask).rounded_rectangle((0, 0, note.width - 1, note.height - 1), radius=7, fill=255)
    canvas.paste(note, (x, y), mask)
    canvas.putalpha(alpha)
    canvas.save(target, optimize=True)


def main():
    parser = argparse.ArgumentParser(description='Capture sample screenshots and compose overview card images.')
    parser.add_argument('--theme', choices=THEMES + ['all'], default='all')
    parser.add_argument('--only', default='', help='comma-separated card images, e.g. kanban/simple,layouts/stepper')
    parser.add_argument('--base', default='http://localhost:8080/ui-samples', help='running app URL')
    parser.add_argument('--raw', help='keep raw screenshots in this directory (<raw>/<theme>/)')
    parser.add_argument('--no-capture', action='store_true', help='compose from the screenshots already in --raw')
    args = parser.parse_args()

    cards = {c['image']: c for c in json.loads((HERE / 'cards.json').read_text())}
    positions = card_positions()
    for key in sorted(set(positions) - set(cards)):
        print(f'WARN  {key}: no entry in cards.json')
    only = [k for k in args.only.split(',') if k]
    for key in only:
        if key not in cards:
            sys.exit(f'unknown card image "{key}"')

    failed = False
    for theme in THEMES if args.theme == 'all' else [args.theme]:
        with tempfile.TemporaryDirectory() as tmp:
            raw_dir = Path(args.raw) / theme if args.raw else Path(tmp)
            if not args.no_capture:
                cmd = ['node', str(HERE / 'capture.mjs'), '--cards', str(HERE / 'cards.json'), '--theme', theme,
                       '--out', str(raw_dir), '--base', args.base, '--only', ','.join(only)]
                failed |= subprocess.run(cmd).returncode != 0
            overlays = []
            for raw in sorted(raw_dir.glob('*.png')):
                key = raw.stem.replace('__', '/')
                card = cards.get(key)
                if card is None or (only and key not in only and card.get('overlay', {}).get('on') not in only):
                    continue
                if 'overlay' in card:
                    overlays.append((raw, card['overlay']))
                    continue
                if key not in positions:
                    print(f'WARN  {key}: not used by any overview, skipped')
                    continue
                section, name = key.split('/')
                target = ICONS / section / theme / f'{name}.png'
                colour = CYCLE[(positions[key] - 1) % len(CYCLE)]
                bg = tuple(card.get('fill', SURFACE[theme]))
                if 'template' in card:
                    t = card['template']
                    compose_template(raw, ICONS / section / t.get('from', 'lumo') / f'{name}.png', target, t['crop'], bg, t.get('panel'))
                elif 'floating' in card:
                    compose_floating(raw, colour, target, card['floating']['crop'], card['floating']['rect'], bg)
                else:
                    compose(raw, colour, target, SURFACE[theme], card.get('bleed', False), card.get('maxScale', 0.72))
            for raw, o in overlays:
                section, name = o['on'].split('/')
                overlay(raw, ICONS / section / theme / f'{name}.png', o['width'], o['at'])
    sys.exit(1 if failed else 0)


if __name__ == '__main__':
    main()
