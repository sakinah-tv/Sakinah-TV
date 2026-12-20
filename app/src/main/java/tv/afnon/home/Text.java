package tv.afnon.home;

import com.batoulapps.adhan.CalculationMethod;
import com.batoulapps.adhan.CalculationParameters;
import com.batoulapps.adhan.Madhab;

/** Interface strings for both locales, taken from the `t` tables in design/Home.dc.html. */
final class Text {
    final boolean ar;
    /** Eastern Arabic digits (٠١٢٣). Its own setting; defaults to on in Arabic. */
    final boolean eastern;

    Text(boolean ar, boolean eastern) {
        this.ar = ar;
        this.eastern = eastern;
    }

    String d(String s) {
        if (!eastern) return s;
        // "·" beside Eastern digits reads as a zero (٠); Arabic punctuation takes its own comma instead.
        s = s.replace(" · ", "، ");
        StringBuilder b = new StringBuilder(s.length());
        for (int i = 0; i < s.length(); i++) {
            char c = s.charAt(i);
            b.append(c >= '0' && c <= '9' ? (char) ('٠' + (c - '0')) : c);
        }
        return b.toString();
    }

    /** The " · " between parts of a line; a comma where "·" would sit beside Eastern digits. */
    String sep() { return d(" · "); }

    /** The arch verse's reference (An-Nisa 4:103), in the screen's digits like every other number. */
    String ref() { return ar ? d("النساء 103") : d("An-Nisa 4:103"); }
    String nextPrayer() { return ar ? "الصلاة القادمة" : "NEXT PRAYER"; }
    String today() { return ar ? "مواقيت اليوم والقبلة" : "Today & Qibla"; }
    String settings() { return ar ? "إعدادات سكينة" : "Sakinah settings"; }
    String settingsTitle() { return ar ? "الإعدادات" : "Settings"; }
    String welcome() { return ar ? "مرحبًا بك في سكينة تي في" : "Welcome to Sakinah TV"; }
    String setupIntro() { return ar ? "ثلاث خطوات قصيرة. تنقّل بالأسهم واختر بزر OK." : "Three short steps. Move with the arrows, choose with OK."; }
    String setupCity() { return ar ? "مدينة مواقيت الصلاة" : "Prayer city"; }
    String cityReason() { return ar ? "اختر أقرب مدينة لمواقيت الصلاة والقبلة والطقس." : "Choose the nearest city for prayer times, Qibla and weather."; }
    String setupHome() { return ar ? "الشاشة الرئيسية" : "Home button"; }
    String homeReason() { return ar ? "اختر سكينة تي في ليفتح عند ضغط زر الرئيسية." : "Choose Sakinah TV to open when you press Home."; }
    String setupAlerts() { return ar ? "التنبيهات وأزرار التحكّم" : "Reminders & remote buttons"; }
    String alertReason() { return ar ? "للتنبيهات والأذان أثناء مشاهدة التطبيقات الأخرى." : "Get prayer alerts and the adhan while watching other apps."; }
    /** What the service does, then the steps; the service's name is the exact label in the TV's list. */
    String alertConsent(String service) {
        return ar ? "خدمة تسهيل الاستخدام هذه تعرض التنبيهات وشاشة الأذان فوق التطبيقات الأخرى، وتشغّل اختصارات جهاز التحكّم. وتلاحظ أي تطبيق يُفتح لتوقف الصوت وترتّب تطبيقاتك. لا يغادر شيء هذا التلفاز.\n\n"
                + d("1") + ".  افتح تسهيل الاستخدام\n" + d("2") + ".  اختر «" + service + "»\n" + d("3") + ".  فعّلها، ثم اضغط رجوع حتى تعود إلى هنا"
            : "This accessibility service shows prayer alerts and the adhan over other apps, and runs your remote shortcuts. It notices which app opens, to stop playback and sort your apps. Nothing leaves this TV.\n\n"
                + "1.  Open Accessibility\n2.  Choose “" + service + "”\n3.  Switch it on, then press Back until you are here again";
    }
    String reconnect(String service) {
        return ar ? "الخدمة مفعّلة في إعدادات التلفاز، لكنها لا تعمل الآن.\n\n"
                + d("1") + ".  افتح تسهيل الاستخدام\n" + d("2") + ".  اختر «" + service + "»\n" + d("3") + ".  أوقفها ثم فعّلها مجددًا، واضغط رجوع"
            : "The service is on in the TV’s settings, but it is not running.\n\n"
                + "1.  Open Accessibility\n2.  Choose “" + service + "”\n3.  Switch it off and on again, then press Back";
    }
    String alertsStopped() { return ar ? "توقّفت التنبيهات" : "Reminders have stopped"; }
    String alertsOn() { return ar ? "✓ متصلة" : "✓ Connected"; }
    String alertsBroken() { return ar ? "تحتاج إلى انتباه" : "Needs attention"; }
    String alertsSkipped() { return ar ? "تم تخطّيها" : "Skipped"; }
    String alertsRow() { return ar ? "فوق التطبيقات الأخرى" : "Over other apps"; }
    String alertsHelp() { return ar ? "خدمة التنبيهات والأذان واختصارات جهاز التحكّم" : "The service behind alerts, the adhan and remote shortcuts"; }
    String openAccess() { return ar ? "فتح تسهيل الاستخدام" : "Open Accessibility"; }
    String accessHelp() { return ar ? "الخدمة متوقفة. إن كانت مقيّدة، راجع معلومات التطبيق في إعدادات التلفاز." : "Service off. If the TV restricts access, check Sakinah TV’s App info in TV settings."; }
    String homeSkipped() { return ar ? "لم تتغيّر الرئيسية. يمكنك فتح سكينة تي في من التطبيقات." : "Home is unchanged. You can still open Sakinah TV from Apps."; }
    String setupDone() { return ar ? "تم" : "Done"; }
    String setupLater() { return ar ? "للعودة لاحقًا، افتح الإعدادات ثم هذا التلفاز ثم الإعداد السريع." : "Come back anytime from Settings → This TV → Quick setup."; }
    String twice() { return ar ? "خدمة أفنون مفعّلة أيضًا، فستسمع كل أذان مرتين. أوقفها من إعدادات تسهيل الاستخدام في التلفاز." : "Afnon’s service is on too, so each prayer would be called twice. Turn it off in the TV’s Accessibility settings."; }
    String setupEnable() { return ar ? "تفعيل" : "Set up"; }
    String homeCurrent() { return ar ? "✓ الحالية · إدارة" : "✓ Current · Manage"; }
    // Which city's times: asked before setup ends, and shown until it is answered.
    String cityAsk() { return ar ? "لأي مدينة هذه المواقيت؟" : "Which city are these times for?"; }
    String cityAskWhy(String city) {
        return ar ? "إلى أن تختار، تُعرض مواقيت " + city + " ولا يعمل الأذان ولا التنبيهات، حتى لا تُنبَّه في غير وقتك."
            : "Until you choose, " + city + "’s times are shown and the adhan and reminders wait, so nothing calls at the wrong time for you.";
    }
    String cityUse(String city) { return ar ? "اعتماد " + city : "Use " + city; }
    String cityKeep(String city) { return ar ? "إبقاء " + city : "Keep " + city; }
    String cityUseMine(String city) { return ar ? "اعتماد " + city + " مع طريقتي الحالية" : "Use " + city + ", keep my method"; }
    String cityChoose() { return ar ? "اختيار مدينة" : "Choose a city"; }
    String cityOther() { return ar ? "مدينة أخرى" : "Choose another city"; }
    String cityLater() { return ar ? "لاحقًا" : "Decide later"; }
    String cityCheck() { return ar ? "مواقيت اليوم هناك بساعة هذا التلفاز. قارنها بمواقيت مسجدك." : "Today’s times there, by this TV’s clock. Compare them with your mosque’s."; }
    String cityCheckShifted() {
        return ar ? "مواقيت اليوم هناك بساعة هذا التلفاز، ومعها الدقائق التي أضفتها في «تعديل المواقيت». قارنها بمواقيت مسجدك."
            : "Today’s times there, by this TV’s clock, with the minutes you added in Adjust the times. Compare them with your mosque’s.";
    }
    String cityUnsure() { return ar ? "لم تُختر بعد · الأذان والتنبيهات متوقفة" : d("Not chosen yet · the adhan and reminders wait"); }
    String unconfirmed(String city) { return city + (ar ? "، غير مؤكدة" : ", not confirmed"); }
    String finishSetup() { return ar ? "أكمل الإعداد: اختر مدينتك" : "Finish setup: choose your city"; }
    String chosen() { return ar ? "المختار" : "chosen"; }
    /** "3 of 14". */
    String position(int at, int of) { return d(at + (ar ? " من " : " of ") + of); }
    String range(int from, int to, int of) { return d(ar ? from + "–" + to + " من " + of : from + "–" + to + " of " + of); }
    String hintBackStep() { return ar ? "رجوع  السابق" : "Back  Previous"; }
    String hintListen() { return ar ? "◀  استماع" : "▶  Listen"; }
    String listenPlay() { return ar ? "استماع ◀" : "Listen ▶"; }
    String listenStop() { return ar ? "إيقاف ■" : "Stop ■"; }
    String holdOptions() { return ar ? "اضغط مطولًا للخيارات" : "Hold OK: options"; }
    String quickSetup() { return ar ? "الإعداد السريع" : "Quick setup"; }
    String setupHelp() { return ar ? "المدينة والشاشة الرئيسية والتنبيهات وأزرار التحكّم" : "Prayer city, Home button, reminders and remote shortcuts"; }
    String accessOff() { return ar ? "متوقف · اختياري" : "Off · optional"; }
    String accessOn() { return ar ? "مسموح · إدارة" : "Allowed · manage"; }
    String accessBlocked() { return ar ? "من إعدادات التطبيق" : "Open app settings"; }
    String askAndroid() { return ar ? "متابعة" : "Continue"; }
    String appInfo() { return ar ? "معلومات التطبيق" : "App info"; }
    String permissionHelp() { return ar ? "يمكنك تغيير الأذونات من معلومات التطبيق على التلفاز." : "You can change permissions in Sakinah TV’s App info on this TV."; }
    String barsTitle() { return ar ? "مؤشّر الصوت المباشر" : "Live audio bars"; }
    String barsHelp() { return ar ? "حركة مع الصوت في القرآن والإذاعة، ويعملان بدونها" : "Moves with the sound; Radio and Quran work without it"; }
    String barsReason() { return ar ? "يطلب أندرويد إذن الميكروفون لتحريك المؤشّر مع الصوت. يحلّل التطبيق صوت المشغّل فقط ولا يسجّل صوت الغرفة أو يحفظه." : "Android asks for microphone access to animate the bars in time with playback. Sakinah TV analyzes only its own player audio. It does not record room sounds or save audio."; }
    String wifiTitle() { return ar ? "اسم شبكة الواي فاي" : "Wi-Fi name"; }
    String wifiHelp() { return ar ? "يعرض اسم الشبكة هنا وفي الرئيسية" : "Shows the network’s name here and on Home"; }
    String wifiReason() { return ar ? "يتطلّب عرض اسم الشبكة إذن الموقع الدقيق. اختر المدينة يدويًا لمواقيت الصلاة والطقس، فلا حاجة للإذن لذلك." : "Android requires precise location to show the Wi-Fi name. Your prayer times and weather use the city you choose and work without this permission."; }
    String saverTitle() { return ar ? "شاشة التوقّف" : "Screensaver"; }
    String saverHelp() { return ar ? "معالم العالم الإسلامي مع الساعة والصلاة القادمة" : "Landmarks, with the clock and the next prayer"; }
    /** Which screensaver the TV uses: 1 this one, 0 another, -1 it won't say. */
    String saverChosen(int which) { return which == 1 ? (ar ? "✓ سكينة تي في" : "✓ Sakinah TV") : which == 0 ? (ar ? "غيرها مختارة" : "Another is chosen") : ""; }
    String saverChoose() { return ar ? "اختيارها من إعدادات التلفاز" : "Choose it in the TV’s settings"; }
    String saverTry() { return ar ? "تشغيلها الآن" : "Start it now"; }
    String installReason() { return ar ? "للتحديث من داخل التطبيق، اسمح لسكينة تي في بتثبيت التطبيقات ثم اضغط رجوع. يمكنك أيضًا تثبيت التحديث يدويًا." : "To install this update, allow Sakinah TV to install apps, then press Back. You can also install an update manually."; }
    String openSettings() { return ar ? "فتح الإعدادات" : "Open settings"; }
    String settingMissing() { return ar ? "هذا الخيار غير متاح على هذا التلفاز." : "This setting is unavailable on this TV."; }
    String setDefault() { return ar ? "تعيين كتطبيق افتراضي" : "Set as default"; }
    String notNow() { return ar ? "ليس الآن" : "Not now"; }
    String homeUnavailable() {
        return ar ? "يتعذّر فتح إعدادات الشاشة الرئيسية على هذا التلفزيون." : "This TV can’t open Home app settings.";
    }
    /** The saved city in this language; set by {@link Screen#loadText}. */
    String cityName = "";
    String city() { return cityName; }
    /** Home's tile: the label over the count. */
    String all(int n) { return allTitle() + sep() + d(String.valueOf(n)); }
    String ampm(boolean am) { return ar ? (am ? "ص" : "م") : (am ? "AM" : "PM"); }
    String adhanAt() { return ar ? "الأذان" : "Adhan at"; }
    String nowTag() { return ar ? "الآن" : "NOW"; }
    String nextTag() { return ar ? "التالية" : "NEXT"; }
    String jumuahLabel() { return ar ? "صلاة الجمعة" : "JUMU'AH"; }
    String jumuah() { return ar ? "الجمعة" : "Jumu'ah"; }
    // The morning and evening adhkar: 0 the morning's, 1 the evening's.
    String adhkar(int which) { return which == Adhkar.MORNING ? (ar ? "أذكار الصباح" : "Morning adhkar") : (ar ? "أذكار المساء" : "Evening adhkar"); }
    String adhkarAny() { return ar ? "الأذكار" : "Adhkar"; }
    String adhkarRow() { return ar ? "أذكار الصباح والمساء" : "Morning and evening adhkar"; }
    String adhkarHelp() { return ar ? "تظهر في الرئيسية في وقتها حتى تقرأها" : "Offered on Home at their time, until you have read them"; }
    String adhkarRead() { return ar ? "قراءة الأذكار" : "Read the adhkar"; }
    String adhkarReadHelp() { return ar ? "بالعدد والمصدر · وأيضًا من مواقيت اليوم" : "With their counts and sources · also in Today’s prayers"; }
    String adhkarNext() { return ar ? "التالي" : "Next"; }
    String adhkarCount() { return ar ? "عدّ" : "Count"; }
    String adhkarTime(int n, int of) { return d(ar ? "المرة " + n + " من " + of : n + " of " + of); }
    String adhkarClosing() { return "تَقَبَّلَ اللَّهُ مِنَّا وَمِنْكُمْ"; }
    String adhkarDone(int which) {
        if (ar) return "أتممت " + adhkar(which);
        return "May Allah accept it from us and from you. You have finished the " + (which == Adhkar.MORNING ? "morning" : "evening") + " adhkar.";
    }
    String hintTurn() { return ar ? "◀  التالي      ▶  السابق" : "◀  Previous      ▶  Next"; }
    String hintPrevious() { return ar ? "▶  السابق" : "◀  Previous"; }
    String kahf() { return ar ? "سورة الكهف اليوم" : "Surat Al-Kahf today"; }
    String iftar() { return ar ? "الإفطار" : "Iftar"; }
    String iftarTag() { return ar ? "الإفطار" : "IFTAR"; }
    String suhoorTag() { return ar ? "الإمساك" : "SUHOOR"; }
    String suhoorEnds(String time) { return d(ar ? "السحور حتى " + time : "Suhoor ends " + time); }
    String comingSoon() { return ar ? "هذه الشاشة قادمة في التحديث التالي" : "This screen comes in the next update"; }

    String hintOk(String what) { return "OK  " + what; }
    String hintApps() { return ar ? "▼  التطبيقات" : "▼  Apps"; }
    String hintRadioMore(boolean reciter) { return (ar ? "اضغط مطولًا  " : "Hold OK  ") + (reciter ? (ar ? "السور والقرّاء" : "Surahs and reciters") : (ar ? "المحطة والخيارات" : "Station and options")); }
    String open(String app) { return ar ? "فتح " + app : "Open " + app; }
    String network() { return ar ? "إعدادات الشبكة" : "Network settings"; }

    // Home's weather card (Weather) and its row in Settings → Display
    /** A temperature in °C, in the chosen unit: "21°". */
    String degrees(double celsius, boolean fahrenheit) {
        long n = Math.round(fahrenheit ? celsius * 9 / 5 + 32 : celsius);
        // Left-to-right embedding, or the minus would land after the number in an Arabic line.
        return "\u202A" + d(n + "°") + "\u202C";
    }
    /** The sky for a WMO weather code. */
    String sky(int code) {
        if (code == 0) return ar ? "صحو" : "Clear";
        if (code <= 2) return ar ? "غائم جزئيًا" : "Partly cloudy";
        if (code == 3) return ar ? "غائم" : "Cloudy";
        if (code <= 48) return ar ? "ضباب" : "Fog";
        if (code <= 57) return ar ? "رذاذ" : "Drizzle";
        if (code >= 95) return ar ? "عاصفة رعدية" : "Thunderstorm";
        if ((code >= 71 && code <= 77) || code == 85 || code == 86) return ar ? "ثلوج" : "Snow";
        return ar ? "مطر" : "Rain";
    }
    String weatherNone() { return ar ? "لا تتوفر حالة الطقس الآن" : "No weather right now"; }
    String weatherRow() { return ar ? "الطقس في الرئيسية" : "Weather on Home"; }
    String weatherHelp() {
        return d(ar ? "من Open-Meteo.com · يُرسَل موقع المدينة المختارة فقط" : "From Open-Meteo.com · sends only the chosen city's location");
    }
    String[] weatherChoices() { return ar ? new String[] {"إيقاف", "°م", "°ف"} : new String[] {"Off", "°C", "°F"}; }

    // The occasions Home celebrates (Occasion), their greeting and their row in Settings → Display
    /** In "Next prayer"'s place on Home. */
    String occasion(Occasion o, int hijriYear) {
        switch (o) {
            case RAMADAN: return ar ? "رمضان مبارك" : "Ramadan Mubarak";
            case LAST_TEN: return ar ? d("العشر الأواخر · تحرَّوا ليلة القدر") : "The last ten nights";
            case EID_FITR: return ar ? "عيد فطر مبارك" : "Eid Mubarak";
            case EID_ADHA: return ar ? "عيد أضحى مبارك" : "Eid al-Adha Mubarak";
            case NEW_YEAR: return d((ar ? "عام هجري جديد " : "New Hijri year ") + hijriYear);
            default: return ar ? "المولد النبوي الشريف" : "The Prophet’s birth · Mawlid";
        }
    }
    /** Full screen, over {@link #greetingPrayer}. */
    String greeting(Occasion o) {
        if (o == Occasion.RAMADAN) return ar ? "رمضان مبارك" : "Ramadan Mubarak";
        return ar ? "عيد مبارك" : "Eid Mubarak";
    }
    String greetingPrayer(Occasion o) {
        if (o == Occasion.RAMADAN) return ar ? "تقبّل الله صيامكم وقيامكم" : "May Allah accept your fasting and prayers";
        return ar ? "تقبّل الله منا ومنكم" : "May Allah accept from us and from you";
    }
    String greetingHint() { return ar ? "اضغط OK للرئيسية" : "Press OK for Home"; }
    /** One quiet line for the fasts of Arafah and Ashura ({@link Occasion#fast}), from the evening before. */
    String fast(int which, boolean tomorrow) {
        String day = which == Occasion.ARAFAH ? (ar ? "يوم عرفة" : "Arafah") : (ar ? "عاشوراء" : "Ashura");
        if (ar) return (tomorrow ? "غدًا " : "اليوم ") + day + "، " + "صيامه سُنّة";
        return day + (tomorrow ? " tomorrow" : " today") + d(" · ") + "Sunnah fast";
    }
    String iftarAt() { return ar ? "الإفطار" : "Iftar"; }
    String occasionsRow() { return ar ? "المناسبات الإسلامية" : "Islamic occasions"; }
    String occasionsHelp() {
        return ar ? "ألوان وتهنئة في الرئيسية: رمضان والعيدان ورأس السنة الهجرية والمولد"
            : "Home’s colours in Ramadan, on the Eids and other days";
    }
    String[] occasionsChoices() { return ar ? new String[] {"إيقاف", "بلا المولد", "الكل"} : new String[] {"Off", "No Mawlid", "All"}; }

    // Inputs panel (design/Inputs.dc.html)
    String inputs() { return ar ? "مصادر الإدخال" : "Inputs"; }
    String inputSwitch() { return ar ? "تبديل" : "Switch"; }
    /** The panel's first row: the TV's own channels, from its built-in receiver. */
    String inputChannels() { return ar ? "قنوات التلفاز" : "TV channels"; }
    String inputOn() { return ar ? "متصل" : "Connected"; }
    String inputsNone() { return ar ? "لم يُعثر على مصادر إدخال" : "No inputs found"; }
    String inputsRefresh() { return ar ? "تحديث القائمة" : "Look again"; }
    String inputFailed() { return ar ? "تعذّر فتحه · اضغط OK للمحاولة مجددًا" : d("Couldn’t open it · press OK to try again"); }
    String inputOff() { return ar ? "غير متصل" : "Not connected"; }

    // Screensaver (design/Screensaver.dc.html)
    /**
     * The time left to a prayer, never in seconds: "10:36" from an hour up, then "27 min". It counts as the clock does, so a
     * minute that has begun is still whole. After "بعد", Arabic counts take their proper forms: دقيقة واحدة، دقيقتين،
     * ٣–١٠ دقائق، ١١+ دقيقة.
     */
    String left(long seconds) {
        long m = Math.max(1, (seconds + 59) / 60);
        if (m >= 60) return d(String.format(java.util.Locale.US, "%d:%02d", m / 60, m % 60));
        if (!ar) return d(m + " min");
        return m == 1 ? "دقيقة واحدة" : m == 2 ? "دقيقتين" : d(m + (m <= 10 ? " دقائق" : " دقيقة"));
    }

    // Reminder and call to prayer (design/Home.dc.html approach/now, design/ApproachVideo.dc.html)
    String apLabel() { return ar ? "اقتربت الصلاة" : "PRAYER APPROACHING"; }
    /** "Asr in 13 minutes". */
    String apTitle(String prayer, long seconds) {
        String left = left(seconds);
        return prayer + " " + in(left.equals(d("1 min")) ? d("1 minute") : left.replace(" min", " minutes"));
    }
    String apOk() { return ar ? "حسنًا" : "Got it"; }
    String nowLabel() { return ar ? "حان الآن وقت صلاة" : "IT'S TIME FOR"; }
    String play() { return ar ? "تشغيل الأذان" : "Play adhan"; }
    String stop() { return ar ? "إيقاف الأذان" : "Stop adhan"; }
    String dismiss() { return ar ? "إغلاق" : "Close"; }
    // Radio: Home's card and panel, the screen-off view, the screensaver line and the Settings section.
    String audioTitle(boolean reciter) {
        if (reciter) return ar ? "القرآن الكريم" : "Quran";
        return ar ? "الإذاعة" : "Radio";
    }
    String sourceRow(boolean reciter) { return reciter ? (ar ? "تلاوة متواصلة" : "Non-stop") : stationRow(); }
    String sourceLong(boolean reciter) { return reciter ? (ar ? "تلاوة متواصلة" : "Non-stop recitation") : (ar ? "محطة الإذاعة" : "Radio station"); }
    String reciterHelp() { return ar ? "قارئ واحد ليل نهار، لبطاقة القرآن في الرئيسية" : "One reciter, day and night, for the Quran card on Home"; }
    String stationHelp() { return ar ? "لبطاقة الإذاعة في الرئيسية" : "For the Radio card on Home"; }
    String playingRow(int state) {
        switch (state) {
            case Radio.PLAYING: return ar ? "يعمل الآن" : "Playing now";
            case Radio.OFF: return ar ? "لا شيء يعمل الآن" : "Nothing is playing";
            default: return radioStatus(state);
        }
    }
    String station(Radio.Station s) { return d(ar ? s.ar : s.en); }
    String stationWhere(Radio.Station s) { return d(ar ? s.whereAr : s.whereEn); }
    /** A station in a list: its name and place, since several are called إذاعة القرآن الكريم. */
    String stationChoice(Radio.Station s) { return s.reciter && s.surah == 0 ? station(s) : station(s) + sep() + stationWhere(s); }
    String stationRow() { return ar ? "المحطة" : "Station"; }
    String[] stationGroups() {
        return ar ? new String[] {"إذاعات القرآن الكريم", "القرّاء"} : new String[] {"Quran radio stations", "Reciters"};
    }
    /** A surah isn't live: it plays, and its connection, not its signal, can fail. */
    String radioStatus(Radio.Station st, int s) {
        if (st.surah == 0) return radioStatus(s);
        if (s == Radio.PLAYING) return ar ? "تُتلى الآن" : "Playing";
        if (s == Radio.RETRYING) return ar ? "انقطع الاتصال · نعيد المحاولة" : "Connection lost · retrying";
        return radioStatus(s);
    }
    String radioStatus(int s) {
        switch (s) {
            case Radio.PLAYING: return ar ? "على الهواء" : "On air";
            case Radio.CONNECTING: return ar ? "جارٍ الاتصال…" : "Connecting…";
            case Radio.RETRYING: return ar ? "انقطع البث · نعيد المحاولة" : "Signal lost · retrying";
            case Radio.PAUSED: return ar ? "متوقفة للأذان" : "Paused for the adhan";
            default: return ar ? "متوقفة" : "Off";
        }
    }
    /** A surah left halfway. */
    String radioResume() { return ar ? "متابعة" : "Resume"; }
    String radioContinue(String at) { return radioResume() + (ar ? " من " : " at ") + d(at); }
    String surah() { return ar ? "سورة" : "Surah"; }
    String surahPick() { return ar ? "اختر سورة" : "Choose a surah"; }
    String surahItem(int n) { return d(n + "   ") + Surahs.name(ar, n); }
    String surahBy(int n) { return (ar ? "سورة " : "Surah ") + Surahs.name(ar, n) + (ar ? ": بصوت من؟" : ": recited by whom?"); }
    String surahReciter(int i) { return Surahs.RECITERS[i][ar ? 1 : 2]; }
    String surahRow() { return ar ? "القرآن سورة سورة" : "Quran by surah"; }
    String surahHelp() { return ar ? "لبطاقة القرآن · تتوالى السور من حيث توقفت" : "For the Quran card · one surah after another, from where you stopped"; }
    String surahNone() { return ar ? "غير مختارة" : "Not chosen"; }
    String kahfNote() { return ar ? "استمع إلى سورة الكهف" : "Listen to Surat Al-Kahf"; }
    String radioPlay() { return ar ? "تشغيل" : "Play"; }
    String radioStop() { return ar ? "إيقاف" : "Stop"; }
    String screenOff() { return ar ? "إطفاء الشاشة" : "Turn screen off"; }
    String playDark() { return ar ? "صوت بلا صورة" : "Play, screen off"; }
    String radioNote() {
        return d(ar ? "يستمر الصوت على الشاشة الرئيسية وشاشة التوقف ويتوقف عند فتح تطبيق آخر"
                    : "Playback continues on Home and the screensaver and stops when you open another app.");
    }
    String screenOffNote() {
        return ar ? "الصوت مستمر. اضغط OK لتعود الصورة" : "The sound goes on. Press OK to bring the picture back";
    }
    String hintClose() { return ar ? "رجوع  إغلاق" : "Back  Close"; }
    String sectionRadio() { return ar ? "القرآن والإذاعة" : "Quran & radio"; }
    String afterAdhanRow() { return ar ? "بعد انتهاء الأذان" : "When the adhan ends"; }
    String afterAdhanHelp() { return ar ? "القرآن والإذاعة يتوقفان أثناء الأذان" : "The Quran and radio pause for the adhan"; }
    String[] afterAdhanChoices() { return ar ? new String[] {"يستأنفان", "يبقيان متوقفين"} : new String[] {"Resume", "Stay off"}; }
    String radioDarkRow() { return ar ? "إطفاء الشاشة أثناء الاستماع" : "Screen off while listening"; }
    String radioDarkHelp() {
        return ar ? "من بدء شاشة توقف سكينة تي في · يستمر الصوت" : "Counted from Sakinah’s screensaver · the sound goes on";
    }
    String[] radioDarkChoices() {
        return ar ? new String[] {"مع بدئها", "بعدها بـ 15 د", "أبدًا"} : new String[] {"As it starts", "15 min later", "Never"};
    }

    /** The call screen's hint: how it closes by itself (Settings → Reminders); 0 is when the adhan ends. */
    /** The call screen's hint: left until it closes by itself ("9:41"), or null when the adhan's end closes it. */
    String nowHint(String left) {
        String back = ar ? "رجوع  إغلاق" : "Back  Close";
        if (left == null) return back + "        " + (ar ? "تُغلق وحدها بعد الأذان" : "Closes by itself after the adhan");
        return back + "        " + (ar ? "تُغلق وحدها بعد " : "Closes by itself in ") + left;
    }
    String mutedTv() { return ar ? "التلفاز صامت" : "The TV is muted"; }
    String silencedAll() { return ar ? "كل أصوات الصلاة متوقفة" : "All prayer sounds are off"; }
    String adhanFailed() { return ar ? "تعذّر تشغيل الأذان" : "The adhan couldn’t be played"; }
    String retry() { return ar ? "حاول مجددًا" : "Try again"; }
    String callCloseRow() { return ar ? "إغلاق شاشة الأذان" : "Close the call screen"; }
    String callCloseHelp() { return ar ? "ثم تعود إلى ما كنت تشاهده" : "Then back to what you were watching"; }
    /** In the order of the row's minutes: 0 (after the adhan), 1, 5, 10. */
    String[] callCloseChoices() {
        return ar ? new String[] {"بعد الأذان", "1 د", "5 د", "10 د"} : new String[] {"After adhan", "1 min", "5 min", "10 min"};
    }
    String voiceRow() { return ar ? "صوت الأذان" : "Adhan voice"; }
    String voiceHelp() { return ar ? "لكل الصلوات عدا الفجر" : "Every prayer but Fajr"; }
    String fajrVoiceRow() { return ar ? "أذان الفجر" : "Fajr adhan"; }
    String fajrVoiceHelp() { return ar ? "يُفضَّل أذان فيه «الصلاة خير من النوم»" : "Best with “prayer is better than sleep”"; }

    // All apps (design/AllApps.dc.html)
    String allTitle() { return ar ? "كل التطبيقات" : "All apps"; }
    String back() { return ar ? "رجوع" : "Back"; }
    /** "Asr in", followed by the countdown. */
    String chip(String prayer) { return ar ? prayer + " بعد" : prayer + " in"; }
    /** Under the focused app's name: what holding OK does, or that it can't be removed. */
    String holdUninstall() { return ar ? "اضغط مطولًا على OK لإلغاء التثبيت" : "Hold OK to uninstall"; }
    String builtIn() { return ar ? "من تطبيقات التلفاز" : "Part of the TV"; }
    String hintOpen() { return ar ? "OK  فتح" : "OK  Open"; }
    String mostUsed() { return ar ? "الأكثر استخدامًا أولًا" : "Most used first"; }
    String appOfTv() { return ar ? "نسخة التلفاز" : "The TV’s own"; }
    String uninstallAsk(String app) { return ar ? "إلغاء تثبيت " + app + "؟" : "Uninstall " + app + "?"; }
    String uninstallNote() { return ar ? "سيطلب التلفاز تأكيدًا أخيرًا" : "The TV asks once more before it goes"; }
    String uninstall() { return ar ? "إلغاء تثبيت التطبيق" : "Uninstall"; }
    String cancel() { return ar ? "إلغاء" : "Cancel"; }

    // Prayer day (design/PrayerDay.dc.html)
    String dayTitle() { return ar ? "مواقيت اليوم" : "Today's prayers"; }
    String home() { return ar ? "الرئيسية" : "Home"; }
    String school(Madhab m) {
        if (m == Madhab.HANAFI) return ar ? "العصر: الحنفي" : "Asr: Hanafi";
        return ar ? "العصر: الجمهور (شافعي)" : "Asr: standard (Shafi‘i)";
    }

    String hanafi() { return ar ? "(الحنفي)" : "(Hanafi)"; }
    String methodUsual(String method, String city) { return method + sep() + (ar ? "المعتاد في " + city : "usual in " + city); }
    /** A name short enough for a line of times. */
    String methodShort(Method m) {
        switch (m.id) {
            case "KARACHI": return ar ? "كراتشي" : "Karachi";
            case "OMAN_AWQAF": return ar ? "أوقاف عُمان" : "Awqaf, Oman";
            case "MOROCCO_HABOUS": return ar ? "أوقاف المغرب" : "Habous, Morocco";
            case "UMM_AL_QURA": return ar ? "أم القرى" : "Umm al-Qura";
            case "NORTH_AMERICA": return "ISNA";
            case "EGYPTIAN": return ar ? "الهيئة المصرية" : "Egyptian Authority";
            default: return methodName(m);
        }
    }

    String methodName(Method m) {
        switch (m.id) {
            case "UMM_AL_QURA": return ar ? "أم القرى، مكة المكرمة" : "Umm al-Qura, Makkah";
            case "MUSLIM_WORLD_LEAGUE": return ar ? "رابطة العالم الإسلامي" : "Muslim World League";
            case "KARACHI": return ar ? "جامعة العلوم الإسلامية، كراتشي" : "University of Islamic Sciences, Karachi";
            case "DUBAI": return ar ? "دبي" : "Dubai";
            case "KUWAIT": return ar ? "الكويت" : "Kuwait";
            case "QATAR": return ar ? "قطر" : "Qatar";
            case "NORTH_AMERICA": return ar ? "الجمعية الإسلامية لأمريكا الشمالية" : "ISNA, North America";
            case "MOON_SIGHTING_COMMITTEE": return ar ? "لجنة رؤية الهلال" : "Moonsighting Committee";
            case "SINGAPORE": return ar ? "سنغافورة" : "Singapore";
            case "OMAN_AWQAF": return ar ? "وزارة الأوقاف والشؤون الدينية، سلطنة عُمان" : "Ministry of Awqaf, Oman";
            case "MOROCCO_HABOUS": return ar ? "وزارة الأوقاف والشؤون الإسلامية، المملكة المغربية" : "Ministry of Habous, Morocco";
            default: return ar ? "الهيئة المصرية العامة للمساحة" : "Egyptian General Authority of Survey";
        }
    }

    /**
     * "Fajr angle 19.5° · Isha 17.5°", or Isha as minutes after Maghrib where the method fixes it that way, and
     * the minutes a method adds to Dhuhr, Asr and Maghrib where it does.
     */
    String methodAngles(Method m) {
        CalculationParameters p = m.parameters();
        String fajr = (ar ? "زاوية الفجر " : "Fajr angle ") + trim(p.fajrAngle) + "°";
        String isha = p.ishaInterval > 0
            ? (ar ? "العشاء بعد المغرب بـ " + p.ishaInterval + " دقيقة" : "Isha " + p.ishaInterval + " min after Maghrib")
                // PrayerDay makes Umm al-Qura's 120 in Ramadan.
                + (m == Method.UMM_AL_QURA ? (ar ? " (120 في رمضان)" : " (120 in Ramadan)") : "")
            : (ar ? "العشاء " : "Isha ") + trim(p.ishaAngle) + "°";
        int plus = m.dayAdjustment();
        String extra = m == Method.MOROCCO_HABOUS
            ? ar ? " · الظهر +5 دقائق · أفق كل مدينة" : " · Dhuhr +5 min · each city's horizon"
            : plus == 0 ? ""
            : ar ? " · +" + plus + (plus == 1 ? " دقيقة" : " دقائق") + " للظهر والعصر والمغرب" : " · Dhuhr, Asr and Maghrib +" + plus + " min";
        return d(fajr + " · " + isha + extra);
    }

    private static String trim(double v) {
        return v == Math.rint(v) ? String.valueOf((int) v) : String.valueOf(v);
    }

    // Settings (design/Settings.dc.html)
    String sectionPrayer() { return ar ? "مواقيت الصلاة" : "Prayer times"; }
    String sectionAdjust() { return ar ? "تعديل المواقيت" : "Adjust the times"; }
    /** A time's adjustment between its − and + buttons: "+2", "0", "-3" (minutes). */
    String minutesSigned(int n) {
        // Left-to-right embedding: in an Arabic line the sign would otherwise land after the number ("2+").
        return "\u202A" + d(n > 0 ? "+" + n : String.valueOf(n)) + "\u202C";
    }
    /** Under each time's name: what it is with the adjustment (Fajr is tomorrow's after Isha), and what the buttons do. */
    String adjustTimeHelp(String before, String after, boolean tomorrow) {
        String day = tomorrow ? (ar ? "غدًا " : "Tomorrow ") : (ar ? "اليوم " : "Today ");
        // Isolated, so the arrow keeps pointing from the old time to the new one in an Arabic line.
        return day + (before.equals(after) ? after : before + (ar ? " ← " : " → ") + after);
    }
    String sectionReminders() { return ar ? "التذكير قبل الصلاة" : "Reminders"; }
    String sectionAdhan() { return ar ? "الأذان والصوت" : "Adhan & sound"; }
    String sectionDisplay() { return ar ? "الشكل واللغة" : "Look & language"; }
    String sectionDevice() { return ar ? "هذا التلفاز" : "This TV"; }
    String sectionNews() { return ar ? "التحديثات" : "Updates"; }
    /** A release's heading on the What's new page: «سكينة تي في 0.5» / "Sakinah TV 0.5", in the chosen digits. */
    String newsVersion(String version) {
        return (ar ? "سكينة تي في " : "Sakinah TV ") + version(version);
    }
    /** A version number in the chosen digits, with the Arabic decimal mark beside Eastern digits. */
    String version(String v) { return eastern ? d(v).replace('.', '٫') : v; }
    /**
     * Settings → What's new, newest release first: each group is a version (its heading, newsVersion), then a few
     * short lines, the same lines in the same order in both languages. Each line goes through d(), so its numbers
     * follow the digits setting. Each release puts its group on top (gh.md, release step 3).
     */
    String[][] news() {
        if (ar) return new String[][] {
            {"1.0.1",
                "شاشة الأذان تُغلق وحدها بعد انتهاء الأذان افتراضيًا",
                "رابط دعم المشروع على الرئيسية وفي الإعدادات وصفحة التثبيت"},
            {"1.0",
                "شكل جديد كليًا: قبة واحدة في كل الشاشات بألوان السماء في كل ساعة",
                "نافذة الصلاة القادمة تريك كل يوم بلدًا مسلمًا، من 14 بلدًا",
                "شاشة توقف بمعالم العالم الإسلامي",
                "القرآن الكريم سورة سورة، وأذكار الصباح والمساء",
                "الطقس والإذاعة في الرئيسية، والتطبيقات بحسب استخدامك",
                "تنبيه حين يصدر تحديث، وتثبيته بضغطة واحدة"},
        };
        return new String[][] {
            {"1.0.1",
                "The call screen now closes when the adhan ends by default",
                "A link to support the project on Home, in Settings and on the install page"},
            {"1.0",
                "A new look throughout: one dome on every screen, in the colours of the hour's sky",
                "The next prayer's window shows a Muslim country each day, from a set of 14",
                "A screensaver of landmarks across the Muslim world",
                "The Quran surah by surah, and the morning and evening adhkar",
                "Weather and radio on Home, and apps ordered by how much you use them",
                "A note when an update is out, installed with one press"},
        };
    }
    String adjustReset() { return ar ? "إعادة كل المواقيت كما حُسبت" : "Back to the calculated times"; }
    String adjustResetHelp(boolean any) { return any ? (ar ? "يمسح الدقائق المضافة أعلاه" : "Clears the minutes added above") : (ar ? "لم تُضف دقائق" : "No minutes are added"); }
    String reset() { return ar ? "إعادة" : "Reset"; }
    String preview() { return ar ? "العصر اليوم بهذه الإعدادات" : "Asr today with these settings"; }
    String location() { return ar ? "الموقع" : "Location"; }
    String country() { return ar ? "الدولة" : "Country"; }
    String region() { return ar ? "المنطقة" : "Region"; }
    /** Location's first step, in the order of Prefs.REGIONS. */
    String[] regions() {
        return ar ? new String[] {"الدول العربية", "آسيا", "أوروبا", "الأمريكتان", "أفريقيا", "أوقيانوسيا"}
            : new String[] {"Arab world", "Asia", "Europe", "Americas", "Africa", "Oceania"};
    }
    String locationHelp(double lat, double lng) {
        String ns = lat >= 0 ? (ar ? "ش" : "N") : (ar ? "ج" : "S");
        String ew = lng >= 0 ? (ar ? "ق" : "E") : (ar ? "غ" : "W");
        return d(String.format(java.util.Locale.US, "%.2f° %s · %.2f° %s", Math.abs(lat), ns, Math.abs(lng), ew)
            + (ar ? " · يُختار من القائمة" : " · chosen from the list"));
    }
    String place(String city, String country) { return city + (ar ? "، " : ", ") + country; }
    String method() { return ar ? "طريقة الحساب" : "Calculation method"; }
    String asrSchool() { return ar ? "مذهب العصر" : "Asr school"; }
    String asrSchoolHelp(String asr) { return (ar ? "يغيّر العصر فقط · اليوم " : d("Only changes Asr · today ")) + asr; }
    String[] asrSchools() { return ar ? new String[] {"الجمهور", "الحنفي"} : new String[] {"Standard", "Hanafi"}; }
    String hijriAdjust() { return ar ? "تعديل التاريخ الهجري" : "Hijri date adjustment"; }
    String hijriToday(String date) { return (ar ? "اليوم: " : "Today: ") + date; }
    String days(int n) {
        String sign = n > 0 ? "+" : "";
        if (!ar) return d(sign + n + (Math.abs(n) == 1 ? " day" : " days"));
        return d(sign + n + (Math.abs(n) == 2 ? " يومان" : " يوم"));
    }
    String roomRow() { return roomTitle(); }
    String roomHelp() { return ar ? "لمعرفة القبلة بالنسبة لمكان جلوسك" : "So the Qibla is shown from where you sit"; }
    String notSet() { return ar ? "لم يُحدَّد" : "Not set"; }
    String remind() { return ar ? "التنبيه قبل الصلاة" : "Remind me before prayer"; }
    String remindHelp() { return ar ? "على الرئيسية وفوق الفيديو" : "On Home and over video"; }
    String[] remindChoices() {
        return ar ? new String[] {"5 د", "10 د", "15 د", "20 د", "30 د", "إيقاف"}
                  : new String[] {"5 min", "10 min", "15 min", "20 min", "30 min", "Off"};
    }
    String remindVoiceRow() { return ar ? "تذكير صوتي" : "Spoken reminder"; }
    String remindVoiceHelp() { return ar ? "«اقترب موعد صلاة …» مع التذكير" : "Says «اقترب موعد صلاة …» with the reminder"; }
    // What is heard at each prayer (Settings → Adhan & sound, and each row of Prayer day)
    String silenceRow() { return ar ? "إيقاف كل أصوات الصلاة" : "Silence all prayer sounds"; }
    String silenceHelp() { return ar ? "تبقى التنبيهات وشاشة الأذان، بلا صوت" : "Reminders and the call still show, without sound"; }
    String silencedHere() { return ar ? "متوقف: كل أصوات الصلاة متوقفة" : "Off: all prayer sounds are silenced"; }
    String beginsRow() { return ar ? "عند دخول الوقت" : "When a prayer begins"; }
    String beginsHelp() { return ar ? "لكل الصلوات" : "For every prayer"; }
    String beginsMixed() { return ar ? "مختلف بين الصلوات؛ تجده في «مواقيت اليوم»" : "Set per prayer, in Today & Qibla"; }
    String[] sounds() { return ar ? new String[] {"الأذان كاملًا", "إعلان الوقت", "بلا صوت"} : new String[] {"Full adhan", "Spoken time", "Silent"}; }
    String[] soundChoices() {
        return ar ? new String[] {"الأذان كاملًا\nشاشة الأذان والصوت فوق أي شيء يُعرض", "إعلان الوقت\n«حان الآن موعد صلاة …» دون شاشة", "بلا صوت\nلا شاشة ولا صوت؛ يبقى التذكير قبل الصلاة"}
            : new String[] {"Full adhan\nThe call screen and the adhan, over whatever is on", "Spoken time\nOnly «حان الآن موعد صلاة …», no screen", "Silent\nNo screen and no sound; the reminder before it stays"};
    }
    String soundWhy() { return ar ? "ماذا يحدث عند دخول وقت هذه الصلاة؟" : "What happens when this prayer begins?"; }
    String soundFor() { return ar ? "صوت هذه الصلاة" : "Sound for this prayer"; }
    String soundWaits() { return ar ? "بانتظار اختيار المدينة" : "Waits for your city"; }
    String sunriseNote() { return ar ? "ينتهي وقت الفجر · لا أذان له" : d("Fajr ends · no adhan"); }
    String mutedRow() { return ar ? "إذا كان التلفاز صامتًا" : "When the TV is muted"; }
    String mutedHelp() { return ar ? "مستوى الأذان حينها، ثم يعود كما كان" : "How loud the adhan is then; it goes back after"; }
    String mutedSample() { return ar ? "هذا هو المستوى…" : "This is how loud it would be…"; }
    String[] mutedChoices() { return ar ? new String[] {"يبقى صامتًا", "10٪", "20٪", "35٪"} : new String[] {"Stay silent", "10%", "20%", "35%"}; }
    String mutedNow() { return ar ? "التلفاز صامت الآن" : "the TV is muted now"; }
    /** "Next sound: Isha, 7:24 PM, full adhan". */
    String soundNext(String prayer, String time, int kind) {
        String what = kind == Reminders.Sound.REMINDER ? (ar ? "تذكير صوتي" : "spoken reminder") : kind == Prefs.FULL ? (ar ? "الأذان كاملًا" : "full adhan")
            : (ar ? "إعلان الوقت" : "spoken time");
        return d(ar ? "الصوت القادم: " + prayer + " " + time + "، " + what : "Next sound: " + prayer + " at " + time + ", " + what);
    }
    String soundNone() { return ar ? "لن يُسمع شيء: كل الصلوات بلا صوت" : "Nothing will be heard: every prayer is silent"; }
    String soundSilenced() { return ar ? "لن يُسمع شيء: أصوات الصلاة متوقفة" : "Nothing will be heard: prayer sounds are silenced"; }
    String soundNoCity() { return ar ? "لن يُسمع شيء حتى تختار مدينتك" : "Nothing will be heard until you choose your city"; }
    String soundNoService() { return ar ? "لن يُسمع شيء: خدمة التنبيهات متوقفة" : "Nothing will be heard: the alerts service is off"; }
    String onOff(boolean on) { return ar ? (on ? "مفعّل" : "متوقف") : (on ? "On" : "Off"); }
    /** While a choice or an amount is edited, in the row itself. */
    String hintEditing() { return ar ? "◀▶ تغيير      OK حفظ      رجوع إلغاء" : "◀▶ Change      OK Save      Back Cancel"; }
    String between(String choice) { return "‹ " + choice + " ›"; }
    String language() { return ar ? "اللغة" : "Language"; }
    String languageHelp() { return ar ? "«التلفاز» يتبع لغة التلفاز" : "“TV” follows the TV's language"; }
    String[] languages() { return new String[] {ar ? "التلفاز" : "TV", "العربية", "English"}; }
    String digits() { return ar ? "الأرقام" : "Digits"; }
    String clockRow() { return ar ? "الساعة" : "Clock"; }
    String clockHelp() { return ar ? "«التلفاز» يتبع إعداد الوقت في التلفاز" : "“TV” follows the TV's time setting"; }
    String[] clocks() { return ar ? new String[] {"التلفاز", "12 س", "24 س"} : new String[] {"TV", "12 h", "24 h"}; }
    // Night mode: Settings → Display, and the moon button beside Home's Settings.
    String nightRow() { return ar ? "الوضع الليلي" : "Night mode"; }
    String nightHelp() { return ar ? "ألوان أهدأ وأخفت للمشاهدة ليلًا" : "Calmer, dimmer colours for watching at night"; }
    String nightOn() { return ar ? "تشغيل الوضع الليلي" : "Night mode on"; }
    String nightOff() { return ar ? "إيقاف الوضع الليلي" : "Night mode off"; }
    String networkRow() { return ar ? "الشبكة" : "Network"; }
    String networkHelp() { return ar ? "واي فاي وإيثرنت، من إعدادات التلفاز" : "Wi-Fi and Ethernet, in the TV’s settings"; }
    String deviceRow() { return ar ? "إعدادات التلفاز" : "TV settings"; }
    String deviceHelp() { return ar ? "الصورة والصوت والتطبيقات والنظام" : "Picture, sound, apps and system"; }
    // Settings → Device → Sakinah TV updates (Updates): Sakinah TV contacts GitHub only when OK is pressed there.
    String updateRow() { return ar ? "تحديث سكينة تي في" : "Sakinah TV updates"; }
    String updateHelp(int state, int failure, String current, String latest) {
        String now = version(current);
        switch (state) {
            case Updates.LATEST: return ar ? "الإصدار " + now + " هو الأحدث" : "Version " + now + " is the latest";
            case Updates.AVAILABLE: return ar ? "الإصدار " + now + sep() + "الإصدار " + version(latest) + " متاح"
                : "Version " + now + sep() + version(latest) + " is out";
            case Updates.DOWNLOADING:
            case Updates.INSTALLING: return ar ? "يعود سكينة تي في وحده بعد التثبيت" : "Sakinah TV comes back by itself once installed";
            case Updates.NOT_ALLOWED: return ar ? "يحتاج التلفاز إلى إذنك للتثبيت: اضغط OK" : "The TV needs your permission to install it: press OK";
            case Updates.FAILED:
                if (failure == Updates.OFFLINE) return ar ? "التلفاز غير متصل، أو تعذّر الوصول إلى GitHub" : "The TV is offline, or GitHub can’t be reached";
                if (failure == Updates.NO_RELEASE) return ar ? "لم يُنشر إصدار بعد" : "No release has been published yet";
                if (failure == Updates.CANCELLED) return ar ? "أُلغي التثبيت، ولم يتغيّر شيء" : "The install was cancelled; nothing changed";
                if (failure == Updates.DOWNLOAD) return ar ? "انقطع التنزيل" : "The download stopped";
                return ar ? "رفض التلفاز تثبيت التحديث" : "The TV refused the update";
            default: return ar ? "الإصدار " + now + sep() + "اضغط OK للبحث عن إصدار أحدث"
                : "Version " + now + sep() + "press OK to look for a newer one";
        }
    }
    String updateValue(int state, int percent, String latest) {
        switch (state) {
            case Updates.CHECKING: return ar ? "جارٍ التحقّق…" : "Checking…";
            case Updates.LATEST: return ar ? "محدَّث" : "Up to date";
            case Updates.AVAILABLE: return ar ? "تحديث إلى " + version(latest) : "Update to " + version(latest);
            case Updates.DOWNLOADING: return d((ar ? "جارٍ التنزيل " : "Downloading ") + percent) + (eastern ? "٪" : "%");
            case Updates.INSTALLING: return ar ? "جارٍ التثبيت…" : "Installing…";
            case Updates.FAILED:
            case Updates.NOT_ALLOWED: return ar ? "حاول مجددًا" : "Try again";
            default: return ar ? "تحقّق" : "Check";
        }
    }
    String hintMove() { return ar ? "▲▼  تنقل" : "▲▼  Move"; }
    String hintChange() { return ar ? "◀▶  تغيير القيمة" : "◀▶  Change value"; }
    String hintChoose() { return ar ? "OK  اختيار" : "OK  Choose"; }
    String hintBackMenu() { return ar ? "رجوع  القائمة" : "Back  Menu"; }
    String hintEdit() { return ar ? "OK  تعديل" : "OK  Edit"; }
    String hintSwitch() { return ar ? "OK  تشغيل/إيقاف" : "OK  On/Off"; }
    String hintSave() { return ar ? "OK  حفظ" : "OK  Save"; }
    String hintBackCancel() { return ar ? "رجوع  إلغاء" : "Back  Cancel"; }
    String saved() { return ar ? "✓  تم الحفظ" : "✓  Saved"; }
    String qibla() { return ar ? "القبلة" : "QIBLA"; }
    String north() { return ar ? "الشمال ▲" : "▲ North"; }
    String qiblaHint() { return ar ? "وجّه الشمال على البوصلة نحو الشمال الحقيقي" : "Line up the compass north with true north"; }
    String hintBackHome() { return ar ? "رجوع  الرئيسية" : "Back  Home"; }
    String rowNow() { return ar ? "الآن" : "now"; }
    /** Sunrise is masculine in Arabic (الشروق مضى); the prayers are feminine (الصلاة مضت). */
    String passed(boolean sunrise) { return ar ? (sunrise ? "مضى" : "مضت") : "passed"; }
    String in(String duration) { return d(ar ? "بعد " + duration : "in " + duration); }

    /** "South-east · from Cairo" for a bearing in degrees from true north. */
    String qiblaDirection(double bearing) {
        return octant(bearing) + (ar ? " · من " : " · from ") + city();
    }

    String octant(double bearing) {
        String[] names = ar ? new String[] {"شمال", "شمال شرق", "شرق", "جنوب شرق", "جنوب", "جنوب غرب", "غرب", "شمال غرب"}
                            : new String[] {"North", "North-east", "East", "South-east", "South", "South-west", "West", "North-west"};
        return names[sector(bearing)];
    }

    /**
     * Where the Qibla is for someone facing the TV, from its angle clockwise from straight ahead. Right and left
     * are the viewer's own, so they never mirror with the layout.
     */
    String qiblaRelative(double clockwise) {
        String[] where = ar
            ? new String[] {"أمامك", "أمامك إلى اليمين", "على يمينك", "خلفك إلى اليمين", "خلفك", "خلفك إلى اليسار", "على يسارك", "أمامك إلى اليسار"}
            : new String[] {"ahead of you", "ahead, to your right", "to your right", "behind, to your right", "behind you",
                            "behind, to your left", "to your left", "ahead, to your left"};
        return (ar ? "القبلة " : "Qibla is ") + where[sector(clockwise)];
    }

    /** "North-west · 320°". */
    String bearingLabel(int degrees) { return d(octant(degrees) + " · " + degrees + "°"); }

    String facingLine(int facing) { return (ar ? "تجلس مواجهًا: " : "You face: ") + bearingLabel(facing); }
    String tvMarker() { return ar ? "التلفاز ▲" : "▲ TV"; }
    String roomButton(boolean set) { return ar ? (set ? "تغيير اتجاه الغرفة" : "حدّد اتجاه الغرفة") : (set ? "Change room direction" : "Set room direction"); }
    String roomTitle() { return ar ? "اتجاه الغرفة" : "Room direction"; }
    String roomTip() {
        return d(ar ? "1.  قف مواجهًا للتلفاز\n2.  افتح البوصلة في هاتفك، وأمسكه مستويًا أمامك\n3.  اضبط الرقم هنا على ما تقرؤه"
                    : "1.  Stand facing the TV\n2.  Open your phone’s compass and hold it flat in front of you\n3.  Set the number here to what it reads");
    }
    String roomPreview() { return ar ? "أدخل قراءة البوصلة" : "Enter your compass reading"; }
    /** ready: there is a reading to save. */
    String roomKeys(boolean ready) {
        return d(ar ? "◀ ▶  5°     ▲ ▼  45°     " + (ready ? "OK  حفظ الاتجاه     " : "") + "رجوع  إلغاء"
                    : "◀ ▶  5°     ▲ ▼  45°     " + (ready ? "OK  Save direction     " : "") + "Back  Cancel");
    }
    String hintQibla() { return ar ? "◀  القبلة" : "▶  Qibla"; }
    String hintTimes() { return ar ? "▶  المواقيت" : "◀  Times"; }

    private static int sector(double degrees) {
        return (int) Math.round(((degrees % 360) + 360) % 360 / 45) % 8;
    }

    /** Fajr, Sunrise, Dhuhr, Asr, Maghrib, Isha. */
    String[] prayerNames() {
        return ar ? new String[] {"الفجر", "الشروق", "الظهر", "العصر", "المغرب", "العشاء"}
                  : new String[] {"Fajr", "Sunrise", "Dhuhr", "Asr", "Maghrib", "Isha"};
    }

    String[] hijriMonths() {
        return ar ? new String[] {"محرم", "صفر", "ربيع الأول", "ربيع الآخر", "جمادى الأولى", "جمادى الآخرة",
                                  "رجب", "شعبان", "رمضان", "شوال", "ذو القعدة", "ذو الحجة"}
                  : new String[] {"Muharram", "Safar", "Rabi' al-Awwal", "Rabi' al-Thani", "Jumada al-Ula",
                                  "Jumada al-Akhirah", "Rajab", "Sha'ban", "Ramadan", "Shawwal", "Dhu al-Qadah",
                                  "Dhu al-Hijjah"};
    }

    String hijriSuffix() { return ar ? " هـ" : " AH"; }

    // ---------------------------------------------------------------- Sakinah TV's own

    String viewToday(String place) { return (ar ? "المشهد: " : "Scene: ") + place; }
    /** Before the weekday from Maghrib to midnight: the night of the Hijri day that has just begun. */
    String nightOf() { return ar ? "ليلة " : "Eve of "; }
    String viewSaved() { return ar ? "المختار" : "Saved"; }
    String viewRow() { return ar ? "مشهد بطاقة الصلاة" : "Prayer card artwork"; }
    String viewHelp() { return ar ? "بلد مسلم كل يوم، أو بلد واحد. تتغيّر الصورة فقط" : "A Muslim country each day, or one. Changes the picture only"; }
    String viewDaily() { return ar ? "بلد كل يوم" : "One each day"; }
    String hintArrows() { return ar ? "▲▼ ◀▶  تنقل" : "▲▼ ◀▶  Move"; }
    /** The line under each section's name in Settings. */
    String sectionHelp(int section, String asr) {
        switch (section) {
            case 0: return (ar ? "العصر اليوم بهذه الإعدادات: " : "Asr today with these settings: ") + asr;
            case 1: return ar ? "بالدقائق، حتى " + d("30") + " دقيقة قبل الوقت المحسوب أو بعده" : "In minutes, up to " + d("30") + " before or after the calculated time";
            case 2: return ar ? "ما يظهر ويُسمع قبل كل صلاة" : "What is seen and heard before each prayer";
            case 4: return ar ? "ما يُسمع من هذا التلفاز" : "What this TV plays";
            case 5: return ar ? "ما تعرضه الشاشة الرئيسية وكيف" : "What Home shows, and how";
            case 6: return ar ? "الإعداد والشبكة والأذونات وإعدادات التلفاز" : "Setup, network, permissions and the TV’s own settings";
            case 7: return ar ? "ما الجديد، والحصول على الأحدث" : "What is new, and getting the latest";
            default: return ar ? "مجاني وبلا إعلانات" : "Free, with no ads";
        }
    }
    String updateWeekly() { return ar ? "إعلامي بالتحديثات" : "Tell me about updates"; }
    String updateWeeklyHelp() { return ar ? "ينظر في GitHub مرة في الأسبوع، ولا يرسل شيئًا عنك أو عن تلفازك" : "Looks at GitHub once a week; sends nothing about you or your TV"; }
    String updateReady() { return ar ? "تحديث جاهز" : "An update is ready"; }
    String updateInstall() { return ar ? "تثبيت التحديث" : "Install the update"; }
    String support() { return ar ? "دعم المشروع" : "Support the project"; }
    String shareRow() { return ar ? "شاركه مع أهلك وأصحابك" : "Share it with family and friends"; }
    String shareHelp() { return ar ? "رمز يفتح صفحة التثبيت على الهاتف" : "A code that opens the install page on a phone"; }
    String shareBody() { return ar ? "من يمسح هذا الرمز يجد صفحة تشرح له كيف يثبّته على تلفازه، خطوة خطوة." : "Whoever scans this gets a page that shows how to put it on their own TV, step by step."; }
    String coffeeRow() { return ar ? "ادعُني إلى فنجان قهوة" : "Buy me a coffee"; }
    String coffeeHelp() { return ar ? "لمن أراد أن يشكر من يطوّره" : "If you would like to thank the person who makes it"; }
    String coffeeBody() { return ar ? "هذا التطبيق مجاني وبلا إعلانات. إن نفع أهل بيتك، فيمكنك أن تشكر من يطوّره." : "This app is free, with no ads. If it is useful to your family, you can thank the person who makes it."; }
    String scanPhone() { return ar ? "امسح الرمز بكاميرا هاتفك" : "Scan with your phone"; }
    String hintClosePage() { return ar ? "رجوع  إغلاق" : "Back  Close"; }
}
