# Sakinah TV: design spec

What the screens look like and why, for anyone changing one. Numbers and colours live in `tokens.json` (night mode's in
`tokens.night.json`); this file says how they are used. `design/` holds the boards of Afnon's original design, kept for
reference and for merges; they are not this app's look.

## Target
A TCL 55P7K: 1920 × 1080, about 1.8 GB of memory, a weak GPU, and a remote with arrows, OK, Back and Home. Arabic (right to
left) is the default, English the mirror image. All sizes are px at 1080p, start edge first, scaled for other screens.

## The idea
One room. Its ceiling is an Andalusian dome of eight-pointed stars, the same on every screen. Its window looks out on the
Muslim world: the sky is the hour's, the place is the day's. Everything else is glass, so the room shows through it. Nothing
moves by itself, and no number ticks: the time left is in hours and minutes, then in minutes.

## Colour and type
- The names of the tokens are Afnon's, kept for merging: `gold-400` is turquoise (#8FE3D6), the accent; `gold-200` its light
  step; `lapis-*` the night blues; `plaster-100` the main text; `mist-400` the second text off the dome.
- On the dome, surfaces and second text come from `Sky` (`card`, `raised`, `quiet`, `hint`), so they stay readable in each
  hour's colours. Warm amber (`current.*`) means now, turquoise means next, and only that.
- `color.sky` has the five hours (Fajr, day, Asr, Maghrib, Isha; they change at those times and at sunrise) and
  `color.occasion` the occasions. Night mode dims all of it to about a third of the light.
- Marcellus for English display, Amiri bold for Arabic display, Amiri regular for sacred text, Alexandria for the rest.
  Nothing under 20 px. No letter-spacing on Arabic.

## Surfaces
- **The page** (`Backdrop.page`): the hour's gradient and the dome, drawn once into one bitmap on a worker thread.
- **Glass** (`Glass`): a tint, one soft reflection and a thin light edge. Radius 34 for panels, 30 for tiles, 22 for rows and
  cells. No blur: the dome is drawn into the cards, a little deeper.
- **Focus**: the pane turns to bright pearl with dark text, a 3 px light rim, and grows by 2 to 6 % depending on its size, in
  120 ms. It must read from across a room, so focus is never only a change of colour.

## Motion
Transform and opacity only. Focus 120 ms, panels 240 ms, overlays 200 ms. No blur, video or shadows.

## Home

| Card | x, y, w × h | What | OK |
|---|---|---|---|
| Next prayer | 96, 56, 852 × 408 | The window: the label or the occasion, the prayer, the countdown, the adhan's time and a second line (a fast, iftar and suhoor), and the Today & Qibla button | Today's prayers |
| Clock | 972, 56, 852 × 192 | Clock, Hijri then Gregorian date. Round buttons: Wi-Fi, Inputs, Night mode, Coffee, Settings; those the TV or `Brand` lacks are left out | Each button |
| Weather | 972, 272 | Sky, temperature, city, high and low; "—" when older than 3 h | Not focusable |
| Radio, Quran | Beside it, 192 high | The station or reciter, and Play or Stop. They share the width when the weather is off | Play or stop; hold: the panel |
| Prayer times | 96, 488, 1728 × 120 | Six cells on one rail: now in amber, next in turquoise | Not focusable |
| Apps | 96, 632, rows of six 268 × 160 | The 11 most used, then All apps | Open |
| Foot | 96, 990 | Key hints; at the end side the window's place, and one note when there is one: an update, adhkar, Al-Kahf | The note |

The focus map, English; Left and Right swap in Arabic. Moves not listed do nothing.

| From | Left | Right | Up | Down |
|---|---|---|---|---|
| Today & Qibla | | Radio | | First app |
| The clock's buttons | The one before; from the first, Today & Qibla | The next | | Radio from the first two, Quran from the rest |
| Radio | Today & Qibla | Quran | Wi-Fi | Fifth app |
| Quran | Radio | | Settings | Sixth app |
| Apps, first row | The one before | The next | Columns 1–3 Today & Qibla, 4–5 Radio, 6 Quran | The app below, or the last |
| Apps, second row | The one before | The next | The app above | The note, if there is one |

Back closes what is open and goes back to where it was opened from; with nothing open it goes to Today & Qibla, as the Home
button does. The apps change places only when Home comes back to the front, never while it is being looked at.

## The window
852 × 408: straight jambs and 21 lobes. From back to front: the hour's sky, stars at night, the sun or the moon, the far
layer, the near layer, the ground, and a soft shade behind the words.
- The sun goes from sunrise at the start edge to Maghrib at the end edge on a dotted arc. The moon is the Hijri date's, lit on
  its true side in both languages; none from the 27th on.
- **Fourteen countries**, one a day (`views/`, written to `assets/views.txt`): a landmark at one side, its land or a second
  building at the other, the middle left quiet for the words. Two layers of flat shapes in the hour's own colours, so that each
  view suits each hour. Only the view changes with the day; the wall round the window is always the page's dome.
- The phone app's header and the app's icon are the same window.

## Occasions

| Occasion | Days (from the Maghrib before, with the Hijri adjustment) | Window | Greeting |
|---|---|---|---|
| Ramadan | The month | Lanterns | Once, full screen |
| The last ten | Nights from the eve of the 21st, Maghrib to Fajr | Light from above, no moon | |
| Eid al-Fitr | 1–3 Shawwal | Hung stars and crescents | Once, full screen |
| Eid al-Adha | 10–13 Dhu al-Hijjah | The Haram, hung stars and crescents | Once, full screen |
| Hijri new year | 1 Muharram | The road through the dunes | |
| Mawlid | 12 Rabi' al-Awwal; can be turned off alone | The Prophet's Mosque and palms | |
| Arafah, Ashura | 9 Dhu al-Hijjah, 10 Muharram | Nothing changes but one line: the day, and that fasting it is Sunnah | |

On an occasion the dome's stars are filled with four colours; on other days it is plain. Any button closes the greeting, and
a reminder or the call comes before it. `sky.placed()` says that the occasion brings its own place, so the day's country waits.

## The other screens
- **Today's prayers**: the arch (600 × 900) with the verse 4:103 and the countdown, six rows with what will be heard for each,
  and the Qibla. OK on a row chooses its sound: full adhan, spoken time, silent.
- **Adhkar**: one to a page, the Arabic in Amiri, then the meaning in English, the source, and one large button that counts.
- **The call**: a round window over whatever is playing, with Stop adhan and Close. It closes when the adhan ends, or when Settings
  says. If nothing is heard, it says why.
- **Settings**: nine sections at the start side, rows at the end side. A row says what it does under its name.
- **Choosers** (cities, reciters, sounds): full-width rows, one level at a time; Back goes up a level. Nothing is saved before
  the last step.
- **First run**: three rows (city, home button, reminders) and Done. Each says where it stands.
- **Screensaver**: the day's view across the screen at night, very dim, with the clock and the next prayer; it shifts every minute.
- **The phone app**: the same window, glass and fonts, with the step it is at drawn in the window's sky.

## Words
Short, plain, and the same in both languages. A setting says what will happen, not how. When something fails, the screen says
what happened and what to press. Quranic text is exact, with its surah and ayah; a hadith has its collection and number.
