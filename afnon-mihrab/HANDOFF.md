# Afnon — Mihrab home screen · implementation handoff

Paste this into Claude Code with the `design/` folder in the repo.

> Home has changed since: it is now the grid in "Home: the bento grid" at the end of this file, which replaces
> `design/Home.dc.html`'s layout, Home's part of `FocusMap.dc.html` and the favourites below.

## Target
Android TV launcher (HOME intent) for a TCL 55P7K: 1920×1080, ~1.8 GB RAM, weak GPU, D-pad remote only
(Up/Down/Left/Right/OK/Back/Home). Fully offline. Arabic (RTL, default) and English (LTR).

## Source of truth
`design/*.dc.html` are the screens, written in a templating format (`{{holes}}`, `<sc-for>`, `<sc-if>`,
`<dc-import>`) that needs the design canvas runtime, so they won't render on their own in a browser. Read them
as spec: layout and inline styles are in the markup; data, strings (tables `t`) and focus states are in the
`renderVals()` block at the bottom of each file. The rendered canvas is the visual reference.
- Core screens (both languages via a `locale` prop): `Home`, `AllApps`, `PrayerDay`, `ApproachVideo`,
  `Screensaver`, `Inputs`, `Settings`.
- `Home` also takes `mode` = normal | approach | now | friday | ramadan and `focus` = panel | app.
- `*_EN.dc.html` / `*_AR.dc.html` are thin wrappers that set those props.
- Spec boards: `Tokens`, `Components`, `FocusMap`, `RTLNotes`. `canvas.json` is the board index.
- `Main`, `B-Mihrab`, `C-DayLine` are the early exploration directions — ignore for implementation.

## Tokens (px at 1080p)
Colours: lapis-900 #0C1B33 ground · lapis-800 #12264A surface · lapis-700 #1A3360 raised ·
gold-400 #D8B46A accent/focus fill · gold-200 #F0D79C approaching · plaster-100 #EFE7D6 text/ring/now ·
mist-400 #9FB0CC secondary. Screensaver: #000, text #A69F90.
Type: Marcellus (EN display), Amiri 700 (AR display), Amiri 400 (sacred text, gold), Alexandria 300–600 (UI).
Sizes 150/96/88/64/52/40/30/26/22/20; minimum 20. No letter-spacing on Arabic.
Spacing 8·12·16·24·32·48·64·96. Safe area 96 inline / 56 block. Radii 8/14/18/24/pill.
Focus: gold fill + 4 px plaster ring, 6 px gap, scale 1.06 (rows 1.04). 120 ms cubic-bezier(.2,.8,.2,1).
Motion: transform/opacity only; no blur, no video, no shadows beyond a solid ring.

## Behaviour
- Arch (600×900, start side) always shows the next prayer + countdown; its crown holds Qur'an 4:103 and
  is never covered or focusable. OK on the arch → Prayer day.
- Focus map and Back/Home/hold-OK rules: see `FocusMap.dc.html`. In RTL all Left/Right swap.
- Reminder N min before (10/15/off): toast on Home (takes focus); over other apps a non-focusable
  overlay banner top-end, 12 s, hold Home opens Afnon (needs SYSTEM_ALERT_WINDOW / overlay permission).
- At prayer time: full call screen, "Play adhan" focused, Back dismisses, auto-close after 10 min.
- Friday: Dhuhr becomes Jumu'ah + Al-Kahf line. Ramadan: Iftar countdown in arch, Suhoor line.
- Screensaver after idle: black, dim arch outline + clock + next prayer, drifts every 60 s.
- Prayer times computed on-device (e.g. Adhan library): location, method (default Egyptian General
  Authority of Survey), Asr school, Hijri adjustment, digits (Western/Eastern) independent of language, 12/24 h.
- Example data: Fajr 04:38 · Sunrise 06:03 · Dhuhr 11:38 · Asr 14:48 · Maghrib 17:13 · Isha 18:31 · Cairo · Qibla 136°.

## Apps
Favourites in order: YouTube, Shahid, Claude Code TV, BrowseHere. Others: YouTube Music, Beach Buggy
Racing, Google Play Games, Google Play Store, File Manager +, MagiConnect, Media Player, Salaty, Settings.
Tiles show the app's own banner/icon at runtime; the mock uses neutral glyphs.

## Home: the bento grid
Sizes in px at 1080p, start edge first (Arabic mirrors it); in `tokens.json` as `layout.bento`. Cards are radius 24,
24 apart, inside the safe area; their ground is in "The dome and the sky of the hour" below.

| Card | x, y, w × h | Content | OK |
|---|---|---|---|
| Next prayer | 96, 56, 852 × 408 | The window (below): one centred column with the label or the occasion, the prayer's name, the countdown, the adhan's time with a second line when there is one (Friday, Ramadan, a fast), and the Today & Qibla button | The button: Prayer day |
| Clock | 972, 56, 852 × 192 | Clock, Hijri then Gregorian date; from the end edge Settings, night mode, Inputs (if the TV has any), Wi-Fi, 72 round, 16 apart | Each button |
| Weather | 972, 272, 414 × 192 | Sky icon, temperature, city; condition, high and low. "—" when there is none newer than 3 h | Not focusable |
| Radio | 1410, 272, 414 × 192 | Level bars, station, where it is, state. Gold outline while on. 852 wide from 972 when the weather is off | Play/stop; hold OK: the panel (Play/Stop, Station, Screen off) |
| Prayer times | 96, 488, 1728 × 120 | Six cells, 12 apart | Not focusable |
| Apps | 96, 632, rows of six 268 × 160 | The 11 most used, then All apps right after the last one | Open |
| Key hints | 96, 990 | | |

The verse (4:103) stays in the full arch on Prayer day. The window's outline turns plaster when its button has
focus and gold-200 in the last 15 minutes. The wide radio card scales 1.02 so its ring stays inside the gap. The radio
panel hangs from y 488 at the end side; the reminder card and the Inputs panel are as before.

Focus map (LTR; Left and Right swap in Arabic). Moves not listed do nothing.

| From | Left | Right | Up | Down |
|---|---|---|---|---|
| Today & Qibla | | Radio | | First app |
| Wi-Fi · Inputs · Night · Settings | The one before; from Wi-Fi, Today & Qibla | The next one | | Radio |
| Radio | Today & Qibla | | Settings | Last app of the first row |
| Apps, first row | The one before | The next one | Columns 1–3 Today & Qibla, 4–6 Radio | The app below, or the last one |
| Apps, second row | The one before | The next one | The app above | |

Back closes what is open and returns to where it was opened from (the reminder card: Today & Qibla); with nothing
open it goes to Today & Qibla. The Home button closes any panel and goes to Today & Qibla. The apps change places only when Home
comes back to the front, and focus stays on the app it was on.

## The dome and the sky of the hour
Home, All apps and Prayer day stand on one picture: the page in the hour's colours, under one cupola of the eight-pointed
star-and-cross lattice. On Home it is centred on the window (522, 318 from the start edge) and the cards are part of the
picture: the same dome, carved deeper, with light falling from their top start corner. It stays quiet under words. Settings,
the call and the screensaver keep plain lapis.

Colours are `color.sky` (Fajr · day · Asr · Maghrib · Isha) and `color.occasion` in `tokens.json`, dimmed by
`tokens.night.json` at night. The hours change at Fajr, sunrise, Asr, Maghrib and Isha.

The window, on the 852 × 408 card: straight jambs and 21 lobes; a palace on its hill with mountains behind. The sun goes
from sunrise at the start edge to Maghrib at the end edge on a dotted arc. At night there are stars and the moon of the
Hijri date, lit on its true side in both directions of reading; none from the 27th on.

| Occasion | Days (from the Maghrib before, with the Hijri adjustment) | Window | Greeting |
|---|---|---|---|
| Ramadan | The month | Lanterns | Once, full screen |
| The last ten | Nights from the eve of the 21st, Maghrib to Fajr | Light from above, no moon | |
| Eid al-Fitr | 1–3 Shawwal | Hung stars and crescents | Once, full screen |
| Eid al-Adha | 10–13 Dhu al-Hijjah | The Haram, hung stars and crescents | Once, full screen |
| Hijri new year | 1 Muharram | The road through the dunes | |
| Mawlid | 12 Rabi' al-Awwal; can be turned off alone | The Prophet's Mosque and palms | |
| Arafah, Ashura | 9 Dhu al-Hijjah, 10 Muharram | Nothing changes but one line: the day, and that fasting it is Sunnah | |

On an occasion the dome's stars are filled with four colours; on other days it is plain. Any button closes the greeting,
and a reminder or the call comes before it. Nothing in the dome or the window moves by itself: the picture is drawn once
on a worker thread and fades in over 500 ms; the window is drawn again as the sun moves.
