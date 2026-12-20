// The page, the cards and the window behind a screen (Backdrop, WindowView), painted again only when the hour, the
// occasion, the palette, the cards or the sun's place change.
import type { Ctx } from '../lib/ctx';
import { MAGHRIB, SUNRISE } from '../lib/prayer';
import { backdrop, windowView } from '../lib/scene';
import { hasSky, skyAt, skyVars } from '../lib/sky';

export function paint(stage: HTMLElement, c: Ctx) {
  if (!hasSky(stage.dataset.screen)) return;
  const s = skyAt(c), rtl = c.lang === 'ar';
  const page = stage.querySelector<HTMLCanvasElement>('[data-backdrop]');
  const win = stage.querySelector<HTMLCanvasElement>('[data-window]');
  const cards = win ? { weather: c.prefs.weather !== 'off', apps: stage.querySelectorAll('.app').length - 1 } : null;
  if (page && again(page, `${s.key}/${JSON.stringify(cards)}`)) {
    for (const [k, v] of Object.entries(skyVars(s))) stage.style.setProperty(k, v);
    stage.toggleAttribute('data-festive', !!s.occasion);
    // After the words: the dome takes a moment.
    requestAnimationFrame(() => setTimeout(() => { backdrop(page.getContext('2d')!, s, rtl, cards); stage.dataset.painted = ''; }));
  }
  if (win) {
    const from = c.day.times[SUNRISE].getTime(), to = c.day.times[MAGHRIB].getTime(), now = c.now.getTime();
    const sun = now >= from && now < to ? (now - from) / (to - from) : -1;
    if (again(win, `${s.key}/${Math.round(sun * 600)}/${c.day.hijri.day}`)) windowView(win.getContext('2d')!, s, rtl, sun, c.day.hijri.day);
  }
}

const again = (el: HTMLElement, key: string) => el.dataset.key !== key && (el.dataset.key = key, true);
