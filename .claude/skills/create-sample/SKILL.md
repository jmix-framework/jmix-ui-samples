---
name: create-sample
description: Use when adding a new UI sample to the jmix-ui-samples catalog, or adding a card or tag to a section overview page — scaffolds the controller, XML descriptor, en/ru descriptions, menu item, and title messages, derives otherFiles, proposes sample variants first, and checks overview consistency.
---

# Create sample

The procedure is in `docs/adding-a-sample.md` (the model in `docs/sample-model.md`, the rules in `docs/conventions.md`). This skill adds three things on top: propose variants first, check the section overview, and gate verification on the user's permission.

## Phase 0 — Propose variants (first)

Infer the component/topic and section. Survey how similar components are covered (catalog patterns: `-simple` / `-dataaware` / `-theme-variant` / `-custom-items`, …) and **propose a set of samples** to build — which variants, how many. Let the user pick; don't default to one.

## Phase 1 — Build

Before the first edit, record the overview baseline of the target section (`<overview-id>` = the `id` of the section's `<overview>` in `uisamples-menu.xml`; `--help` lists them):

```bash
python3 .claude/skills/create-sample/check_overview.py --overview <overview-id>
```

Then read and follow `docs/adding-a-sample.md` step by step for each chosen sample — it is the source of truth for the artifacts, `<otherFiles>`, `isNew`, and the overview (step 7). Don't skip it.

## Phase 2 — Overview consistency (required)

Static file check, no Gradle — run it without asking.

1. Re-run the command from Phase 1.
2. Every ERROR/WARN line absent from the baseline is caused by your change: fix it and re-run until no new line remains.
3. A new card, or a colour shift after an inserted card, needs images for both themes. Add the `cards.json` entries, framed by hand — one focus, large scale, a telling state (step 7 of the doc) — and ask the user's go-ahead to start the app; then run `overview-images/overview_images.py --only <section>/<name>,…` and look at every produced image at full size before reporting. Never borrow another card's image. A `handmade` collage changes only with its own composite in `overview-images/handmade.py`; tell the user the card position, its colour and that the Lumo file is drawn by hand.
4. Lines already in the baseline are pre-existing: list them to the user, don't fix them unasked.

The sample is not done while step 2 shows a new line, except a missing image file that step 3 handed to the user or is waiting for the go-ahead.

## Phase 3 — Verify (only with the user's go-ahead)

Verification runs Gradle and starts the app — do it **only after the user explicitly approves**. Then verify per step 8 of `docs/adding-a-sample.md` (compile, menu title in both locales, render under both themes).
