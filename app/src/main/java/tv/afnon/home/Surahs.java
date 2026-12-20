package tv.afnon.home;

import android.content.Context;

/**
 * The Quran surah by surah: the 114 surahs and the reciters who have all of them on mp3quran.net (Hafs, murattal).
 * A surah is one more {@link Radio.Station} of the Quran card, so the card, the screensaver and the screen-off view
 * show it as they show a station. {@link Radio} plays it, keeps the place in it, and goes on to the next one.
 */
final class Surahs {
    private Surahs() {}

    /** The pref "station" and "last_reciter" hold this for a surah; which one is in pref "surah". */
    static final String ID = "surah";
    static final int COUNT = 114, KAHF = 18;
    private static final String BASE = "https://cdn.mp3quran.net/audio/";

    private static final String[] AR = ("الفاتحة|البقرة|آل عمران|النساء|المائدة|الأنعام|الأعراف|الأنفال|التوبة|يونس|هود|يوسف"
        + "|الرعد|إبراهيم|الحجر|النحل|الإسراء|الكهف|مريم|طه|الأنبياء|الحج|المؤمنون|النور|الفرقان|الشعراء|النمل|القصص"
        + "|العنكبوت|الروم|لقمان|السجدة|الأحزاب|سبأ|فاطر|يس|الصافات|ص|الزمر|غافر|فصلت|الشورى|الزخرف|الدخان|الجاثية"
        + "|الأحقاف|محمد|الفتح|الحجرات|ق|الذاريات|الطور|النجم|القمر|الرحمن|الواقعة|الحديد|المجادلة|الحشر|الممتحنة"
        + "|الصف|الجمعة|المنافقون|التغابن|الطلاق|التحريم|الملك|القلم|الحاقة|المعارج|نوح|الجن|المزمل|المدثر|القيامة"
        + "|الإنسان|المرسلات|النبأ|النازعات|عبس|التكوير|الانفطار|المطففين|الانشقاق|البروج|الطارق|الأعلى|الغاشية|الفجر"
        + "|البلد|الشمس|الليل|الضحى|الشرح|التين|العلق|القدر|البينة|الزلزلة|العاديات|القارعة|التكاثر|العصر|الهمزة|الفيل"
        + "|قريش|الماعون|الكوثر|الكافرون|النصر|المسد|الإخلاص|الفلق|الناس").split("\\|");
    private static final String[] EN = ("Al-Fatihah|Al-Baqarah|Aal Imran|An-Nisa|Al-Ma’idah|Al-An’am|Al-A’raf|Al-Anfal|At-Tawbah"
        + "|Yunus|Hud|Yusuf|Ar-Ra’d|Ibrahim|Al-Hijr|An-Nahl|Al-Isra|Al-Kahf|Maryam|Ta-Ha|Al-Anbiya|Al-Hajj|Al-Mu’minun"
        + "|An-Nur|Al-Furqan|Ash-Shu’ara|An-Naml|Al-Qasas|Al-Ankabut|Ar-Rum|Luqman|As-Sajdah|Al-Ahzab|Saba|Fatir|Ya-Sin"
        + "|As-Saffat|Sad|Az-Zumar|Ghafir|Fussilat|Ash-Shura|Az-Zukhruf|Ad-Dukhan|Al-Jathiyah|Al-Ahqaf|Muhammad|Al-Fath"
        + "|Al-Hujurat|Qaf|Adh-Dhariyat|At-Tur|An-Najm|Al-Qamar|Ar-Rahman|Al-Waqi’ah|Al-Hadid|Al-Mujadilah|Al-Hashr"
        + "|Al-Mumtahanah|As-Saff|Al-Jumu’ah|Al-Munafiqun|At-Taghabun|At-Talaq|At-Tahrim|Al-Mulk|Al-Qalam|Al-Haqqah"
        + "|Al-Ma’arij|Nuh|Al-Jinn|Al-Muzzammil|Al-Muddaththir|Al-Qiyamah|Al-Insan|Al-Mursalat|An-Naba|An-Nazi’at|Abasa"
        + "|At-Takwir|Al-Infitar|Al-Mutaffifin|Al-Inshiqaq|Al-Buruj|At-Tariq|Al-A’la|Al-Ghashiyah|Al-Fajr|Al-Balad"
        + "|Ash-Shams|Al-Layl|Ad-Duha|Ash-Sharh|At-Tin|Al-Alaq|Al-Qadr|Al-Bayyinah|Az-Zalzalah|Al-Adiyat|Al-Qari’ah"
        + "|At-Takathur|Al-Asr|Al-Humazah|Al-Fil|Quraysh|Al-Ma’un|Al-Kawthar|Al-Kafirun|An-Nasr|Al-Masad|Al-Ikhlas"
        + "|Al-Falaq|An-Nas").split("\\|");

    /** The folder of each reciter's files, then the name in Arabic and in English. */
    static final String[][] RECITERS = {
        {"mishary-alafasy/r1", "مشاري العفاسي", "Mishary Alafasy"},
        {"abdulbasit-abdulsamad/r3", "عبد الباسط عبد الصمد", "Abdul Basit Abdul Samad"},
        {"muhammad-minshawi/r1", "محمد صديق المنشاوي", "Mohamed Siddiq Al-Minshawi"},
        {"saad-ghamdi/r1", "سعد الغامدي", "Saad Al-Ghamdi"},
        {"saud-shuraim/r1", "سعود الشريم", "Saud Al-Shuraim"},
        {"ahmad-ajmi/r1", "أحمد العجمي", "Ahmad Al-Ajmi"},
        {"yasser-dosari/r1", "ياسر الدوسري", "Yasser Al-Dosari"},
        {"nasser-qatami/r1", "ناصر القطامي", "Nasser Al-Qatami"},
        {"ali-hudhaifi/r1", "علي الحذيفي", "Ali Al-Hudhaifi"},
        {"muhammad-ayyub/r1", "محمد أيوب", "Muhammad Ayyub"},
        {"ali-jaber/r1", "علي جابر", "Ali Jaber"},
        {"muhammad-shareef/r1", "محمد رشاد الشريف", "Mohammad Rashad Al-Shareef"},
    };

    static String name(boolean ar, int surah) {
        return (ar ? AR : EN)[surah - 1];
    }

    static Radio.Station station(int surah, int reciter) {
        String[] r = RECITERS[reciter];
        return new Radio.Station(ID, "سورة " + name(true, surah), "Surah " + name(false, surah), r[1], r[2],
            String.format(java.util.Locale.US, "%s%s/%03d.mp3", BASE, r[0], surah), surah);
    }

    /** The surah last chosen, with its reciter; Al-Fatihah by the first reciter before any is. */
    static Radio.Station chosen(Context c) {
        String at = Prefs.of(c).getString("surah", "");
        int slash = at.lastIndexOf('/');
        try {
            int surah = slash < 0 ? 1 : Integer.parseInt(at.substring(slash + 1));
            if (surah >= 1 && surah <= COUNT) return station(surah, reciter(c));
        } catch (NumberFormatException ignored) {
            // Not one of ours: the first surah.
        }
        return station(1, reciter(c));
    }

    /** The reciter of the surah last chosen; stays for the next one. */
    static int reciter(Context c) {
        String at = Prefs.of(c).getString("surah", "");
        for (int i = 0; i < RECITERS.length; i++) if (at.startsWith(RECITERS[i][0] + "/")) return i;
        return 0;
    }

    /** Remembers a surah, to be heard from its beginning. */
    static void choose(Context c, Radio.Station s) {
        Prefs.of(c).edit().putString("surah", s.url.substring(BASE.length(), s.url.length() - ".mp3".length()))
            .remove("surah_at").apply();
    }

    /** Where it stopped, in milliseconds; 0 at the beginning. */
    static int place(Context c) {
        return Prefs.of(c).getInt("surah_at", 0);
    }

    static void keepPlace(Context c, int at) {
        Prefs.of(c).edit().putInt("surah_at", at).apply();
    }
}
