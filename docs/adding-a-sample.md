# Adding a sample

The authoritative step-by-step for adding a sample. The `create-sample` skill orchestrates this; this doc is the source of truth for the steps. For what a sample *is*, see [`sample-model.md`](sample-model.md); for authoring conventions (Markdown, headers, naming), see [`conventions.md`](conventions.md).

Beyond the required files below, a sample may need extra implementation files (fragments, sub-views, services, entities, CSS) — there's no fixed count (e.g. `wizard` has many). Create what the demo needs, and surface the ones worth showing via `<otherFiles>` (step 6).

## 1. Decide id, section, package

- Pick a unique kebab-case `id` (e.g. `button-foo`) — it is the join key everywhere.
- Choose the section and parent menu group; the package follows the menu tree: `src/main/java/io/jmix/uisamples/view/flowui/<section>/<sample>/` (see "Catalog structure" in [`sample-model.md`](sample-model.md)).

## 2. Create the controller and descriptor

Use a similar existing sample for conventions/patterns — copy its structure, not its file count. Sample source — the controller, descriptor, descriptions, and any `<otherFiles>` — carries **no license header** (see [`conventions.md`](conventions.md)).

`…/<sample>/<Name>Sample.java` (class name — see [`conventions.md`](conventions.md)):

```java
package io.jmix.uisamples.view.flowui.<section>.<sample>;

import io.jmix.flowui.view.StandardView;
import io.jmix.flowui.view.ViewController;
import io.jmix.flowui.view.ViewDescriptor;

@ViewController("<id>")
@ViewDescriptor("<id>.xml")
public class <Name>Sample extends StandardView {
}
```

`…/<sample>/<id>.xml`:

```xml
<view xmlns="http://jmix.io/schema/flowui/view">
    <layout>
        <!-- demo components -->
    </layout>
</view>
```

Keep the controller minimal — only what the sample demonstrates (`@Subscribe` handlers wired to descriptor ids).

## 3. Write the descriptions (en + ru)

Create `<id>-en.md` and `<id>-ru.md` next to the descriptor. Markdown, soft-wrapped, both locales required. No menu change needed — descriptions are discovered by id+locale. Format rules in [`conventions.md`](conventions.md).

## 4. Register in the menu

Add an `<item>` under the right `<menu>` (next to its siblings) in `src/main/resources/io/jmix/uisamples/menu/uisamples-menu.xml`:

```xml
<item id="<id>" isNew="true"/>
```

- **`isNew` by default.** New samples are flagged `isNew`. When adding a whole new menu **block**, put `isNew` on the `<menu>` only — not on its child `<item>`s.
- Common attributes: `page`/`url`/`anchor` (docs link), `splitEnabled` (vertical split between demo and source instead of stacked). Full list: "Menu attributes" in [`sample-model.md`](sample-model.md).

## 5. Add the menu title (en + ru)

Add the title key to both bundles (missing title → the menu shows the raw id):

```properties
# messages_en.properties
uisamples-menu-config.<id> = <Title>
# messages_ru.properties
uisamples-menu-config.<id> = <Заголовок>
```

## 6. Derive `<otherFiles>` from the sample's source

Anything the sample *uses* that helps the reader belongs in an extra source tab. Inspect the controller and descriptor:

- Uses an entity (`io.jmix.uisamples.entity.*`)? Add it:

```xml
<item id="<id>">
    <otherFiles>
        <file name="io/jmix/uisamples/entity/<Entity>.java"/>
    </otherFiles>
</item>
```

- Adds a custom `classNames` backed by CSS? Add the per-theme file: `<file name="{currentTheme}/<section>/<file>.css"/>`.

`{currentTheme}` resolves to the active theme's sample resources (see [`theming.md`](theming.md)).

## 7. Update the section overview

Each section `<menu>` with an `<overview>` child has a hand-curated page `…/<section>/overview/<section>-overview.xml`. Every menu family of the section must be reachable from it — through a card or a tag.

Two card kinds:

- **Sample card** — one sample: `<image>` + `<text component="h4">` + `<text>` description (kanban, pivot-table, group-data-grid, AI chat, layouts, dialogs, fragments, facets, custom components).
- **Group card** — one menu group: `<image>` + `<text component="h4">` + `<tag>`s (components, charts, maps, calendar, cookbook).

What a new sample needs:

| Case | Overview change |
|------|-----------------|
| New sample/family in a sample-card section | New card |
| New component family in a group-card section | Tag on the matching card |
| New sample in a group whose samples are already listed one tag per sample (calendar, maps, cookbook, charts `data-items`…) | Tag on that card |
| Another variant of a family that already has a tag or card | Nothing |

Card rules:

- The image `route`, the h4 `route` and the first tag's `route` point to the same sample (usually `<family>-simple`), with the same `queryParameters`.
- Card texts use keys `<overview-id>-overview.<key>` in both `messages_en` and `messages_ru`. A tag label is `text` (the component's XML element name), or `messagePrefix="uisamples-menu-config" message="<id>"` to reuse the menu title.
- A tag copies its card siblings' `classNames`: `overview-tag-font overview-tag-<colour>`.

Colour order — a card's colour is fixed by its position: grey → blue → green → purple → red → yellow → orange, then again from grey (card 8 is grey). The card image background and the card's tag classes both use that colour.

- Appending a card changes nothing else. Inserting one shifts every following card by one colour: regenerate their images and change their tag classes.
- Where the card order mirrors the menu (kanban, pivot-table, group-data-grid, calendar), insert at the menu position.

Card image — one per theme: `src="icons/<section>/{themeId}/<name>.png"`, files `icons/<section>/lumo/<name>.png` and `icons/<section>/aura/<name>.png`. `{themeId}` resolves to the current theme, and the overview reloads on a theme switch. Each file is a 612×320 PNG: `icons/backgrounds/<colour>.png` (one decor for every colour) with a light screenshot of the sample in that theme on `icons/backgrounds/panel.png`. One image per card — never reuse another card's image.

Generate them with `.claude/skills/create-sample/overview-images/` (Node 22+, Google Chrome or `CHROME_PATH`, Pillow; the app must be running):

1. Add an entry to `cards.json`: `image` (`<section>/<name>`), `route`, and as needed `width`/`height` (viewport), `selector` (element to capture, default the sample root), `clip` (`x`, `y`, `w`, `h`, `extendW`, `extendH` relative to it), `css` (injected before the shot — narrow the sample to zoom in, hide extras), `scrollbars` (`true` keeps scrollbars, hidden by default), `bleed` (content runs off the panel bottom), `actions` (`click`, `rightclick`, `hover`, `drag`, `text`, `key`, `js`) to bring the sample into a telling state.
   Frame each card by hand: one focus (the feature the card is about), large scale (about 1–1.5× of CSS size), a state that shows the feature — an opened menu, a selection, completed steps, a raised event.
   Optional modes: `keep` — themes whose files stay as they are (original drawings, theme-neutral charts and maps); `template` — `{"crop": [x, y, w], "panel": [x0, y0, x1, y1]}` puts the capture into the panel of the card's Lumo image, so Aura repeats the Lumo framing (`crop` in CSS px of the capture, height follows the panel); `floating` — `{"crop": [x, y, w, h], "rect": [x0, y0, x1, y1]}` a dialog on the background; `overlay` — `{"on": "<image>", "width": w, "at": [x, y]}` pastes this capture (e.g. a notification) on another card; `fill` — background colour of the panel.
2. Run `python3 .claude/skills/create-sample/overview-images/overview_images.py --base http://localhost:8080/ui-samples --only <section>/<name>` — it captures both themes and writes both files; the colour comes from the card position.

Entries marked `handmade` (the components cards, `layouts/vboxAndHbox`, `layouts/card`, `dialogsandnotifications/notifications`) are collages, which `overview_images.py` skips. Their Aura files are drawn by `handmade.py` from widget screenshots listed in `handmade.json` (the layout is code in `handmade.py`); the Lumo files are the original drawings.

Check: `python3 .claude/skills/create-sample/check_overview.py --overview <overview-id>` (no `--overview` — all sections). It reports uncovered families, partially listed groups, broken routes, missing keys, tag classes, and per theme the image size and the colour order of images and tags.

## 8. Verify

- `./gradlew compileJava` — compiles.
- `./gradlew bootRun`, open the sample: it appears in the menu (title in both locales) and shows demo + source + description tabs.
- Check it renders under **both themes** (Lumo and Aura). If a theme variant differs between themes, reconcile with markers — see [`theming.md`](theming.md).
