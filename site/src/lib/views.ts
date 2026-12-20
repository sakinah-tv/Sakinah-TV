// The country views in the window, read from the same file as the app's (Views.java; the format is in views/pen.mjs).
import RAW from '../../../app/src/main/assets/views.txt?raw';
import { css, mix, rgb, type Rgb, type Sky } from './sky';

type G = CanvasRenderingContext2D;
const { PI, min } = Math;
const BLACK: Rgb = [0, 0, 0];
/** How much of a real colour is left at each hour (Views.LEFT). */
const LEFT: Record<string, number> = { fajr: 0.34, day: 0.8, asr: 0.5, maghrib: 0.4, isha: 0.26 };

const parts = new Map<string, string[]>();
for (const block of RAW.split('@ ').slice(1)) {
  const lines = block.trimEnd().split('\n');
  parts.set(lines[0], lines.slice(1));
}
const words = new Map(RAW.split('\n').filter((l) => l.startsWith('# ')).map((l) => { const w = l.slice(2).split('|'); return [w[0], w.slice(1)]; }));
/** In the order they come round (views/build.mjs). */
export const VIEWS = [...words.keys()];
/** A view's landmark, city, country and fact (views/words.mjs). */
export function wordsOf(id: string, ar: boolean) {
  const [place, city, country, fact] = words.get(id)!.slice(ar ? 4 : 0);
  return { place, city, country, fact };
}

/** The country of a day: Views.of. `choice` is the pref `view`: '' for a different one each day. */
export function viewOf(now: Date, choice: string) {
  if (VIEWS.includes(choice)) return choice;
  const day = Math.floor((now.getTime() - now.getTimezoneOffset() * 60000) / 86400000);
  return VIEWS[day % VIEWS.length];
}

function colour(s: Sky, w: string[]): string {
  const hour = s.key.split('/')[0], a = Number(w[w.length - 1]), t = Number(w[w.length - 2]);
  switch (w[1]) {
    case 'own': return css(s.dim(mix(s.ground, rgb('#' + w[2]), min(1, LEFT[hour] * t))), a);
    case 'ground': return css(mix(s.ground, BLACK, t), a);
    case 'sky': return css(mix(s.window[Number(w[2])], s.ground, t), a);
    case 'snow': return css(mix(s.window[2], s.light, t), a);
    case 'lamp': return hour === 'day' ? css(mix(s.ground, BLACK, 0.35), 0.5 * a) : css(s.dim(rgb('#FFC873')), 0.85 * a);
    case 'light': return css(s.light, a);
    default: return css(s.text, a);
  }
}

function trace(g: G, w: string[], i: number) {
  g.beginPath();
  while (i < w.length) {
    const op = w[i++], v = (n: number) => Number(w[i + n]);
    if (op === 'M') { g.moveTo(v(0), v(1)); i += 2; }
    else if (op === 'L') { g.lineTo(v(0), v(1)); i += 2; }
    else if (op === 'Q') { g.quadraticCurveTo(v(0), v(1), v(2), v(3)); i += 4; }
    else if (op === 'C') { g.bezierCurveTo(v(0), v(1), v(2), v(3), v(4), v(5)); i += 6; }
    else if (op === 'E') { g.ellipse(v(0), v(1), v(2), v(3), 0, (v(4) * PI) / 180, ((v(4) + v(5)) * PI) / 180, v(5) < 0); i += 6; }
    else g.closePath();
  }
}

/** One layer of a view ('far' goes behind the words) on the 852×408 window in the current transform. */
export function drawView(g: G, s: Sky, id: string, layer: 'far' | 'near') {
  g.lineCap = 'round';
  g.lineJoin = 'round';
  for (const line of parts.get(`${id} ${layer}`) ?? []) {
    const w = line.split(' ');
    if (w[0] === 'c') g.fillStyle = g.strokeStyle = colour(s, w);
    else if (w[0] === 'f') { trace(g, w, 1); g.fill(); }
    else { g.lineWidth = Number(w[1]); trace(g, w, 2); g.stroke(); }
  }
}
