<div align="center">

# Sakinah TV · سكينة تي في

**A home screen for Android TV, built around the prayer day.**

<p dir="rtl"><b>شاشة رئيسية لتلفاز أندرويد، يدور يومها حول الصلاة: المواقيت والأذان والقبلة والقرآن والأذكار.</b></p>

**[Install it on your TV](#install)** · **[التثبيت على التلفاز](#quick-start-ar)**

Sakinah TV is free. [Support development on Ko-fi](https://ko-fi.com/gedoosman) if you like. · سكينة تي في مجاني. [ادعم التطوير إن أحببت](https://ko-fi.com/gedoosman)

![Sakinah TV's home screen in Arabic at sunset](docs/screenshots/home-ar.webp)

</div>

> إِنَّ الصَّلَاةَ كَانَتْ عَلَى الْمُؤْمِنِينَ كِتَابًا مَّوْقُوتًا · النساء ١٠٣
>
> *Indeed, prayer has been decreed upon the believers at fixed times.* (An-Nisa 4:103)

Sakinah TV takes the place of the TV's own home screen. The next prayer and its countdown sit in an arched window on
the sky, whose colours follow the hour and whose view is a different Muslim country each day. Around it are the clock,
the weather, Quran and radio, the day's six times and the apps you use most. The adhan comes to the TV by itself.

Available in Arabic (right to left), English, Spanish, French, Indonesian and Turkish. Free, with no ads and no account. Tested on a **TCL Google TV (Android 12)**
with only the remote; see [Tested TVs](docs/tested-tvs.md) for the others.

It is built on [Afnon](https://github.com/egyjs/afnon-android-tv-launcher) by egyjs and its contributors (MIT), and keeps
taking its improvements ([how](docs/from-afnon.md)).

## Screens

| | |
|---|---|
| ![Home at noon](docs/screenshots/noon-en.webp) | ![Today's prayers and Qibla](docs/screenshots/prayer-day-en.webp) |
| **Home.** One dome on every screen, in the colours of the hour. Here at noon, with Istanbul in the window. | **Today's prayers.** Each time, what will be heard for it, and the Qibla from where you sit. |
| ![The call to prayer](docs/screenshots/call-en.webp) | ![Morning adhkar](docs/screenshots/adhkar-en.webp) |
| **The call.** It comes up over whatever is playing, with the adhan. | **Morning and evening adhkar.** One to a page, with its source and its count. |
| ![The prayer reminder over a film](docs/screenshots/reminder-en.webp) | ![The break reminder over a film](docs/screenshots/breaks-en.webp) |
| **Before a prayer.** A small reminder over other apps, 5 to 30 minutes ahead. | **Screen breaks.** A silent reminder every hour of watching. |
| ![The Quran panel](docs/screenshots/quran-en.webp) | ![Settings](docs/screenshots/settings-en.webp) |
| **Quran and radio.** OK plays and stops; holding OK offers a surah, another reciter, a sleep timer, or the screen off. | **Settings on the TV.** Everything with the arrows and OK. |
| ![The weather panel](docs/screenshots/weather-en.webp) | ![All apps](docs/screenshots/apps-en.webp) |
| **Weather.** What is coming, at each of the next five prayers and on the next three days. | **All apps.** The most used first; hold OK to pin one to Home or hide it. |
| ![Ramadan](docs/screenshots/ramadan-en.webp) | ![Eid greeting](docs/screenshots/eid-en.webp) |
| **Ramadan.** Lanterns, iftar and suhoor. | **The two Eids** open with a greeting, once. |
| ![Screensaver](docs/screenshots/screensaver-en.webp) | ![Night mode](docs/screenshots/night-en.webp) |
| **Screensaver.** The day's landmark, dim, with the clock and the next prayer. | **Night mode.** From Isha to Fajr automatically, or always on or off. |

The pictures are drawn by the app's own code; the apps and the weather in them are examples.

## Install

You need an Android TV or Google TV with Android 8 or later. Samsung and LG TVs don't run Android, and some brands (TCL,
Xiaomi, Hisense, Philips, Toshiba) sell TVs with other systems too: [how to check yours](https://sakinahtv.gharzsys.com/en/#tvs).

### From your phone (the easiest)

An Android phone on the same Wi-Fi does everything: it finds the TV, installs Sakinah TV, makes it the home screen,
turns on the adhan, and lets you pick your city and favourite apps.

1. On the phone, open [the phone app's download](https://github.com/sakinah-tv/Sakinah-TV/releases/latest/download/sakinah-tv-phone.apk)
   and install it. Android asks whether to allow installs from your browser: allow it.
2. Follow its four steps on the TV with the remote (they turn on debugging), then pick your TV.
3. At the end, turn debugging off again. The app offers to do it for you, or shows you where it is on the TV.

If the phone still refuses the app, use another phone, or [a computer](#from-a-computer). During 2027 Android starts checking
that apps from outside its stores are registered with Google too
([what changes](https://developer.android.com/developer-verification/guides)).

### On the TV itself

1. Install **Downloader** (by AFTVnews) from the TV's app store, and type the code **1952786** in it. It leads to
   `github.com/sakinah-tv/Sakinah-TV/releases/latest/download/sakinah-tv.apk`, which you can type instead.
   Or copy the APK to a USB drive and open it with the TV's file manager.
2. Choose **Install**. If Android asks, allow that app to install others. You can turn this off again afterwards.
3. Open **Sakinah TV**. It offers three things, and you can skip any of them:
   - **Prayer city.** Until you choose one, the times are those of the city that fits the TV's time zone, and nothing sounds.
   - **Home button.** Choose Sakinah TV in Android's prompt. Some TVs, Google TV among them, keep their own home screen;
     the phone app and `tools/install.sh` can change that.
     Where a TV provider's home screen opens first (Orange Spain's box), the reminders service below answers the Home button and opens Sakinah TV.
   - **Adhan and reminders.** Without this the adhan is heard only while Sakinah TV is open. After an install from the phone or a computer, one press on **Turn on** does it. Otherwise it shows the way in pictures and opens Accessibility (the TV warns that the service can collect what you type, as Android does for every such service; Sakinah TV does not read it): switch on **Sakinah TV reminders and remote buttons** if you
     agree, or let the phone app do it: the page with the steps has its code. Then you see what will be heard next, and can hear the adhan at once.

Come back to these through **Settings → Help & updates → Is everything ready?**, which shows what works and what is left. While something is left, Settings also says so under its menu. If Android greys out the service, see
[its guidance on restricted settings](https://support.google.com/android/answer/12623953).

### If Afnon is already on the TV

Sakinah TV installs beside it, under its own name. Keep only one of them on: with both, each adhan is called twice and
both write the same remote buttons. The phone app offers to turn Afnon off.

### From a computer

With **adb**, **JDK 17** and the Android SDK (platform 34), and **Developer options → USB / Network debugging** on the TV:

```bash
git clone https://github.com/sakinah-tv/Sakinah-TV.git
cd Sakinah-TV
export TV=192.168.1.50:5555          # your TV's address
adb connect $TV                      # accept the prompt on the TV
bash tools/install.sh                # fetches the adhans, builds, installs, sets it as home
```

The first time, `install.sh` downloads the 16 adhan recordings (`tools/fetch-adhans.sh`) and makes the 12 spoken lines
(`tools/fetch-announce.sh`, needs `pip install edge-tts`). Neither is in this repo, because the recordings carry no
licence; release APKs include them. Without the spoken lines, those two reminders are silent and the rest works.

**Turn network debugging off when you're done.** Port 5555 is plain text, and on some firmware any device on your network
can get a shell through it.

## What it does

- **Prayer times, fully offline.** Calculated on the TV with
  [adhan-java](https://github.com/batoulapps/adhan-java). It ships with 1185 cities in 51 countries across
  the Arab world, Asia, Europe, the Americas, Africa and Oceania, picked by region, then country, then city. Each
  city starts on the method and Asr school its mosques use; you can still choose the calculation method (Egyptian,
  Umm al-Qura, MWL, Karachi, Oman's Ministry of Awqaf, Morocco's Ministry of Habous, Turkey's Diyanet and more), the Asr school
  (Shafi'i or Hanafi) and a Hijri date offset. Oman's cities start on the Ministry of Awqaf's method, fitted to its
  [published timetable](https://www.mara.gov.om/arabic/calendar_page1.asp) so every prayer is within a minute or two
  of it (see `Method.OMAN_AWQAF`). Morocco's start on the Ministry of Habous's rules, recovered from its
  [timetables](https://habous.gov.ma) (see `Habous`); Morocco has kept GMT all year since 20 September 2026, so a TV
  with older time-zone data needs a GMT+0 zone until its firmware updates. Turkey's thirty cities start on
  [Diyanet's](https://namazvakitleri.diyanet.gov.tr) times, within two minutes of its 2026 tables. Algeria, Tunisia, Libya, Portugal and Sweden
  each start on their own authority's or main mosque's times, fitted to what it publishes.
  For Sudan no official table was found: it starts on the Egyptian method. The Hijri date and Ramadan mode always
  use the Umm al-Qura calendar, so where local moon sighting differs (the United States, for one) set the offset.
- **The adhan.** 16 voices, and one of its own for Fajr. Each prayer can have the full adhan, only a spoken
  «حان الآن موعد صلاة …», or silence. A muted TV stays quiet unless you choose how loud the adhan may be. One switch
  silences everything.
- **Reminders.** 5 to 30 minutes before a prayer: a card on Home, or a pill at the top of the screen over another app; spoken, with a soft chime, or silent. In Ramadan the additional Suhoor reminder defaults to 45 minutes before Fajr and follows your reminder sound settings.
- **Screen breaks.** With the reminders service enabled, a silent reminder after each hour of watching and, on supported TVs with Android 9 or later, an offer to turn off after two hours. Ignoring the offer keeps the TV on unless you explicitly enable automatic shutdown. Quran, radio and the screensaver don't count.
- **Bedtime.** If you choose one, by the clock or up to two hours after Isha: the TV asks whether to turn off, and does after five minutes without an answer. Any
  button keeps it on for the night. It waits for the Quran, the radio and a prayer that is near. A TV that is off does not call the adhan. Needs Android 9.
- **TV time today.** With the reminders service enabled, Home shows viewing time by default. Watching and listening are counted separately for seven days on this TV, independently of the break timers. Turn off **TV time on Home** to stop counting and erase the totals.
- **Night mode.** After choosing a city, the display dims from Isha to Fajr. Use **Home & language** to choose Auto, On or Off. The Home shortcut sets a manual choice.
- **Qibla.** A picture of your room, with a prayer rug lying the way to lay yours: *"Qibla is behind you"*. Point the phone at the TV once, and it knows which way it faces. The phone app also has a Qibla of its own that turns as you turn.
- **Morning and evening adhkar.** From Hisn al-Muslim, each with its source. Home offers them from Fajr to Dhuhr and from
  Asr to Isha, and they continue where you stopped. They can be read aloud: when the TV is turned on at their time, Home asks once. The short version draws from
  al-Bukhari and Muslim and takes about 6 minutes in the morning and 2 in the evening. Choose Full for all 100 repetitions of سبحان الله وبحمده.
- **Quran by surah.** Any surah by thirteen reciters, going on to the next or repeating the same one, and back to where you stopped. Or a reciter's
  channel around the clock.
- **Radio.** إذاعة القرآن الكريم from Cairo first, and Quran stations from Qatar, Oman, Jordan and Saudi Arabia.
  Both stop for the adhan and go on after it, play with the screen off, and stop when another app opens.
  Either can start by itself when the TV turns on, and a sleep timer stops it after 30 minutes to 3 hours, or at the end of the surah.
- **Weather.** Your city now, what is coming, and the weather at each of the next five prayers and on the next three days.
- **Friday, Ramadan and the occasions.** Al-Kahf on Friday; iftar and suhoor; the last ten nights, the two Eids, the Hijri
  new year and the Mawlid in their own colours. Arafah and Ashura bring one line about the fast. Settings turns off all of
  them, or only the Mawlid. They follow your Hijri adjustment.
- **Suggestions when they help.** Settings few people look for are offered on Home when their moment comes: suhoor's reminder as Ramadan nears, the celebrations before
  Ramadan and the Eids if they were turned off, whether the month began the same day where you live, a bedtime after several late nights, a soft adhan if the TV
  is often muted at prayer time. One at a time, days apart, without a sound; a no is kept, and one switch stops them all.
- **A country a day.** Fourteen landmarks, from Marrakesh to Aceh, in the window and the screensaver. Or keep one.
- **Apps by use.** The ones you open most come first. The count stays on the TV and fades by half every two weeks. Hold OK on one to pin it to Home or hide it.
- **The remote.** App buttons, Settings and Input work with Sakinah TV. One that does nothing, or opens the wrong thing, is set in Settings → **This TV** → **Remote buttons**: press it and choose.
- **Light.** Plain Java and Android Views. No blur, video or shadows; smooth on a TV with 1.8 GB of memory.

### Where to change things

| I want to… | Do this |
|---|---|
| Change the city or the method; the Asr school or the Hijri date | Settings → **Prayer times**; the last two under **More** there |
| Move a time by a few minutes | Settings → Prayer times → **Adjust the times** |
| Silence everything, or change the voice | Settings → **Adhan & reminders** |
| Change what one prayer does | Today's prayers → OK on it |
| Hear a surah, or change the station | Hold **OK** on **Quran** or **Radio** |
| Start the radio or the Quran when the TV turns on | Settings → **Quran & adhkar** → **When the TV turns on** |
| Change the language or follow the TV’s language | Settings → **Home & language** → **Language** |
| Have the TV turn off at night | Settings → **This TV** → **Bedtime** |
| Show or hide today's TV time | Settings → **This TV** → **Screen breaks** → **TV time on Home** |
| Turn off the weather or the occasions, keep one country | Settings → **Home & language**; the occasions under **More** there |
| Get no more suggestions on Home | Settings → **Home & language** → **More** → **Suggestions on Home** |
| Pin an app to Home, or hide it | All apps → hold **OK** on it. Hidden ones come back from **Hidden** there, or Settings → **Home & language** → **More** → **Hidden apps** |
| Uninstall an app | All apps → hold **OK** on it (only apps you installed) |
| Install an update | Open the update notice on Home or go to Settings → **Help & updates** → **Updates and what’s new**. Choose **Install the update**. If the TV asks for confirmation, use the remote to approve the Sakinah TV update. |
| Turn off the weekly update check | Settings → **Help & updates** → **Updates and what’s new** |
| Go back to the old home screen | In the phone app's clean-up step, **Turn the old home screen back on**; or `bash tools/restore.sh` from a computer, which also uninstalls Sakinah TV once the old home screen is up, then restart the TV |

## Privacy

The app has no accounts, no analytics and no ads. (The [install page](https://sakinahtv.gharzsys.com/) counts visits and clicks on its
buttons with [GoatCounter](https://www.goatcounter.com), without cookies.) The app goes online for these things only:

| What | Where | When |
|---|---|---|
| Radio | The chosen station's own stream: `stream.radiojar.com` (Cairo), `live.kwikmotion.com`, `jrtv-live.ercdn.net`, `partwota.cdn.mgmlcdn.com` | While you play it, or as the TV turns on if you chose that |
| Quran | `backup.qurango.net` (around the clock) and `cdn.mp3quran.net` (by surah) | The same |
| Weather | `api.open-meteo.com`, with the chosen city's coordinates rounded to two decimals and nothing about you or the TV; it answers with now, the next 36 hours and five days | At most once an hour, only with Home on screen and only once you have chosen a city. Off in Settings → Home & language |
| Updates | `github.com`: the latest release's number, and its APK if you choose to install it | Once a week, or when you ask. Off in Settings → Help & updates. The phone app looks once each time you open it |
| Help | WhatsApp, on your phone: the TV shows a code to scan, and the phone app opens the chat with the message written | Only when you ask. You read the message and send it yourself; it names the TV, the phone, the step and the error, not your network's addresses |

Like any website, each of these sees the internet address the request comes from. Everything is HTTPS except the Cairo
stream ([network security config](app/src/main/res/xml/network_security.xml)). Your settings, the adhkar you read, how
often you open each app and the TV time of the last seven days stay on the TV. So do the few dates the suggestions on Home go by (late nights, a prayer that began while the TV was muted, the Quran or radio started by hand): two weeks of them, and none while the suggestions are off.

The reason for the app's last crash stays on the TV too. Settings → Help & updates → Problem report shows it beside what the TV is, for you to photograph; it names no city or network, and nothing sends it.

| Permission | Why |
|---|---|
| `INTERNET`, `WAKE_LOCK` | Radio, Quran, weather and updates, as above; sound goes on with the screen off |
| Accessibility service | Optional. Without it the adhan and reminders come only while Sakinah TV is open. The adhan and reminders over other apps, the remote's buttons, and noticing which app opens (to sort them and to stop the radio). Local TV time and break reminders are on by default and can be disabled separately. For the suggestions on Home, noting late nights for two weeks. If you choose it, turning the TV off after long watching or at bedtime |
| `RECORD_AUDIO` | Optional. The level bars read Sakinah TV's own sound through Android's Visualizer. It never records the room |
| `ACCESS_FINE_LOCATION`, `ACCESS_COARSE_LOCATION`, `ACCESS_WIFI_STATE` | Optional. Android asks for location before it tells an app the Wi-Fi name. Prayer times use the city you choose |
| `WRITE_SECURE_SETTINGS` | Only granted by the phone app or `install.sh`. Holds off the sleep timer while sound plays, turns its own service back on after a force-stop, and on TCL sets the remote's buttons |
| `REQUEST_INSTALL_PACKAGES`, `UPDATE_PACKAGES_WITHOUT_USER_ACTION` | Installs an update you chose. TV only: the phone app's own update comes through the browser |
| `REQUEST_DELETE_PACKAGES` | Opens Android's own uninstall question from All apps |

## Trying things without waiting for a prayer

```bash
adb shell am start -n tv.sakinah.home/tv.afnon.home.MainActivity --es test friday    # or ramadan, now (back to today)
adb shell am start -n tv.sakinah.home/tv.afnon.home.MainActivity --es test fitr      # or lastten, adha, newyear, mawlid, arafah, ashura
adb shell am start -n tv.sakinah.home/tv.afnon.home.MainActivity --es test greeting  # the greeting, for Ramadan or an Eid
adb shell am start -n tv.sakinah.home/tv.afnon.home.MainActivity --es test reminder  # Home's reminder card, spoken
adb shell am start -n tv.sakinah.home/tv.afnon.home.MainActivity --es test call      # the call screen, 8 s later
adb shell am start -n tv.sakinah.home/tv.afnon.home.MainActivity --es test banner    # the banner and its voice, 8 s later (open another app)
adb shell am start -n tv.sakinah.home/tv.afnon.home.MainActivity --es test announce  # «حان الآن موعد صلاة …», 8 s later
adb shell am start -n tv.sakinah.home/tv.afnon.home.MainActivity --es test break     # the break reminder's picture, 8 s later
adb shell am start -n tv.sakinah.home/tv.afnon.home.MainActivity --es test offer     # the offer to turn the TV off, 8 s later (the moon really does)
adb shell am start -n tv.sakinah.home/tv.afnon.home.MainActivity --es test ask-breaks  # Home's question about screen breaks
adb shell am start -n tv.sakinah.home/tv.afnon.home.MainActivity --es test radio     # radio on / off
adb shell am start -n tv.sakinah.home/tv.afnon.home.MainActivity --es station qatar  # pick a station (ids in Radio.STATIONS)
bash tools/shot.sh home                                               # screenshot to state/shots/
```

## TCL notes

Some of this is TCL-specific. Each piece fails quietly on other brands:

- **Audio Only** (screen off while listening) asks TCL Settings to show its own countdown dialog
  (`com.tcl.settings.SHOW_WINDOW`, `Type=AudioOnly`). Elsewhere Sakinah TV falls back to a black,
  dimmed screen.
- TCL remotes send Settings as `KEYCODE_NOTIFICATION` or code `4077`, and the browser key as code `4159`.
- The remote buttons go through TCL's own button remapping (`TclKeys.java`), so the accessibility
  service doesn't filter keys and holding Volume keeps changing it. Elsewhere the service filters keys itself.
- `install.sh` grants TCL's `APP_AUTO_START` so the remote buttons service survives a reboot.
- Android's `screen_brightness` setting does nothing on this TV, because TCL drives the backlight
  itself.

## Other brands (CVTE)

Tested on one Super General TV (CVTE board, Android 9). CVTE makes the boards in many budget TVs; Sakinah TV
detects them by their hotkey service and each piece is skipped elsewhere:

- The firmware answers the remote's buttons itself (from `/vendor/menu_config_xml/hotkey.xml`), so the remote
  buttons service doesn't filter keys there (`FirmwareKeys.java`) and holding Volume keeps changing it.
- The firmware leaves Source to the app in front, so Home opens CVTE's source menu
  (`com.cvte.tv.globalui`) itself.
- Buttons wired to an app that can't be replaced (ESHARE opens EShare) can be pointed at another app with
  the `redirects` preference, e.g. `com.ecloud.eshare.server=com.droidlogic.miracast`. Empty by default.
- If Sakinah TV guesses wrong about key filtering on some TV, the `key_filter` preference (`on`/`off`) forces it.
- `install.sh` grants location, which Android 9+ needs before Home can show the Wi-Fi name.

## Other brands (Xiaomi)

Tested on one Xiaomi Mi TV (MiTV-MOOQ0, Android TV 10, 1.8 GB RAM, MediaTek), after a debloat with
[cleanyourtv](https://github.com/Gathin23/cleanyourtv)'s list for that model. Home, the app list,
the screensaver and the remote buttons service run (its buttons are not checked with the remote yet), and `install.sh` makes Sakinah TV Home there (it turns the stock
launcher off behind its safety switch). Notes:

- Xiaomi's TV Manager force-stops apps, and Android then switches the remote buttons service off. Home turns
  it back on.
- The firmware gives a few built-in apps a phone-style entry only (Clock, MediaTek's Netflix watcher, a
  disclaimer screen). Sakinah TV leaves those out of its app list.
- The remote's Input button sends Source (`KEYCODE_TV_INPUT`, 178) and opens Sakinah TV's Inputs panel, which
  starts with the TV channels.
- Holding Volume and the Audio Only screen-off have not been checked there yet.
- Free memory matters on this 1.8 GB set: a screen-mirroring app stuck at full CPU (AirScreen) had filled
  RAM and swap and froze other apps before the app was installed.

## Project layout

```
app/src/main/java/tv/afnon/home/   the TV app (the package name stays Afnon's, so its fixes merge)
  Brand               Its name, repo and links, in one place
  MainActivity        Home: the grid of cards, its panels, the reminder card, the focus map
  PrayerDayActivity   Today's prayers, the Qibla (Room draws it, for the phone app too), the direction of the room
  AdhkarActivity      Morning and evening adhkar (assets/adhkar.txt), read aloud by AdhkarVoice
  AdhkarAsk           When Home asks whether to play them (AdhkarPill)
  AllAppsActivity, SettingsActivity, SetupActivity
  NowActivity         The call to prayer
  AfnonDream          The screensaver
  Backdrop, Dome, Sky, Glass          The page, its lattice, the colours of the hour, the panes
  WindowView, Views, Scenes, Occasion The window, the countries (assets/views.txt), the occasions
  Radio, Surahs, RadioBars            Stations, reciters and surahs
  RemoteKeys, PrayerWatch             The accessibility service: buttons, reminders and the call
  PrayerDay, Prefs, Reminders, Adhans, AdhanVolume, Announce, Weather, Usage, Updates, Text, Tokens …
views/                the source of assets/views.txt (node views/build.mjs)
installer/            the phone app
site/                 the page to share; also turns the design tokens into code
afnon-mihrab/         design tokens and the design spec (HANDOFF.md)
tools/                install, restore, turn apps off and on, recordings, screenshots
tools/setup-steps.txt what the app needs after installing: one list for install.sh and the phone app
```

---

<a id="quick-start-ar"></a>

<div dir="rtl">

## بالعربية

**سكينة تي في** شاشة رئيسية مجانية لتلفاز أندرويد، يدور يومها حول الصلاة. الصلاة القادمة وعدّها التنازلي في نافذة على
السماء تتبع ألوانها ساعات اليوم، وخلفها كل يوم بلد مسلم. وحولها الساعة والطقس والقرآن والإذاعة ومواقيت اليوم الستة وأكثر
تطبيقاتك استخدامًا. ويأتي الأذان إلى التلفاز وحده في وقته. بلا إعلانات ولا حساب.

اختر العربية أو الإنجليزية أو الإسبانية أو الفرنسية أو الإندونيسية أو التركية من الإعدادات ← الشكل واللغة ← اللغة، أو اتّبع لغة التلفاز.
عند تحديث سكينة تي في، إذا ظهرت نافذة تأكيد على التلفاز، وافق على التحديث بجهاز التحكّم ليكتمل التثبيت.

### التثبيت من الهاتف (الأسهل)

تحتاج هاتف أندرويد على شبكة الواي فاي نفسها، وتلفاز أندرويد أو Google TV بإصدار أندرويد 8 أو أحدث. لا يعمل على تلفزيونات سامسونج ولا LG، وبعض الشركات (TCL وXiaomi وHisense وPhilips وToshiba) تبيع أيضًا تلفزيونات بأنظمة أخرى: [تحقّق من تلفازك](https://sakinahtv.gharzsys.com/#tvs).

1. نزّل [تطبيق الهاتف](https://github.com/sakinah-tv/Sakinah-TV/releases/latest/download/sakinah-tv-phone.apk)
   وثبّته. سيسألك أندرويد عن السماح بالتثبيت من المتصفح، فاسمح به.
2. اتبع خطواته الأربع على التلفاز بجهاز التحكم، ثم اختر تلفازك. يثبّت التطبيق سكينة تي في ويجعله الشاشة الرئيسية ويشغّل
   الأذان، ثم تختار مدينتك وتطبيقاتك.
3. في النهاية أوقف التصحيح: يعرض التطبيق إيقافه بدلًا عنك، أو يدلّك على مكانه في التلفاز.

### التثبيت من التلفاز نفسه

1. ثبّت **Downloader** من متجر التلفاز واكتب فيه الرمز **1952786**، أو انقل الملف على ذاكرة USB وافتحه بمدير
   الملفات، ثم اختر «تثبيت».
2. افتح سكينة تي في واختر مدينتك. وإلى أن تختارها تظهر مواقيت المدينة الموافقة لمنطقة التلفاز الزمنية، ولا يصدر أي صوت.
3. اختره للشاشة الرئيسية، ثم فعّل «تنبيهات سكينة تي في وأزرار التحكّم» من تسهيل الاستخدام ليأتيك الأذان والتنبيهات فوق كل التطبيقات. وبدونها يُسمع الأذان وسكينة تي في مفتوحة فقط.

يمكنك تخطّي أي خطوة والعودة إليها من الإعدادات ← هذا التلفاز ← «هل كل شيء جاهز؟». وإن كان تطبيق أفنون على التلفاز فأبقِ
أحدهما فقط مفعّلًا، وإلا سمعت الأذان مرتين.

### ما فيه

- **مواقيت بلا إنترنت** لـ١١٨٥ مدينة في ٥١ دولة، كل مدينة على طريقة مساجدها، مع اختيار طريقة الحساب ومذهب العصر وتعديل
  الدقائق والتاريخ الهجري. التاريخ ووضع رمضان على تقويم أم القرى، فإن اختلفت الرؤية في بلدك فاضبط التعديل.
- **الأذان** بـ١٦ صوتًا، وصوت خاص للفجر. لكل صلاة ما تختاره: الأذان كاملًا، أو «حان الآن موعد صلاة …» فقط، أو الصمت. وإن
  كان التلفاز صامتًا بقي صامتًا إلا إن اخترت غير ذلك.
- **الوضع الليلي** تلقائيًا من العشاء إلى الفجر، وفي رمضان تذكير بالسحور قبل الفجر بـ٤٥ دقيقة.
- **مع خدمة التنبيهات** تذكير صامت بعد ساعة من المشاهدة وعرض للإطفاء بعد ساعتين على الأجهزة المدعومة. يبقى وقت المشاهدة والاستماع على التلفاز لأسبوع. لإيقاف الحساب ومحو الأوقات، افتح «هذا التلفاز» ثم «استراحة من الشاشة».
- **القبلة** من مدينتك، ومن مكان جلوسك بعد أن تحدد اتجاه التلفاز مرة واحدة.
- **أذكار الصباح والمساء** من حصن المسلم، كل ذكر بمصدره وعدده. تستغرق النسخة المختصرة نحو ٦ دقائق صباحًا ودقيقتين مساءً، وتشمل النسخة الكاملة تكرار «سبحان الله وبحمده» مئة مرة.
- **القرآن سورة سورة** بأصوات اثني عشر قارئًا، وتلاوة على مدار الساعة، **وإذاعات القرآن** من القاهرة وغيرها، ولو كانت الشاشة
  مطفأة. تتوقف للأذان ثم تُستأنف.
- **الجمعة ورمضان والعيدان** ومناسبات أخرى، ويمكن إيقافها كلها أو المولد وحده.
- **خصوصيتك**: التطبيق بلا حسابات ولا إحصاءات (صفحة التثبيت وحدها تعدّ الزيارات والضغطات، بلا cookies). يتصل بالإنترنت للإذاعة والقرآن حين تشغّلهما، وللطقس بإحداثيات المدينة المختارة فقط،
  وللبحث عن تحديث مرة في الأسبوع، ويمكن إيقاف الأخيرين.

</div>

---

## Credits

- [Afnon · أفنون](https://github.com/egyjs/afnon-android-tv-launcher), the app this one is built on, by egyjs and its
  contributors (MIT). It grew from [cleanyourtv](https://github.com/Gathin23/cleanyourtv).
- Prayer times: [adhan-java](https://github.com/batoulapps/adhan-java) (MIT) by Batoul Apps.
- Adhan recordings: [abodehq/Athan-MP3](https://github.com/abodehq/Athan-MP3) and
  [meypod/audio_files](https://github.com/meypod/audio_files). If you hold the rights to one and want it removed, open an issue.
- Quran recitations: [mp3quran.net](https://mp3quran.net) and its reciters. Radio: each station's own public stream.
- Adhkar: Hisn al-Muslim by Sa'id ibn Ali ibn Wahf al-Qahtani; hadith numbers checked against
  [fawazahmed0/hadith-api](https://github.com/fawazahmed0/hadith-api).
- Weather: [Open-Meteo.com](https://open-meteo.com), [CC BY 4.0](https://creativecommons.org/licenses/by/4.0/), shown rounded.
- Fonts: Amiri, Alexandria and Marcellus (SIL Open Font Licence).

Sakinah TV is not affiliated with any of them. Details in [THIRD_PARTY.md](THIRD_PARTY.md). Built with
[Claude Code](https://claude.com/claude-code).

Contributions are welcome; see [CONTRIBUTING.md](CONTRIBUTING.md). Released under the [MIT licence](LICENSE).
