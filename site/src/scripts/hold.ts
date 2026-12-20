// OK on the remote, as Screen.holdOk: a short press acts on release, holding for 600 ms does something else.
// With a mouse, click and right-click.
const HOLD_MS = 600;

export function onHold(stage: HTMLElement, selector: string, press: (el: HTMLElement) => void, hold: ((el: HTMLElement) => void) | null) {
  const find = (e: Event) => (e.target as HTMLElement).closest<HTMLElement>(selector);
  let timer = 0;
  stage.addEventListener('keydown', (e) => {
    const el = find(e);
    if (!el || (e.key !== 'Enter' && e.key !== ' ')) return;
    e.preventDefault();
    if (e.repeat) return;
    clearTimeout(timer);
    timer = window.setTimeout(() => { timer = 0; hold?.(el); }, HOLD_MS);
  });
  stage.addEventListener('keyup', (e) => {
    if ((e.key !== 'Enter' && e.key !== ' ') || !timer) return;
    clearTimeout(timer);
    timer = 0;
    const el = find(e);
    if (el) press(el);
  });
  // detail 0 is the click a key makes, already handled above.
  stage.addEventListener('click', (e) => { const el = find(e); if (el && e.detail > 0) press(el); });
  stage.addEventListener('contextmenu', (e) => {
    const el = find(e);
    if (!el || !hold) return;
    e.preventDefault();
    el.focus({ preventScroll: true });
    hold(el);
  });
}
