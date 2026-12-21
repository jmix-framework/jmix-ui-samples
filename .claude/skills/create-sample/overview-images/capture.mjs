import { spawn } from 'node:child_process';
import { existsSync, mkdirSync, mkdtempSync, readFileSync, writeFileSync } from 'node:fs';
import { tmpdir } from 'node:os';
import { join } from 'node:path';
import { parseArgs } from 'node:util';

const { values: opts } = parseArgs({
  options: {
    cards: { type: 'string' },
    theme: { type: 'string', default: 'lumo' },
    out: { type: 'string' },
    only: { type: 'string', default: '' },
    base: { type: 'string', default: 'http://localhost:8080/ui-samples' },
    chrome: { type: 'string', default: process.env.CHROME_PATH || '/Applications/Google Chrome.app/Contents/MacOS/Google Chrome' },
  },
});

const only = new Set(opts.only.split(',').filter(Boolean));
const cards = JSON.parse(readFileSync(opts.cards, 'utf8'))
  .filter(c => !c.handmade && !(c.keep || []).includes(opts.theme) && (!only.size || only.has(c.image) || only.has(c.overlay?.on)));
mkdirSync(opts.out, { recursive: true });

const profile = mkdtempSync(join(tmpdir(), 'overview-images-'));
const chrome = spawn(opts.chrome, [
  '--headless=new', '--remote-debugging-port=0', '--no-first-run', '--no-default-browser-check',
  `--user-data-dir=${profile}`,
  '--force-color-profile=srgb', '--window-size=1600,1000', 'about:blank'], { stdio: 'ignore' });
process.on('exit', () => chrome.kill());

const sleep = ms => new Promise(r => setTimeout(r, ms));
const portFile = join(profile, 'DevToolsActivePort');
for (let i = 0; i < 100 && !existsSync(portFile); i++) await sleep(200);
const port = readFileSync(portFile, 'utf8').split('\n')[0];
let targets;
for (let i = 0; i < 100 && !targets; i++) {
  try { targets = await (await fetch(`http://127.0.0.1:${port}/json/list`)).json(); } catch { await sleep(200); }
}
const ws = new WebSocket(targets.find(t => t.type === 'page').webSocketDebuggerUrl);
await new Promise(r => ws.addEventListener('open', r, { once: true }));
let seq = 0;
const pending = new Map();
ws.addEventListener('message', e => {
  const m = JSON.parse(e.data);
  if (m.id && pending.has(m.id)) { pending.get(m.id)(m); pending.delete(m.id); }
});
const send = (method, params = {}) => new Promise(r => {
  const id = ++seq; pending.set(id, r); ws.send(JSON.stringify({ id, method, params }));
});
const evaluate = async expr => {
  const r = await send('Runtime.evaluate', { expression: expr, awaitPromise: true, returnByValue: true });
  if (r.result?.exceptionDetails) throw new Error(JSON.stringify(r.result.exceptionDetails).slice(0, 300));
  return r.result?.result?.value;
};

const HELPERS = `
window.__deep = (sel, root) => {
  const hit = root.querySelector(sel); if (hit) return hit;
  for (const el of root.querySelectorAll('*')) if (el.shadowRoot) { const r = window.__deep(sel, el.shadowRoot); if (r) return r; }
  return null;
};
window.__find = path => {
  let el = document;
  for (const part of path.split('>>>')) {
    const p = part.trim();
    el = (el.shadowRoot && window.__deep(p, el.shadowRoot)) || window.__deep(p, el);
    if (!el) return null;
  }
  return el;
};
window.__point = (sel, dx, dy) => {
  const el = window.__find(sel); if (!el) return null;
  const r = el.getBoundingClientRect();
  return { x: r.x + (dx ?? r.width / 2), y: r.y + (dy ?? r.height / 2) };
};`;

const KEYS = {
  Enter: { key: 'Enter', code: 'Enter', windowsVirtualKeyCode: 13 },
  ArrowDown: { key: 'ArrowDown', code: 'ArrowDown', windowsVirtualKeyCode: 40 },
  Escape: { key: 'Escape', code: 'Escape', windowsVirtualKeyCode: 27 },
};

const point = a => evaluate(`window.__point(${JSON.stringify(a.selector)}, ${a.dx ?? 'undefined'}, ${a.dy ?? 'undefined'})`);

async function act(a) {
  if (a.type === 'click' || a.type === 'rightclick' || a.type === 'hover') {
    const p = await point(a);
    if (!p) { console.log(`  no target: ${a.selector}`); return; }
    await send('Input.dispatchMouseEvent', { type: 'mouseMoved', x: p.x, y: p.y, button: 'none' });
    if (a.type !== 'hover') {
      const button = a.type === 'rightclick' ? 'right' : 'left';
      await send('Input.dispatchMouseEvent', { type: 'mousePressed', x: p.x, y: p.y, button, clickCount: 1 });
      await send('Input.dispatchMouseEvent', { type: 'mouseReleased', x: p.x, y: p.y, button, clickCount: 1 });
    }
  } else if (a.type === 'drag') {
    const from = await point(a.from), to = await point(a.to);
    if (!from || !to) { console.log('  no drag target'); return; }
    await send('Input.dispatchMouseEvent', { type: 'mouseMoved', x: from.x, y: from.y, button: 'none' });
    await send('Input.dispatchMouseEvent', { type: 'mousePressed', x: from.x, y: from.y, button: 'left', buttons: 1, clickCount: 1 });
    for (let i = 1; i <= 10; i++) {
      await send('Input.dispatchMouseEvent', { type: 'mouseMoved', x: from.x + (to.x - from.x) * i / 10, y: from.y + (to.y - from.y) * i / 10, button: 'left', buttons: 1 });
      await sleep(30);
    }
    await send('Input.dispatchMouseEvent', { type: 'mouseReleased', x: to.x, y: to.y, button: 'left', buttons: 0, clickCount: 1 });
  } else if (a.type === 'text') {
    await send('Input.insertText', { text: a.text });
  } else if (a.type === 'key') {
    await send('Input.dispatchKeyEvent', { type: 'keyDown', ...KEYS[a.key] });
    await send('Input.dispatchKeyEvent', { type: 'keyUp', ...KEYS[a.key] });
  } else if (a.type === 'js') {
    await evaluate(`(async () => { ${a.code} })()`);
  }
  await sleep(a.wait ?? 600);
}

await send('Page.enable');
await send('Runtime.enable');
await send('Emulation.setEmulatedMedia', { features: [{ name: 'prefers-color-scheme', value: 'light' }] });

let failed = 0;
for (const card of cards) {
  const width = card.width || 1000, height = card.height || 900;
  await send('Emulation.setDeviceMetricsOverride', { width, height, deviceScaleFactor: 2, mobile: false });
  const url = `${opts.base}/sample/${card.route}`;
  await send('Page.navigate', { url });
  await sleep(400);
  await evaluate(`localStorage.setItem('jmix.uisamples.appTheme', '${opts.theme}')`);
  await send('Page.navigate', { url });
  const id = card.route.split('?')[0];
  const rootSel = `#SampleView #${id}`;
  let ready = false;
  for (let i = 0; i < 80 && !ready; i++) {
    await sleep(250);
    ready = await evaluate(`!!document.querySelector(${JSON.stringify(rootSel)})`).catch(() => false);
  }
  if (!ready) { console.log(`MISSING ${card.image}: ${rootSel}`); failed++; continue; }
  await evaluate(`(() => { ${HELPERS}
    document.querySelectorAll('vaadin-dev-tools').forEach(e => e.remove());
    const root = document.querySelector(${JSON.stringify(rootSel)});
    document.querySelectorAll('#SampleView jmix-tabsheet').forEach(t => { if (!root.contains(t)) t.style.display = 'none'; });
    const style = document.createElement('style');
    style.textContent = 'html { --vaadin-focus-ring-width: 0px !important; scrollbar-width: none; } * { caret-color: transparent !important; } ' + ${JSON.stringify(card.css || '')};
    document.head.append(style);
  })()`);
  await sleep(card.wait || 1800);
  try {
    for (const a of card.actions || []) await act(a);
  } catch (e) {
    console.log(`FAIL ${card.image}: ${e.message.slice(0, 200)}`); failed++; continue;
  }
  await send('Input.dispatchMouseEvent', { type: 'mouseMoved', x: 1, y: 1, button: 'none' });
  await sleep(300);
  if (!card.scrollbars) {
    await evaluate(`(() => {
      const sheet = new CSSStyleSheet();
      sheet.replaceSync('* { scrollbar-width: none !important; } *::-webkit-scrollbar { display: none !important; }');
      const apply = root => {
        root.adoptedStyleSheets = [...root.adoptedStyleSheets, sheet];
        root.querySelectorAll('*').forEach(el => { if (el.shadowRoot) apply(el.shadowRoot); });
      };
      apply(document);
    })()`);
    await sleep(300);
  }
  if (!card.keepFocus) {
    await evaluate(`(() => {
      let a = document.activeElement;
      while (a?.shadowRoot?.activeElement) a = a.shadowRoot.activeElement;
      if (a && !['INPUT', 'TEXTAREA'].includes(a.tagName)) a.blur();
    })()`);
    await sleep(150);
  }
  await evaluate(`(() => {
    const strip = root => root.querySelectorAll('*').forEach(el => {
      el.removeAttribute('focus-ring');
      el.removeAttribute('navigating');
      ${card.keepFocus ? '' : "el.removeAttribute('focused');"}
      if (el.shadowRoot) strip(el.shadowRoot);
    });
    strip(document);
  })()`);
  await sleep(150);
  const sel = card.selector || rootSel;
  const rect = await evaluate(`(() => { const el = window.__find(${JSON.stringify(sel)}); if (!el) return null;
    const r = el.getBoundingClientRect(); return { x: r.x + scrollX, y: r.y + scrollY, width: r.width, height: r.height }; })()`);
  if (!rect) { console.log(`MISSING ${card.image}: ${sel}`); failed++; continue; }
  const c = card.clip || {};
  const clip = {
    x: rect.x + (c.x || 0), y: rect.y + (c.y || 0),
    width: Math.min(c.w || rect.width, rect.width - (c.x || 0)) + (c.extendW || 0),
    height: Math.min(c.h || rect.height, rect.height - (c.y || 0)) + (c.extendH || 0), scale: 1,
  };
  const inViewport = clip.y + clip.height <= height && clip.x + clip.width <= width;
  const shot = await send('Page.captureScreenshot', { format: 'png', clip, captureBeyondViewport: !inViewport });
  if (!shot.result) { console.log(`FAIL ${card.image}: ${JSON.stringify(shot.error)}`); failed++; continue; }
  const file = join(opts.out, card.image.replace('/', '__') + '.png');
  writeFileSync(file, Buffer.from(shot.result.data, 'base64'));
  console.log(`${opts.theme} ${card.image}`);
}
ws.close();
process.exit(failed ? 1 : 0);
