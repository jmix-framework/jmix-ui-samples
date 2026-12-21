import argparse
import re
import sys
import xml.etree.ElementTree as ET
from collections import Counter
from pathlib import Path

REPO = Path(__file__).resolve().parents[3]
RES = REPO / 'src/main/resources'
MENU = RES / 'io/jmix/uisamples/menu/uisamples-menu.xml'
VIEWS = RES / 'io/jmix/uisamples/view/flowui'
MAIN_OVERVIEW = RES / 'io/jmix/uisamples/view/sys/main/main-overview.xml'
STATIC = RES / 'META-INF/resources'
BUNDLES = {lang: RES / f'io/jmix/uisamples/messages_{lang}.properties' for lang in ('en', 'ru')}
APP_THEME = REPO / 'src/main/java/io/jmix/uisamples/theme/AppTheme.java'
THEME_ID = '{themeId}'
MNS = '{io/jmix/uisamples/menu/uisamples-menu.xsd}'
ONS = '{io/jmix/uisamples/view/overview-page.xsd}'

CYCLE = ['grey', 'blue', 'green', 'purple', 'red', 'yellow', 'orange']
PALETTE = {
    'grey': (244, 248, 254), 'blue': (233, 254, 254), 'green': (239, 254, 239),
    'purple': (251, 244, 254), 'red': (254, 244, 246), 'yellow': (253, 251, 232),
    'orange': (254, 249, 237),
}
IMAGE_SIZE = (612, 320)
THEMES = re.findall(r'^\s+[A-Z_]+\("([a-z]+)"', APP_THEME.read_text(encoding='utf-8'), re.M)

try:
    from PIL import Image
except ImportError:
    Image = None


def load_keys(path):
    keys = set()
    for line in path.read_text(encoding='utf-8').splitlines():
        m = re.match(r'\s*([^#!=:\s][^=:]*?)\s*[=:]', line)
        if m:
            keys.add(m.group(1))
    return keys


def visible(node):
    return node.get('isVisibleForProduction') != 'false'


def items_under(node):
    return [i for i in node.iter(MNS + 'item') if visible(i)]


def background_colour(path):
    im = Image.open(path).convert('RGBA')
    w, h = im.size
    px = im.load()
    border = [(x, y) for y in list(range(6)) + list(range(h - 6, h)) for x in range(0, w, 2)]
    border += [(x, y) for x in list(range(8)) + list(range(w - 8, w)) for y in range(0, h, 2)]
    opaque = Counter(px[x, y][:3] for x, y in border if px[x, y][3] == 255)
    if not opaque:
        return im.size, None
    r, g, b = opaque.most_common(1)[0][0]
    for name, (pr, pg, pb) in PALETTE.items():
        if abs(r - pr) <= 1 and abs(g - pg) <= 1 and abs(b - pb) <= 1:
            return im.size, name
    return im.size, None


class Report:
    def __init__(self):
        self.errors = 0
        self.warnings = 0
        self.lines = []

    def error(self, msg):
        self.errors += 1
        self.lines.append(f'  ERROR {msg}')

    def warn(self, msg):
        self.warnings += 1
        self.lines.append(f'  WARN  {msg}')


def check_card(pos, sample, oid, section_items, all_items, keys, rep):
    image = sample.find(ONS + 'image')
    texts = sample.findall(ONS + 'text')
    tags = sample.findall(ONS + 'tag')
    title = next((t for t in texts if t.get('component') == 'h4'), None)
    label = f'card {pos} "{title.get("message") if title is not None else "?"}"'
    expected = CYCLE[(pos - 1) % len(CYCLE)]
    routes = []

    if image is None:
        rep.error(f'{label}: no <image>')
    else:
        src = image.get('src', '')
        if THEME_ID not in src:
            rep.warn(f'{label}: image src has no {THEME_ID}, every theme shows the same picture')
        for theme in THEMES if THEME_ID in src else [None]:
            file = src.replace(THEME_ID, theme) if theme else src
            path = STATIC / file
            if not path.exists():
                rep.error(f'{label}: image {file} not found')
            elif Image is not None:
                size, colour = background_colour(path)
                if size != IMAGE_SIZE:
                    rep.error(f'{label}: image {file} is {size[0]}x{size[1]}, expected {IMAGE_SIZE[0]}x{IMAGE_SIZE[1]}')
                if colour is None:
                    rep.warn(f'{label}: image {file} is not on a palette background (icons/backgrounds/<colour>.png), expected {expected}')
                elif colour != expected:
                    rep.error(f'{label}: image {file} background is {colour}, expected {expected} for position {pos}')

    if title is None:
        rep.error(f'{label}: no h4 title')
    elif image is not None:
        if title.get('route') != image.get('route'):
            rep.error(f'{label}: title route {title.get("route")} != image route {image.get("route")}')
        if title.get('queryParameters') != image.get('queryParameters'):
            rep.error(f'{label}: title and image queryParameters differ')

    if tags:
        if image is not None and tags[0].get('route') != image.get('route'):
            rep.warn(f'{label}: first tag route {tags[0].get("route")} != image route {image.get("route")}')
        class_sets = {t.get('classNames') or '' for t in tags}
        if len(class_sets) > 1:
            rep.warn(f'{label}: tags have different classNames {sorted(class_sets)}')
        colours = {c[len('overview-tag-'):] for t in tags for c in (t.get('classNames') or '').split()
                   if c.startswith('overview-tag-') and c[len('overview-tag-'):] in PALETTE}
        if not colours:
            rep.error(f'{label}: tags have no overview-tag-<colour> class, expected overview-tag-{expected}')
        elif colours != {expected}:
            rep.error(f'{label}: tag colour {", ".join(sorted(colours))}, expected {expected} for position {pos}')

    for t in texts:
        if t.get('message'):
            for lang, bundle in keys.items():
                if f'{oid}-overview.{t.get("message")}' not in bundle:
                    rep.error(f'{label}: missing {lang} key {oid}-overview.{t.get("message")}')
    for t in tags:
        if t.get('message'):
            key = f'{t.get("messagePrefix") or oid + "-overview"}.{t.get("message")}'
            for lang, bundle in keys.items():
                if key not in bundle:
                    rep.error(f'{label}: missing {lang} key {key}')

    for el in [image, title] + tags:
        if el is None or not el.get('route'):
            continue
        route = el.get('route')
        routes.append(route)
        if route not in all_items:
            rep.error(f'{label}: route {route} is not a menu item')
        elif route not in section_items:
            rep.error(f'{label}: route {route} is outside this section')
        elif not visible(all_items[route]):
            rep.warn(f'{label}: route {route} is hidden in production (isVisibleForProduction="false")')
    return routes


def check_coverage(section, routes, rep):
    for child in section:
        kind = child.tag[len(MNS):]
        if kind not in ('menu', 'item') or not visible(child):
            continue
        ids = {i.get('id') for i in ([child] if kind == 'item' else items_under(child))}
        if ids and not ids & routes:
            rep.error(f'{kind} "{child.get("id")}" has no card or tag on the overview')
    for menu in section.iter(MNS + 'menu'):
        if menu is section:
            continue
        direct = {i.get('id') for i in menu.findall(MNS + 'item') if visible(i)}
        listed = direct & routes
        bases = [r[:-len('simple')] for r in listed if r.endswith('-simple')]
        missing = {i for i in direct - listed if not any(i.startswith(b) for b in bases)}
        if len(listed) >= 2 and missing:
            rep.error(f'menu "{menu.get("id")}" lists {len(listed)} of {len(direct)} samples as tags; '
                      f'missing: {", ".join(sorted(missing))}')


def main():
    parser = argparse.ArgumentParser(description='Check overview pages against the menu and the card image rules.')
    parser.add_argument('--overview', action='append', metavar='ID',
                        help='overview id from uisamples-menu.xml (e.g. kanban, layouts); repeatable; default: all')
    args = parser.parse_args()

    menu_root = ET.parse(MENU).getroot()
    all_items = {i.get('id'): i for i in menu_root.iter(MNS + 'item')}
    keys = {lang: load_keys(path) for lang, path in BUNDLES.items()}
    main_routes = {e.get('route') for e in ET.parse(MAIN_OVERVIEW).getroot().iter() if e.get('route')}
    if Image is None:
        print('WARN  Pillow is not installed: image size and colour checks skipped (pip install pillow)')

    sections = [(m, m.find(MNS + 'overview')) for m in menu_root.iter(MNS + 'menu') if m.find(MNS + 'overview') is not None]
    known = {ov.get('id') for _, ov in sections}
    for oid in args.overview or []:
        if oid not in known:
            parser.error(f'unknown overview id "{oid}"; known: {", ".join(sorted(known))}')

    total_errors = total_warnings = 0
    for section, ov in sections:
        oid = ov.get('id')
        if args.overview and oid not in args.overview:
            continue
        rep = Report()
        section_items = {i.get('id'): i for i in section.iter(MNS + 'item')}
        samples = list(ET.parse(VIEWS / ov.get('location')).getroot().iter(ONS + 'sample'))
        routes = set()
        for pos, sample in enumerate(samples, 1):
            routes |= set(check_card(pos, sample, oid, section_items, all_items, keys, rep))
        check_coverage(section, routes, rep)
        if oid not in main_routes:
            rep.warn(f'overview "{oid}" has no card on main-overview.xml')
        status = 'ok' if not rep.lines else f'{rep.errors} errors, {rep.warnings} warnings'
        print(f'[{oid}] {ov.get("location")}: {len(samples)} cards, {status}')
        for line in rep.lines:
            print(line)
        total_errors += rep.errors
        total_warnings += rep.warnings

    print(f'\n{total_errors} errors, {total_warnings} warnings')
    sys.exit(1 if total_errors else 0)


if __name__ == '__main__':
    main()
