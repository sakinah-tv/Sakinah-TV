// The colours of the moment (Sky.java) and the days Home celebrates (Occasion.java), from tokens.json.
import tokens from '../../../afnon-mihrab/tokens.json';
import night from '../../../afnon-mihrab/tokens.night.json';
import type { Ctx } from './ctx';
import { ASR, FAJR, ISHA, MAGHRIB, SUNRISE, type PrayerDay } from './prayer';

export type Occasion = 'ramadan' | 'last-ten' | 'eid-fitr' | 'eid-adha' | 'new-year' | 'mawlid';
export type Occasions = 'all' | 'no_mawlid' | 'off';
export type Rgb = [number, number, number];

/** Occasion.of: by the Hijri date shown, which turns at Maghrib. */
export function occasionOf(day: PrayerDay, choice: Occasions = 'all'): Occasion | null {
  if (choice === 'off') return null;
  const { day: d, month } = day.hijri;
  if (month === 8) return d >= 21 && day.dark ? 'last-ten' : 'ramadan';
  if (month === 9) return d <= 3 ? 'eid-fitr' : null;
  if (month === 11) return d >= 10 && d <= 13 ? 'eid-adha' : null;
  if (month === 0) return d === 1 ? 'new-year' : null;
  return month === 2 && d === 12 && choice !== 'no_mawlid' ? 'mawlid' : null;
}

/** Occasion.fast: the day of Arafah or of Ashura, for one quiet line. */
export function fastOf(day: PrayerDay, choice: Occasions = 'all'): 'arafah' | 'ashura' | null {
  if (choice === 'off') return null;
  const { day: d, month } = day.hijri;
  return month === 11 && d === 9 ? 'arafah' : month === 0 && d === 10 ? 'ashura' : null;
}

export const rgb = (hex: string): Rgb => [1, 3, 5].map((i) => parseInt(hex.slice(i, i + 2), 16)) as Rgb;
export const mix = (a: Rgb, b: Rgb, t: number) => a.map((v, i) => Math.round(v + (b[i] - v) * t)) as Rgb;
export const css = (c: Rgb, a = 1) => (a === 1 ? `rgb(${c})` : `rgba(${c},${a})`);

type Group = Record<string, { $value: string }>;
const KEYS = ['top', 'upper', 'lower', 'horizon', 'sun', 'ground', 'page-top', 'page-middle', 'page-end', 'light', 'shade'];
const INLAY = ['inlay-1', 'inlay-2', 'inlay-3', 'inlay-4'];
const group = (g: Group, keys: string[]) => keys.map((k) => rgb(g[k].$value));
const C = tokens.color as unknown as Record<string, Record<string, Group>>;
const one = (t: unknown, key: string) => rgb((t as { color: Group }).color[key].$value);
const DAY_INKS = { ground: one(tokens, 'lapis-900'), text: one(tokens, 'plaster-100') };
const NIGHT_INKS = { ground: one(night, 'lapis-900'), text: one(night, 'plaster-100') };
/** The hour each occasion's colours were chosen for. */
const HOME_HOUR: Record<Occasion, string> = {
  ramadan: 'asr', 'last-ten': 'isha', 'eid-fitr': 'day', 'eid-adha': 'day', 'new-year': 'maghrib', mawlid: 'maghrib',
};

export type Sky = {
  window: Rgb[]; page: Rgb[]; inlay: Rgb[] | null; sun: Rgb; ground: Rgb; light: Rgb; shade: Rgb;
  text: Rgb; card: Rgb; raised: Rgb; quiet: Rgb; hint: Rgb;
  occasion: Occasion | null; dark: boolean; dim: (c: Rgb) => Rgb; key: string;
};

function hourOf({ day, now }: Pick<Ctx, 'day' | 'now'>) {
  const { times } = day;
  return day.nextIndex === FAJR ? 'isha' : now < times[SUNRISE] ? 'fajr' : now < times[ASR] ? 'day'
    : now < times[MAGHRIB] ? 'asr' : now < times[ISHA] ? 'maghrib' : 'isha';
}

export function skyOf(hour: string, occasion: Occasion | null, dark: boolean): Sky {
  let c = group(C.sky[hour], KEYS);
  if (occasion) {
    const o = group(C.occasion[occasion], [...KEYS, ...INLAY]);
    if (hour !== HOME_HOUR[occasion]) c.forEach((v, i) => { o[i] = mix(o[i], v, i < 6 ? 0.5 : 0.3); });
    c = o;
  }
  const { ground: black, text } = dark ? NIGHT_INKS : DAY_INKS;
  const dim = (v: Rgb) => (dark ? mix(black, v, 0.34) : v);
  c = c.map(dim);
  const [light, shade] = [c[9], c[10]];
  const card = mix(c[7], shade, 0.72);
  return {
    window: c.slice(0, 4), page: c.slice(6, 9), inlay: c.length > 11 ? c.slice(11) : null, sun: c[4], ground: c[5], light, shade,
    text, card, raised: mix(card, light, 0.12), quiet: mix(card, text, 0.76), hint: mix(c[8], text, 0.86),
    occasion, dark, dim, key: `${hour}/${occasion}/${dark}`,
  };
}

export const skyAt = (c: Ctx) => skyOf(hourOf(c), occasionOf(c.day, c.prefs.occasions), !!c.prefs.night);

/** The stage's colours on the screens that take the hour's: under the names the components already use, and a few more. */
export const skyVars = (s: Sky): Record<string, string> => ({
  '--color-lapis-800': css(s.card), '--color-lapis-700': css(s.raised), '--color-mist-400': css(s.quiet),
  '--color-lapis-800-60': css(s.card, 0.6), '--sky-hint': css(s.hint), '--sky-line': css(s.light, 0.24), '--sky-dash': css(s.light, 0.5),
  '--sky-past': css(s.shade, 0.62), '--sky-cell': css(s.shade, 0.8), '--sky-round': css(s.shade, 0.82), '--sky-button': css(s.shade, 0.6),
  '--sky-arch': css(mix(s.sun, s.text, 0.2)), '--sky-page': `linear-gradient(${css(s.page[0])}, ${css(s.page[1])} 45%, ${css(s.page[2])})`,
});

/** The screens drawn in the hour's colours, over a Backdrop. */
export const hasSky = (screen?: string) => screen === 'home' || screen === 'prayer-day' || screen === 'apps';
