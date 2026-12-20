// Home's live content, from MainActivity.renderMinute and Screen.renderCountdown.
import tokens from '../../../afnon-mihrab/tokens.json';
import type { Ctx, Model } from '../lib/ctx';
import { fastOf, occasionOf } from '../lib/sky';
import { DHUHR, FAJR, MAGHRIB, SUNRISE, clock, duration, gregorian, hijri, secondsUntil } from '../lib/prayer';

const MIN = { ms: 1 / 60000, s: 1 / 60, min: 1 } as const;
const parseMin = (v: string) => { const m = /^([\d.]+)(ms|s|min)$/.exec(v)!; return Number(m[1]) * MIN[m[2] as keyof typeof MIN]; };
/** timing.approach: the arch turns gold-200 inside these last minutes. */
export const APPROACH_MIN = parseMin(tokens.timing.approach.$value);

export function prayerNames(c: Ctx) {
  const names = [...c.t.list('prayerNames')];
  if (c.day.friday) names[DHUHR] = c.t.s('jumuah');
  return names;
}

/** Arch label, name, countdown and sub lines (Home), with the approaching state. */
export function archModel(c: Ctx) {
  const { t, day, now, h24 } = c;
  const names = prayerNames(c);
  const nextTime = clock(t, day.nextTime, h24);
  let label = t.s('nextPrayer'), name = names[day.nextIndex];
  let sub = t.s('adhanAt') + ' ' + nextTime, sub2 = '';
  const occasion = occasionOf(day, c.prefs.occasions), fast = fastOf(day, c.prefs.occasions);
  if (day.friday && day.nextIndex === DHUHR) label = t.s('jumuahLabel');
  if (day.kahf) sub2 = t.s('kahf');
  if (day.ramadan) {
    sub2 = t.d((t.ar ? 'السحور حتى ' : 'Suhoor ends ') + clock(t, day.suhoorEnd, h24));
    if (day.nextIndex === MAGHRIB) {
      label = t.s('iftarIn');
      if (!occasion) name = t.s('iftar');
      sub = (occasion ? t.s('iftarAt') : t.list('prayerNames')[MAGHRIB]) + ' ' + nextTime;
    }
  }
  if (fast) sub2 = t.fast(fast, day.evening);
  // The city when there is room for it: the second line takes its place.
  if (!sub2) sub += t.sep() + day.city[t.lang];
  if (occasion) label = t.occasion(occasion, day.hijri.year);
  const left = secondsUntil(day.nextTime, now);
  return {
    left,
    html: { archLabel: label, archName: name, archCount: t.d(duration(left, true)), archSub: t.d(sub), archSub2: t.d(sub2) },
    attr: { arch: { 'data-state': left <= APPROACH_MIN * 60 ? 'approaching' : 'rest' }, archCount: { 'data-long': String(left >= 3600) } },
  };
}

/** The six prayer cells: now (plaster), next (gold ring), past (dim), coming. */
export function cellsHtml(c: Ctx) {
  const { t, day, now, h24 } = c;
  const names = prayerNames(c);
  return day.times.map((time, i) => {
    let tag = i === day.nowIndex ? t.s('nowTag') : i === day.nextIndex ? t.s('nextTag') : '';
    if (day.ramadan && i === FAJR) tag = t.s('suhoorTag');
    if (day.ramadan && i === MAGHRIB) tag = t.s('iftarTag');
    const state = i === day.nowIndex ? 'now' : i === day.nextIndex ? 'next' : time <= now ? 'past' : 'up';
    return `<div class="cell" data-state="${state}"><span class="head"><span class="name">${names[i]}</span><span class="tag caps">${tag}</span></span><span class="time num">${clock(t, time, h24, 0.55)}</span></div>`;
  }).join('');
}

/** The weather card's example: this page asks no weather service, so it is always 22°, partly cloudy. */
const SAMPLE = { temp: 22, high: 26, low: 15, code: 2 };

export function homeModel(c: Ctx): Model {
  const { t, day, now, h24 } = c;
  const arch = archModel(c);
  const minutes = Math.ceil(arch.left / 60);
  const names = prayerNames(c);
  const unit = c.prefs.weather ?? 'c', f = unit === 'f';
  return {
    html: {
      clock: clock(t, now, h24, 0.4),
      gdate: gregorian(t, now),
      hdate: hijri(t, day),
      ...arch.html,
      cells: cellsHtml(c),
      skyTemp: t.degrees(SAMPLE.temp, f),
      skyCity: day.city[t.lang],
      skyWords: t.sky(SAMPLE.code),
      skyHigh: '↑ ' + t.degrees(SAMPLE.high, f),
      skyLow: '↓ ' + t.degrees(SAMPLE.low, f),
      cardTitle: t.apTitle(names[day.nextIndex], minutes, duration(arch.left, false)),
      cardSub: t.apSub(clock(t, day.nextTime, h24)),
    },
    attr: {
      ...arch.attr,
      sky: { 'data-on': String(unit !== 'off'), 'data-day': String(now >= day.times[SUNRISE] && now < day.times[MAGHRIB]) },
      card: { 'data-for': String(day.nextTime.getTime()), 'data-left': String(arch.left) },
    },
  };
}
