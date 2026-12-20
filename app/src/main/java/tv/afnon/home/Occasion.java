package tv.afnon.home;

import android.icu.util.IslamicCalendar;

/**
 * The days Afnon celebrates on Home, by the Hijri date it shows: from the Maghrib before, with the Hijri adjustment in
 * Settings, so they follow the local moon sighting. Each has its own colours (tokens.json color.occasion), view
 * through the window and greeting.
 */
enum Occasion {
    RAMADAN, LAST_TEN, EID_FITR, EID_ADHA, NEW_YEAR, MAWLID;

    /** Settings → Display → Occasions: every one, all but the Mawlid (Muslims differ on marking it), or none. */
    static final String ALL = "all", NO_MAWLID = "no_mawlid", OFF = "off";

    /** The occasion now, or null. */
    static Occasion of(PrayerDay day, String choice) {
        if (OFF.equals(choice)) return null;
        int d = day.hijriDay;
        switch (day.hijriMonth) {
            case IslamicCalendar.RAMADAN:
                // The last ten are nights: from the eve of the 21st, Maghrib to Fajr.
                return d >= 21 && day.dark ? LAST_TEN : RAMADAN;
            case IslamicCalendar.SHAWWAL:
                return d <= 3 ? EID_FITR : null;
            case IslamicCalendar.DHU_AL_HIJJAH:
                return d >= 10 && d <= 13 ? EID_ADHA : null;   // the Eid and the days of Tashriq
            case IslamicCalendar.MUHARRAM:
                return d == 1 ? NEW_YEAR : null;
            case IslamicCalendar.RABI_1:
                return d == 12 && !NO_MAWLID.equals(choice) ? MAWLID : null;
            default:
                return null;
        }
    }

    /** The ones that open with a full-screen greeting, once ({@link Greeting}). */
    boolean greets() {
        return this == RAMADAN || this == EID_FITR || this == EID_ADHA;
    }

    /**
     * The fast worth a quiet line on Home: Arafah (9 Dhu al-Hijjah) or Ashura (10 Muharram), from the Maghrib before
     * until its own; 0 for none.
     */
    static int fast(PrayerDay day, String choice) {
        if (OFF.equals(choice)) return 0;
        if (day.hijriMonth == IslamicCalendar.DHU_AL_HIJJAH && day.hijriDay == 9) return ARAFAH;
        if (day.hijriMonth == IslamicCalendar.MUHARRAM && day.hijriDay == 10) return ASHURA;
        return 0;
    }

    static final int ARAFAH = 1, ASHURA = 2;
}
