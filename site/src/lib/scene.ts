// Home's drawings on a canvas, ported call for call from the app: Dome, Backdrop, WindowView and Greeting (Java's
// Canvas and the browser's are close to the same). The silhouettes are the app's own paths (Scenes.java, extracted).
import SCENES from '../data/scenes.json';
import tokens from '../../../afnon-mihrab/tokens.json';
import { css, mix, rgb, type Rgb, type Sky } from './sky';
import { drawView } from './views';

type G = CanvasRenderingContext2D;
type Zone = { radius: number; stars: number; rings: number };
const { PI, cos, sin, exp, sqrt, hypot, atan2, asin, acos, max, abs, round } = Math;
const BLACK: Rgb = [4, 5, 14];
const L = tokens.layout.bento as unknown as Record<string, { $value: string }>;
const px = (k: string) => parseFloat(L[k].$value);
const HALF = px('half-width'), QUARTER = px('quarter-width'), ROW = px('row-height'), GAP = px('gap'), END = px('end-half');
const X = 96, Y = 56, APP_W = px('app-width'), APP_H = px('app-height');
/** The prayer card. */
export const WIN = { w: HALF, h: 2 * ROW + GAP };

const canvas = (w: number, h: number) => Object.assign(document.createElement('canvas'), { width: w, height: h });
const stops = (s: CanvasGradient, list: [number, string][]) => { list.forEach(([o, c]) => s.addColorStop(o, c)); return s; };
const linear = (g: G, x0: number, y0: number, x1: number, y1: number, list: [number, string][]) =>
  stops(g.createLinearGradient(x0, y0, x1, y1), list);
const radial = (g: G, x: number, y: number, r: number, list: [number, string][]) => stops(g.createRadialGradient(x, y, 0, x, y, r), list);
const ramp = (colours: Rgb[], at: number[]) => colours.map((c, i) => [at[i], css(c)] as [number, string]);
const disc = (g: G, x: number, y: number, r: number) => { g.beginPath(); g.arc(x, y, r, 0, 2 * PI); g.fill(); };

// ---------------------------------------------------------------- Dome

const outer = (z: Zone) => z.radius * exp((z.rings * 2 * PI) / z.stars);
const next = (z: Zone, gap: number, stars: number, rings: number): Zone => ({ radius: outer(z) + gap, stars, rings });

function dome(g: G, cx: number, cy: number, zones: Zone[], s: Sky, w: number, h: number) {
  g.lineJoin = g.lineCap = 'round';
  for (const z of zones) for (let i = 0; i < z.rings; i++) ring(g, cx, cy, z, i, s, w, h);
  zones.slice(1).forEach((z, i) => band(g, cx, cy, outer(zones[i]), z.radius, s));
}

function ring(g: G, cx: number, cy: number, z: Zone, i: number, s: Sky, w: number, h: number) {
  const q = (2 * PI) / z.stars, mid = z.radius * exp((i + 0.5) * q), size = mid * q;
  const at = (p: Path2D, u: number, v: number, first: boolean) => {
    const r = z.radius * exp(u * q);
    p[first ? 'moveTo' : 'lineTo'](r * cos(v * q), r * sin(v * q));
  };
  const star = (r: number, turn: number) => {
    const p = new Path2D(), u = i + 0.5;
    let pu = 0, pv = 0;
    for (let m = 0; m <= 16; m++) {
      const a = ((m * 22.5 + turn) * PI) / 180, k = m % 2 ? r * 0.7654 : r, nu = u + k * cos(a), nv = k * sin(a);
      if (m) at(p, (pu + nu) / 2, (pv + nv) / 2, false);
      if (m < 16) at(p, nu, nv, m === 0);
      [pu, pv] = [nu, nv];
    }
    p.closePath();
    return p;
  };
  const body = star(0.5, 0), heart = star(0.235, 22.5), rays = new Path2D();
  for (let m = 0; m < 8; m++) {
    const a = ((m * 45 + 22.5) * PI) / 180;
    at(rays, i + 0.5 + 0.235 * cos(a), 0.235 * sin(a), true);
    at(rays, i + 0.5 + 0.3827 * cos(a), 0.3827 * sin(a), false);
  }
  let bead: Path2D | null = null;
  if (i < z.rings - 1) {
    bead = new Path2D();
    for (let m = 0; m < 4; m++) at(bead, i + 1 + 0.13 * cos((PI / 2) * m), 0.5 + 0.13 * sin((PI / 2) * m), m === 0);
    bead.closePath();
  }
  const fill = (p: Path2D, c: Rgb, a: number) => { g.fillStyle = css(c, a); g.fill(p); };
  const line = (p: Path2D, c: Rgb, a: number, width: number) => { g.strokeStyle = css(c, a); g.lineWidth = width; g.stroke(p); };
  for (let j = 0; j < z.stars; j++) {
    const a = (j + 0.5) * q, x = cx + mid * cos(a), y = cy + mid * sin(a);
    if (x < -size || x > w + size || y < -size || y > h + size) continue;
    const turned = (dx: number, dy: number, draw: () => void) => { g.save(); g.translate(cx + dx, cy + dy); g.rotate(a); draw(); g.restore(); };
    turned(0, 0, () => {
      fill(body, s.inlay ? s.inlay[(j + i * 2) % 4] : s.light, s.inlay ? 0.62 : 0.055);
      fill(heart, s.light, s.inlay ? 0.62 : 0.2);
      if (bead) fill(bead, s.inlay ? s.inlay[0] : s.light, s.inlay ? 0.6 : 0.12);
    });
    turned(1.1, 1.5, () => [body, rays, heart].forEach((p) => line(p, BLACK, 0.6, 2)));
    turned(0, 0, () => {
      line(body, s.light, 0.78, 1.7);
      [rays, heart, ...(bead ? [bead] : [])].forEach((p) => line(p, s.light, 0.5, 1.1));
    });
  }
}

function band(g: G, cx: number, cy: number, inner: number, out: number, s: Sky) {
  g.lineWidth = 1.6;
  g.strokeStyle = css(s.light, 0.7);
  for (const r of [inner + 2, out - 2]) { g.beginPath(); g.arc(cx, cy, r, 0, 2 * PI); g.stroke(); }
  g.fillStyle = css(s.light, 0.8);
  const m = (inner + out) / 2, n = round((2 * PI * m) / 26);
  for (let i = 0; i < n; i++) disc(g, cx + m * cos((2 * PI * i) / n), cy + m * sin((2 * PI * i) / n), 2.4);
}

// ---------------------------------------------------------------- Backdrop

/** The page, its dome and, on Home (`cards`), the cards' own grounds. */
export function backdrop(g: G, s: Sky, rtl: boolean, cards: { weather: boolean; apps: number } | null) {
  const W = 1920, H = 1080;
  g.setTransform(rtl ? -1 : 1, 0, 0, 1, rtl ? W : 0, 0);
  g.fillStyle = linear(g, 0, 0, 0, H, ramp(s.page, [0, 0.45, 1]));
  g.fillRect(0, 0, W, H);

  const [cx, cy] = cards ? [X + HALF / 2, Y + 262] : [396, 450];
  const z1 = { radius: 232, stars: 40, rings: 4 }, z2 = next(z1, 16, 64, 6), z3 = next(z2, 18, 96, 7), z4 = next(z3, 18, 128, 5);
  const heart = [{ radius: 23, stars: 12, rings: 2 }, { radius: 76, stars: 24, rings: 4 }];
  const stars = canvas(W, H);
  dome(stars.getContext('2d')!, cx, cy, [...(cards ? [] : heart), z1, z2, z3, z4], s, W, H);
  /** The dome in the current path, which lies in (x, y, w, h): fading from (ox, oy) within r, or whole. */
  const carve = (x: number, y: number, w: number, h: number, fade?: { ox: number; oy: number; r: number; alphas: [number, number, number]; mid: number }) => {
    const c = canvas(w, h), k = c.getContext('2d')!;
    k.drawImage(stars, -x, -y);
    if (fade) {
      k.globalCompositeOperation = 'destination-in';
      k.fillStyle = radial(k, fade.ox, fade.oy, fade.r, fade.alphas.map((a, i) => [[0, fade.mid, 1][i], `rgba(0,0,0,${a})`]));
      k.fillRect(0, 0, w, h);
    }
    g.save();
    g.clip();
    g.drawImage(c, x, y);
    g.restore();
  };
  g.beginPath();
  g.rect(0, 0, W, H);
  carve(0, 0, W, H, { ox: cx, oy: cy, r: 1500, alphas: [0.34, 0.2, 0.07], mid: 0.5 });
  if (!cards) return;

  const box = (x: number, y: number, w: number, h: number, r: number) => { g.beginPath(); g.roundRect(x, y, w, h, r); };
  const hairline = (x: number, y: number, w: number, h: number, r: number) => {
    box(x + 0.75, y + 0.75, w - 1.5, h - 1.5, r - 0.75);
    g.lineWidth = 1.5;
    g.strokeStyle = css(s.light, 0.24);
    g.stroke();
  };
  const lit = s.window[2];
  g.fillStyle = linear(g, X, Y, X + WIN.w, Y + WIN.h, ramp([mix(s.ground, lit, 0.3), s.ground, mix(s.ground, lit, 0.2)], [0, 0.5, 1]));
  box(X, Y, WIN.w, WIN.h, 24);
  g.fill();
  carve(X, Y, WIN.w, WIN.h);
  hairline(X, Y, WIN.w, WIN.h, 24);

  /** The dome is strongest at (ox, oy) from the card's corner and gone within reach, where the words are. */
  const card = (x: number, y: number, w: number, h: number, r: number, ox: number, oy: number, reach: number, most: number) => {
    box(x, y, w, h, r);
    g.fillStyle = css(s.shade, 0.5);
    g.fill();
    const lean = h * 0.55, dark = css(s.shade, 0.7);
    g.fillStyle = linear(g, x + w / 2 - lean, y, x + w / 2 + lean, y + h, [[0, css(s.light, 0.12)], [0.55, dark], [1, dark]]);
    g.fill();
    carve(x, y, w, h, { ox, oy, r: reach, alphas: [most, most * 0.72, 0.06], mid: 0.4 });
    hairline(x, y, w, h, r);
  };
  card(END, Y, HALF, ROW, 24, HALF, ROW, 0.52 * HALF, 0.72);
  const y2 = Y + ROW + GAP;
  if (cards.weather) {
    card(END, y2, QUARTER, ROW, 24, 0.66 * QUARTER, 0, 0.66 * QUARTER, 0.45);
    card(END + QUARTER + GAP, y2, QUARTER, ROW, 24, QUARTER, ROW, 0.68 * QUARTER, 0.72);
  } else card(END, y2, HALF, ROW, 24, HALF, ROW, 0.66 * HALF, 0.72);
  for (let i = 0; i <= cards.apps; i++) {
    const x = X + (i % 6) * (APP_W + GAP), y = px('apps-top') + Math.floor(i / 6) * (APP_H + GAP);
    if (i < cards.apps) card(x, y, APP_W, APP_H, 18, APP_W, 0, 0.95 * APP_W, 0.72);
    else { box(x, y, APP_W, APP_H, 18); g.fillStyle = css(s.shade, 0.5); g.fill(); }
  }
}

// ---------------------------------------------------------------- WindowView

type Arc = [cx: number, cy: number, r: number, start: number, end: number];
/** One lobe: an arc a little more than its chord wide. */
function lobe([ax, ay]: number[], [bx, by]: number[]): Arc {
  const l = hypot(bx - ax, by - ay), r = l * 0.56, up = sqrt(r * r - (l * l) / 4);
  const cx = (ax + bx) / 2 - ((by - ay) / l) * up, cy = (ay + by) / 2 + ((bx - ax) / l) * up;
  const start = atan2(ay - cy, ax - cx);
  return [cx, cy, r, start, start + 2 * asin(l / 2 / r)];
}

const LOBES = 21;
const archAt = (i: number) => [WIN.w / 2 - 398 * cos((PI * i) / LOBES), 262 - 244 * sin((PI * i) / LOBES)];
const archLobes = Array.from({ length: LOBES }, (_, i) => lobe(archAt(i), archAt(i + 1)));
/** The arch as an SVG path: what the window is clipped to, and the outline that follows focus. */
export const ARCH = `M28 ${WIN.h + 8}L28 262` +
  archLobes.map(([x, y, r, , b]) => `A${r.toFixed(2)} ${r.toFixed(2)} 0 0 1 ${(x + r * cos(b)).toFixed(2)} ${(y + r * sin(b)).toFixed(2)}`).join('') +
  `L${WIN.w - 28} ${WIN.h + 8}`;

const scenes = SCENES as Record<string, string>;
const shape = (g: G, name: string, c: Rgb, a = 1) => { g.fillStyle = css(c, a); g.fill(new Path2D(scenes[name])); };
const own = (s: Sky, name: keyof typeof tokens.color.scene) => s.dim(rgb((tokens.color.scene[name] as { $value: string }).$value));
function glow(g: G, x: number, y: number, r: number, c: Rgb, a: number) {
  g.fillStyle = radial(g, x, y, r, [[0, css(c, a)], [0.3, css(c, a * 0.34)], [1, css(c, 0)]]);
  disc(g, x, y, r);
}
/** The top of the sky again behind the words, fading out, so they read over the sunset too. */
function wordsGround(g: G, s: Sky, x: number, y: number, rx: number, ry: number, mid: [number, number]) {
  g.save();
  g.translate(x, y);
  g.scale(rx, ry);
  g.fillStyle = radial(g, 0, 0, 1, [[0, css(s.window[0], 0.7)], [mid[0], css(s.window[0], mid[1])], [1, css(s.window[0], 0)]]);
  disc(g, 0, 0, 1);
  g.restore();
}

/** Occasions with a place of their own; every other day shows a country. */
const placed = (s: Sky) => s.occasion === 'eid-adha' || s.occasion === 'mawlid' || s.occasion === 'new-year';

/** sun: from sunrise (0) to Maghrib (1), or -1 while it is down; hijriDay gives the moon its phase; view is a country. */
export function windowView(g: G, s: Sky, rtl: boolean, sun: number, hijriDay: number, view: string) {
  const { w: W, h: H } = WIN, CX = W / 2, CY = 336, RX = 352, RY = 300;
  const white: Rgb = s.dark ? s.light : [255, 255, 255];
  g.setTransform(1, 0, 0, 1, 0, 0);
  g.clearRect(0, 0, W, H);
  g.setTransform(rtl ? -1 : 1, 0, 0, 1, rtl ? W : 0, 0);
  g.save();
  g.clip(new Path2D(ARCH + 'Z'));
  g.fillStyle = linear(g, 0, 0, 0, H, ramp(s.window, [0, 0.4, 0.68, 0.86]));
  g.fillRect(0, 0, W, H);
  const night = sun < 0;
  if (night) for (let i = 0; i < 70; i++) {
    const x = (i * 197 + 61) % W, y = (i * 83 + 23) % 250;
    if (x > 250 && x < 600) continue;   // the words
    g.fillStyle = css(white, 0.35 + 0.2 * (i % 3));
    disc(g, x, y, 1 + (i % 3) * 0.5);
  }
  g.fillStyle = css(white, 0.4);
  for (let i = 0; i <= 96; i++) disc(g, CX - RX * cos((PI * i) / 96), CY - RY * sin((PI * i) / 96), 1);
  if (!night) {
    const x = CX - RX * cos(PI * sun), y = CY - RY * sin(PI * sun);
    g.lineWidth = 2.5;
    g.strokeStyle = linear(g, CX - RX, 0, max(CX - RX + 1, x), 0, [[0, css(s.sun, 0.15)], [1, css(s.sun)]]);
    g.beginPath();
    g.ellipse(CX, CY, RX, RY, 0, PI, PI + PI * sun);
    g.stroke();
    glow(g, x, y, 130, s.sun, 0.7);
    g.fillStyle = css(s.sun);
    disc(g, x, y, 15);
  } else if (s.occasion === 'last-ten') {
    const top = s.dim([223, 233, 255]);
    for (const [x, a] of [[-250, 0.5], [-120, 0.35], [0, 0.5], [120, 0.35], [250, 0.5]]) {
      g.fillStyle = linear(g, 0, 0, 0, 380, [[0, css(top, 0.42 * a)], [1, css(top, 0)]]);
      g.beginPath();
      g.moveTo(CX + x * 0.1, -20);
      g.lineTo(CX + x - 34, 380);
      g.lineTo(CX + x + 34, 380);
      g.fill();
    }
  } else if (hijriDay <= 26) moon(g, s, hijriDay, rtl);
  const road = s.occasion === 'new-year';
  /** A country is never mirrored: its buildings are real. */
  const country = (layer: 'far' | 'near') => {
    g.save();
    if (rtl) { g.translate(W, 0); g.scale(-1, 1); }
    drawView(g, s, view, layer);
    g.restore();
  };
  if (placed(s)) shape(g, road ? 'DUNES_FAR' : 'RIDGE', mix(s.window[2], s.ground, road ? 0.6 : 0.28), road ? 1 : 0.7);
  else country('far');
  wordsGround(g, s, CX, 222, 340, 190, [0.55, 0.52]);
  if (placed(s)) place(g, s);
  else country('near');
  const crown = (x: number) => 258 - 244 * sin(acos((CX - x) / 398));
  if (s.occasion === 'ramadan') {
    for (const [x, y, k] of [[128, 186, 1], [188, 124, 1.15], [246, 90, 0.8]]) for (const at of [x, W - x]) lantern(g, s, at, crown(at), y, k);
  } else if (s.occasion === 'eid-fitr' || s.occasion === 'eid-adha') {
    [[106, 208, 12], [146, 150, 0], [186, 196, 14], [226, 112, 10]].forEach(([x, y, r], i) => {
      for (const at of [x, W - x]) hung(g, s, at, crown(at), y, r, s.inlay![i]);
    });
  }
  g.restore();
}

/** The moon as it stands on this Hijri day: lit on the right while it grows, on the left while it wanes. */
function moon(g: G, s: Sky, day: number, rtl: boolean) {
  const age = max(2.6, day) / 29.53, r = 25, w = r * cos(2 * PI * age);
  glow(g, 690, 140, 60 + 40 * sin(PI * age), s.sun, 0.5);
  g.save();
  g.translate(690, 140);
  if (rtl) g.scale(-1, 1);   // the card is mirrored, the sky is not
  if (age > 0.5) g.scale(-1, 1);
  g.rotate((28 * PI) / 180);
  g.fillStyle = css(s.ground, 0.35);
  disc(g, 0, 0, r);
  g.beginPath();
  g.arc(0, 0, r, -PI / 2, PI / 2);
  g.ellipse(0, 0, max(0.5, abs(w)), r, 0, PI / 2, w > 0 ? -PI / 2 : (3 * PI) / 2, w > 0);
  g.fillStyle = css(s.sun);
  g.fill();
  g.restore();
}

/** What stands on the horizon. */
function place(g: G, s: Sky) {
  if (s.occasion === 'eid-adha') {
    shape(g, 'HARAM', s.ground);
    shape(g, 'HARAM_ARCHES', s.window[3], 0.5);
    shape(g, 'KAABA', own(s, 'kaaba'));
    shape(g, 'KAABA_SIDE', own(s, 'kaaba-side'));
    shape(g, 'KAABA_BAND', own(s, 'kaaba-band'));
    shape(g, 'HARAM_GROUND', mix(s.ground, [0, 0, 0], 0.2));
  } else if (s.occasion === 'mawlid') {
    shape(g, 'MADINAH', s.ground);
    shape(g, 'GREEN_DOME', own(s, 'green-dome'));
    g.lineWidth = 1.5;
    g.strokeStyle = css(own(s, 'green-dome-rib'));
    g.stroke(new Path2D(scenes.GREEN_DOME_RIBS));
    shape(g, 'FINIAL', own(s, 'kaaba-band'));
  } else shape(g, s.occasion === 'new-year' ? 'DUNES' : 'PALACE', s.ground);
}

function cord(g: G, s: Sky, x: number, from: number, y: number) {
  g.lineWidth = 1.4;
  g.strokeStyle = css(s.sun, 0.68);
  g.beginPath();
  g.moveTo(x, from);
  g.lineTo(x, y);
  g.stroke();
}

function lantern(g: G, s: Sky, x: number, from: number, y: number, k: number) {
  cord(g, s, x, from, y);
  const light = own(s, 'lantern-light'), body = own(s, 'lantern');
  glow(g, x, y + 22 * k, 46 * k, light, 0.6);
  g.save();
  g.translate(x, y);
  g.scale(k, k);
  g.lineWidth = 1.6;
  g.strokeStyle = css(s.sun);
  g.beginPath();
  g.arc(0, -3, 4, 0, 2 * PI);
  g.stroke();
  for (const part of ['CAP', 'GLASS', 'BARS', 'FOOT']) {
    const p = new Path2D(scenes['LANTERN_' + part]);
    if (part !== 'BARS') { g.fillStyle = css(part === 'GLASS' ? light : body); g.fill(p); }
    g.strokeStyle = css(part === 'BARS' ? body : s.sun);
    g.stroke(p);
  }
  g.restore();
}

/** A star of radius r on its cord, or a crescent for r 0: the Eids. */
function hung(g: G, s: Sky, x: number, from: number, y: number, r: number, c: Rgb) {
  cord(g, s, x, from, y);
  if (!r) {
    const a = canvas(40, 40), k = a.getContext('2d')!;
    k.fillStyle = css(s.sun);
    disc(k, 20, 20, 12);
    k.globalCompositeOperation = 'destination-out';
    disc(k, 26, 17, 10);
    g.drawImage(a, x - 20, y + 12 - 20);
    return;
  }
  const eight = (q: number, turn: number) => {
    g.beginPath();
    for (let m = 0; m < 16; m++) {
      const a = ((m * 22.5 + turn) * PI) / 180, k = m % 2 ? q * 0.7654 : q;
      g.lineTo(x + k * cos(a), y + r + k * sin(a));
    }
    g.closePath();
  };
  eight(r, 0);
  g.fillStyle = css(c);
  g.fill();
  g.lineWidth = 1.5;
  g.strokeStyle = css(s.sun);
  g.stroke();
  eight(r * 0.42, 22.5);
  g.fillStyle = css(s.sun);
  g.fill();
}

// ---------------------------------------------------------------- Greeting

/** The full-screen greeting's picture: the dome in the occasion's colours round an opening at its crown. */
export function greeting(g: G, s: Sky) {
  const W = 1920, H = 1080, CX = 960, CY = 540, R = 352;
  g.setTransform(1, 0, 0, 1, 0, 0);
  g.fillStyle = linear(g, 0, 0, 0, H, ramp(s.page, [0, 0.45, 1]));
  g.fillRect(0, 0, W, H);
  const z1 = { radius: 392, stars: 64, rings: 4 }, z2 = next(z1, 18, 80, 5), z3 = next(z2, 18, 96, 7);
  dome(g, CX, CY, [z1, z2, z3], s, W, H);
  g.fillStyle = radial(g, CX, CY, 1100, [[0, css(s.shade, 0)], [0.3, css(s.shade, 0)], [1, css(s.shade, 0.88)]]);
  g.fillRect(0, 0, W, H);

  const eye = new Path2D(), n = 32, at = (i: number) => [CX + R * cos((2 * PI * i) / n), CY + R * sin((2 * PI * i) / n)];
  for (let i = 0; i < n; i++) eye.arc(...lobe(at(i), at(i + 1)));
  eye.closePath();
  g.save();
  g.clip(eye);
  g.fillStyle = linear(g, 0, CY - R, 0, CY + R, ramp(s.window, [0, 0.45, 0.74, 0.92]));
  g.fillRect(CX - 400, CY - 400, 800, 800);
  g.save();
  g.translate(534, 480);
  shape(g, 'RIDGE', mix(s.window[2], s.ground, 0.28), 0.7);
  g.restore();
  const haram = s.occasion === 'eid-adha';
  g.fillStyle = css(s.ground);
  g.fillRect(560, haram ? 794 : 832, 800, 146);
  if (haram) { g.fillStyle = css(mix(s.ground, [0, 0, 0], 0.2)); g.fillRect(560, 829, 800, 111); }
  g.save();
  g.translate(haram ? 189 : 696, haram ? 407 : 585);
  g.scale(haram ? 1.1 : 0.62, haram ? 1.1 : 0.62);
  place(g, s);
  g.restore();
  wordsGround(g, s, CX, CY, 330, 180, [0.6, 0.45]);
  const crown = (x: number) => CY - sqrt(max(0, R * R - (x - CX) ** 2)) - 4;
  if (s.occasion === 'ramadan') {
    for (const [x, y, k] of [[706, 352, 1.15], [778, 300, 1.4], [850, 256, 1]]) for (const a of [x, W - x]) lantern(g, s, a, crown(a), y, k);
  } else {
    [[690, 392, 16], [745, 330, 0], [802, 336, 19], [860, 276, 14]].forEach(([x, y, r], i) => {
      for (const a of [x, W - x]) hung(g, s, a, crown(a), y, r, s.inlay![i]);
    });
  }
  g.restore();
  g.save();
  g.translate(0, 2);
  g.strokeStyle = 'rgba(5,6,15,.5)';
  g.lineWidth = 9;
  g.stroke(eye);
  g.restore();
  g.strokeStyle = css(mix(s.sun, s.text, 0.2));
  g.lineWidth = 3.5;
  g.stroke(eye);
}
