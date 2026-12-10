const STORAGE_KEY = 'jmix.uisamples.drawerWidth';
const DRAWER_WIDTH = '--main-view-drawer-width';
const MIN_WIDTH = 16;
const MAX_WIDTH = 32;

class DrawerHandle extends HTMLElement {

    #endDrag = null;

    static get is() {
        return 'drawer-handle';
    }

    constructor() {
        super();

        this.addEventListener('pointerdown', down => this.drag(down));
        this.addEventListener('keydown', event => this.step(event));
    }

    connectedCallback() {
        const layout = this.layout;
        const saved = parseFloat(localStorage.getItem(STORAGE_KEY));

        if (layout && Number.isFinite(saved)) {
            this.show(layout, saved);
        }
    }

    disconnectedCallback() {
        this.#endDrag?.();
    }

    get layout() {
        return this.closest('vaadin-app-layout');
    }

    show(layout, width) {
        const shown = Math.min(MAX_WIDTH, Math.max(MIN_WIDTH, Math.round(width * 4) / 4));
        layout.style.setProperty(DRAWER_WIDTH, shown + 'rem');

        return shown;
    }

    save(width) {
        localStorage.setItem(STORAGE_KEY, String(width));
    }

    drag(down) {
        const layout = this.layout;

        if (down.button !== 0 || !layout) {
            return;
        }

        down.preventDefault();
        this.setPointerCapture(down.pointerId);
        layout.toggleAttribute('drawer-resizing', true);

        const left = layout.getBoundingClientRect().left;
        const rem = parseFloat(getComputedStyle(document.documentElement).fontSize);
        let width;

        const move = event => width = this.show(layout, (event.clientX - left) / rem);

        const end = () => {
            this.removeEventListener('pointermove', move);
            this.removeEventListener('pointerup', up);
            this.removeEventListener('pointercancel', up);
            layout.toggleAttribute('drawer-resizing', false);
            this.#endDrag = null;
        };

        const up = () => {
            end();

            if (width !== undefined) {
                this.save(width);
            }
        };

        this.#endDrag = end;
        this.addEventListener('pointermove', move);
        this.addEventListener('pointerup', up);
        this.addEventListener('pointercancel', up);
    }

    step(event) {
        const step = {ArrowLeft: -1, ArrowRight: 1}[event.key];
        const layout = this.layout;

        if (!step || !layout) {
            return;
        }

        event.preventDefault();

        const current = parseFloat(getComputedStyle(layout).getPropertyValue(DRAWER_WIDTH));

        this.save(this.show(layout, current + step));
    }
}

if (!customElements.get(DrawerHandle.is)) {
    customElements.define(DrawerHandle.is, DrawerHandle);
}
