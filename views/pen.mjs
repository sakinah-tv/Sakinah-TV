// Draws a view as data: every shape becomes a line of text that the app (Views.java), the phone app and the site
// (site/src/lib/views.ts) all read, so a country looks the same everywhere and is only drawn once.
//
//   # id|…          the words (words.mjs): landmark, city, country, fact, in English then Arabic
//   @ id layer      a view's far or near layer starts
//   c <colour>      the colour of what follows
//   f <path>        fill it        s <width> <path>   stroke it, round ends
//
// Colours follow the hour, so they are named, not fixed (last number: alpha):
//   own RRGGBB k a  a real colour as it looks at this hour; k lifts or sinks it
//   ground t a      the skyline's own colour, t of the way to black
//   sky i t a       the sky's colour i (0 top … 3 horizon), t of the way to the skyline: distance
//   snow t a        the lower sky, t of the way to the light
//   lamp a          a window: lit from Asr to sunrise, dark by day
//   light a, text a the hour's light; the words' plaster
// Paths: M L Q C Z as in SVG, and E cx cy rx ry start sweep (degrees), all apart by spaces.
export const W = 852, H = 420;
const { PI, cos, sin } = Math;
const n = (v) => String(Math.round(v * 10) / 10);

export function pen() {
  const out = [];
  let d = [], colour = '';
  const to = (op, ...v) => d.push(op, ...v.map(n));
  const g = {
    lines: out,
    begin() { d = []; },
    move: (x, y) => to('M', x, y),
    line: (x, y) => to(d.length ? 'L' : 'M', x, y),
    quad: (...v) => to('Q', ...v),
    curve: (...v) => to('C', ...v),
    oval: (x, y, rx, ry = rx, start = 0, sweep = 360) => to('E', x, y, rx, ry, start, sweep),
    close: () => d.push('Z'),
    fill() { out.push('f ' + d.join(' ')); },
    stroke(w) { out.push(`s ${n(w)} ` + d.join(' ')); },
    ink(c) { if (c !== colour) out.push('c ' + (colour = c)); },
  };
  const k = (v) => String(Math.round(v * 100) / 100);
  const p = {
    g, W, H,
    own: (hex, lift = 1, a = 1) => g.ink(`own ${hex.slice(1)} ${k(lift)} ${k(a)}`),
    ground: (t = 0, a = 1) => g.ink(`ground ${k(t)} ${k(a)}`),
    sky: (i, t, a = 1) => g.ink(`sky ${i} ${k(t)} ${k(a)}`),
    snow: (t, a = 1) => g.ink(`snow ${k(t)} ${k(a)}`),
    lamp: (a = 1) => g.ink(`lamp ${k(a)}`),
    light: (a) => g.ink(`light ${k(a)}`),
    text: (a) => g.ink(`text ${k(a)}`),
    far: (t = 0.3, a = 1) => p.sky(2, t, a),
    poly(...v) { g.begin(); for (let i = 0; i < v.length; i += 2) g.line(v[i], v[i + 1]); g.close(); g.fill(); },
    rect(x, y, w, h = H - y) { p.poly(x, y, x + w, y, x + w, y + h, x, y + h); },
    disc(x, y, r, ry = r) { g.begin(); g.oval(x, y, r, ry); g.fill(); },
    hemi(x, y, r, f = 1) { g.begin(); g.oval(x, y, r, r * f, 180, 180); g.close(); g.fill(); },
    onion(x, y, r, h, bulge = 1.12) {
      g.begin(); g.move(x - r * 0.92, y);
      g.curve(x - r * bulge * 1.1, y - h * 0.42, x - r * 0.62, y - h * 0.72, x, y - h);
      g.curve(x + r * 0.62, y - h * 0.72, x + r * bulge * 1.1, y - h * 0.42, x + r * 0.92, y); g.close(); g.fill();
    },
    /** The meridians on an onion dome. */
    ribs(x, y, r, h, w = 1.4, at = [-0.72, -0.4, 0, 0.4, 0.72]) {
      for (const q of at) { g.begin(); g.move(x + r * 0.92 * q, y); g.curve(x + r * 1.2 * q, y - h * 0.42, x + r * 0.62 * q, y - h * 0.72, x, y - h); g.stroke(w); }
    },
    /** A small crescent on its rod. */
    finial(x, y, h) {
      p.rect(x - 0.8, y - h, 1.6, h); p.disc(x, y - h * 0.3, 2);
      g.begin(); g.oval(x, y - h - 3.4, 3.6, 3.6, -45, 270); g.oval(x, y - h - 5, 2.7, 2.7, 216, -252); g.close(); g.fill();
    },
    /** A pointed opening standing on y. */
    arch(x, y, w, h) {
      g.begin(); g.move(x - w / 2, y); g.line(x - w / 2, y - h * 0.6); g.quad(x - w / 2, y - h * 0.85, x, y - h);
      g.quad(x + w / 2, y - h * 0.85, x + w / 2, y - h * 0.6); g.line(x + w / 2, y); g.close(); g.fill();
    },
    arches(x, y, w, h, count, step) { for (let i = 0; i < count; i++) p.arch(x + i * step, y, w, h); },
    merlons(x, y, w, count, h = 6) { const q = w / count; for (let i = 0; i < count; i++) p.rect(x + i * q + q * 0.2, y - h, q * 0.6, h + 1); },
    teeth(x, y, w, count, h = 8) { const q = w / count; for (let i = 0; i < count; i++) p.poly(x + i * q, y + 1, x + (i + 0.5) * q, y - h, x + (i + 1) * q, y + 1); },
    /** A round Ottoman minaret with its balconies. */
    pencil(x, y, w, balconies, cone = 34) {
      p.rect(x - w / 2, y, w); p.poly(x - w * 0.62, y, x, y - cone, x + w * 0.62, y); p.rect(x - 0.6, y - cone - 8, 1.2, 10);
      for (const b of balconies) { p.poly(x - w * 0.5, b + 8, x - w * 1.02, b, x + w * 1.02, b, x + w * 0.5, b + 8); p.rect(x - w * 1.02, b - 4, w * 2.04, 4.5); }
    },
    palm(x, y, h, lean = 0) {
      const tx = x + lean, ty = y - h;
      g.begin(); g.move(x, y); g.quad(x, y - h * 0.5, tx, ty); g.stroke(3.4);
      for (let i = 0; i < 9; i++) {
        const a = PI + (PI * i) / 8, l = h * 0.34 + 6;
        g.begin(); g.move(tx, ty); g.quad(tx + l * 0.62 * cos(a), ty + l * 0.8 * sin(a) - 4, tx + l * cos(a), ty + l * sin(a) * 0.5 + 12); g.stroke(2.6);
      }
    },
    hills(...v) {
      g.begin(); g.move(0, H); g.line(v[0], v[1]);
      for (let i = 2; i < v.length; i += 2) g.quad(v[i - 2], v[i - 1], (v[i - 2] + v[i]) / 2, (v[i - 1] + v[i + 1]) / 2);
      g.line(W, v[v.length - 1]); g.line(W, H); g.close(); g.fill();
    },
    peaks(...v) { p.poly(0, H, ...v, W, H); },
    foot(y = 372) { p.ground(0.25); p.rect(0, y, W); },
    /** Water to the foot, with the light on it. */
    water(y, from = 0, to_ = W) {
      p.sky(1, 0.6); p.rect(from, y, to_ - from); p.light(0.2);
      for (let i = 0; i < 34; i++) { const x = from + ((i * 97) % (to_ - from - 12)), v = y + 6 + ((i * 13) % 40); g.begin(); g.move(x, v); g.line(x + 18 + (i % 4) * 9, v); g.stroke(1.4); }
    },
    gulls(...list) {
      p.text(0.75);
      for (const [x, y, q] of list) { g.begin(); g.move(x - 9 * q, y - 3 * q); g.quad(x - 4 * q, y - 7 * q, x, y); g.quad(x + 4 * q, y - 7 * q, x + 9 * q, y - 3 * q); g.stroke(1.8); }
    },
    star(x, y, r, turn = 0) {
      g.begin(); for (let m = 0; m < 16; m++) { const a = ((m * 22.5 + turn) * PI) / 180, q = m % 2 ? r * 0.7654 : r; g.line(x + q * cos(a), y + q * sin(a)); } g.close(); g.fill();
    },
  };
  return p;
}
