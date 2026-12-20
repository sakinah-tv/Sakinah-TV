package tv.afnon.home;

import android.graphics.Color;

import java.util.Date;

/**
 * The colours of the moment for Home, All apps and Prayer day: the hour's (Fajr, day, Asr, Maghrib, Isha), mixed with
 * the occasion's when there is one, and dimmed in night mode. From tokens.json color.sky and color.occasion.
 */
final class Sky {
    /** The sky in the window, top to horizon; and the page behind the cards, top to bottom. */
    final int[] window = new int[4], page = new int[3];
    /** The four colours that fill the dome's stars on an occasion; null on ordinary days, when it is plain. */
    final int[] inlay;
    final int sun, ground, light, shade;
    /** FAJR to ISHA: how much of their own colours the country views keep (Views). */
    final int hour;
    final Occasion occasion;
    /** The same for the same colours: what is drawn from them is drawn again only when it changes. */
    final String key;

    private Sky(int[] c, int hour, Occasion occasion, String key) {
        this.hour = hour;
        System.arraycopy(c, 0, window, 0, 4);
        sun = c[4];
        ground = c[5];
        System.arraycopy(c, 6, page, 0, 3);
        light = c[9];
        shade = c[10];
        inlay = c.length > 11 ? new int[] {c[11], c[12], c[13], c[14]} : null;
        this.occasion = occasion;
        this.key = key;
    }

    static final int FAJR = 0, DAY = 1, ASR = 2, MAGHRIB = 3, ISHA = 4;

    static Sky at(PrayerDay day, Date now, Occasion occasion) {
        int hour = day.nextIndex == PrayerDay.FAJR ? ISHA
            : now.before(day.times[PrayerDay.SUNRISE]) ? FAJR
            : now.before(day.times[PrayerDay.ASR]) ? DAY
            : now.before(day.times[PrayerDay.MAGHRIB]) ? ASR
            : now.before(day.times[PrayerDay.ISHA]) ? MAGHRIB : ISHA;
        int[] c = hour(hour);
        if (occasion != null) {
            // An occasion keeps its colours all day, lighter or darker with the hour outside its own.
            int[] o = occasion(occasion);
            if (hour != home(occasion)) {
                for (int i = 0; i < c.length; i++) o[i] = mix(o[i], c[i], i < 6 ? 0.5f : 0.3f);
            }
            c = o;
        }
        if (Tokens.night) for (int i = 0; i < c.length; i++) c[i] = dim(c[i]);
        return new Sky(c, hour, occasion, hour + "/" + occasion + "/" + Tokens.night);
    }

    /** The hour an occasion's colours were chosen for. */
    private static int home(Occasion o) {
        switch (o) {
            case RAMADAN: return ASR;
            case EID_FITR: case EID_ADHA: return DAY;
            case NEW_YEAR: return MAGHRIB;
            case MAWLID: return MAGHRIB;
            default: return ISHA;
        }
    }

    private static int[] hour(int h) {
        switch (h) {
            case FAJR: return new int[] {Tokens.SKY_FAJR_TOP, Tokens.SKY_FAJR_UPPER, Tokens.SKY_FAJR_LOWER, Tokens.SKY_FAJR_HORIZON,
                Tokens.SKY_FAJR_SUN, Tokens.SKY_FAJR_GROUND, Tokens.SKY_FAJR_PAGE_TOP, Tokens.SKY_FAJR_PAGE_MIDDLE,
                Tokens.SKY_FAJR_PAGE_END, Tokens.SKY_FAJR_LIGHT, Tokens.SKY_FAJR_SHADE};
            case DAY: return new int[] {Tokens.SKY_DAY_TOP, Tokens.SKY_DAY_UPPER, Tokens.SKY_DAY_LOWER, Tokens.SKY_DAY_HORIZON,
                Tokens.SKY_DAY_SUN, Tokens.SKY_DAY_GROUND, Tokens.SKY_DAY_PAGE_TOP, Tokens.SKY_DAY_PAGE_MIDDLE,
                Tokens.SKY_DAY_PAGE_END, Tokens.SKY_DAY_LIGHT, Tokens.SKY_DAY_SHADE};
            case ASR: return new int[] {Tokens.SKY_ASR_TOP, Tokens.SKY_ASR_UPPER, Tokens.SKY_ASR_LOWER, Tokens.SKY_ASR_HORIZON,
                Tokens.SKY_ASR_SUN, Tokens.SKY_ASR_GROUND, Tokens.SKY_ASR_PAGE_TOP, Tokens.SKY_ASR_PAGE_MIDDLE,
                Tokens.SKY_ASR_PAGE_END, Tokens.SKY_ASR_LIGHT, Tokens.SKY_ASR_SHADE};
            case MAGHRIB: return new int[] {Tokens.SKY_MAGHRIB_TOP, Tokens.SKY_MAGHRIB_UPPER, Tokens.SKY_MAGHRIB_LOWER,
                Tokens.SKY_MAGHRIB_HORIZON, Tokens.SKY_MAGHRIB_SUN, Tokens.SKY_MAGHRIB_GROUND, Tokens.SKY_MAGHRIB_PAGE_TOP,
                Tokens.SKY_MAGHRIB_PAGE_MIDDLE, Tokens.SKY_MAGHRIB_PAGE_END, Tokens.SKY_MAGHRIB_LIGHT, Tokens.SKY_MAGHRIB_SHADE};
            default: return new int[] {Tokens.SKY_ISHA_TOP, Tokens.SKY_ISHA_UPPER, Tokens.SKY_ISHA_LOWER, Tokens.SKY_ISHA_HORIZON,
                Tokens.SKY_ISHA_SUN, Tokens.SKY_ISHA_GROUND, Tokens.SKY_ISHA_PAGE_TOP, Tokens.SKY_ISHA_PAGE_MIDDLE,
                Tokens.SKY_ISHA_PAGE_END, Tokens.SKY_ISHA_LIGHT, Tokens.SKY_ISHA_SHADE};
        }
    }

    private static int[] occasion(Occasion o) {
        switch (o) {
            case RAMADAN: return new int[] {Tokens.OCCASION_RAMADAN_TOP, Tokens.OCCASION_RAMADAN_UPPER, Tokens.OCCASION_RAMADAN_LOWER,
                Tokens.OCCASION_RAMADAN_HORIZON, Tokens.OCCASION_RAMADAN_SUN, Tokens.OCCASION_RAMADAN_GROUND,
                Tokens.OCCASION_RAMADAN_PAGE_TOP, Tokens.OCCASION_RAMADAN_PAGE_MIDDLE, Tokens.OCCASION_RAMADAN_PAGE_END,
                Tokens.OCCASION_RAMADAN_LIGHT, Tokens.OCCASION_RAMADAN_SHADE, Tokens.OCCASION_RAMADAN_INLAY_1,
                Tokens.OCCASION_RAMADAN_INLAY_2, Tokens.OCCASION_RAMADAN_INLAY_3, Tokens.OCCASION_RAMADAN_INLAY_4};
            case LAST_TEN: return new int[] {Tokens.OCCASION_LAST_TEN_TOP, Tokens.OCCASION_LAST_TEN_UPPER,
                Tokens.OCCASION_LAST_TEN_LOWER, Tokens.OCCASION_LAST_TEN_HORIZON, Tokens.OCCASION_LAST_TEN_SUN,
                Tokens.OCCASION_LAST_TEN_GROUND, Tokens.OCCASION_LAST_TEN_PAGE_TOP, Tokens.OCCASION_LAST_TEN_PAGE_MIDDLE,
                Tokens.OCCASION_LAST_TEN_PAGE_END, Tokens.OCCASION_LAST_TEN_LIGHT, Tokens.OCCASION_LAST_TEN_SHADE,
                Tokens.OCCASION_LAST_TEN_INLAY_1, Tokens.OCCASION_LAST_TEN_INLAY_2, Tokens.OCCASION_LAST_TEN_INLAY_3,
                Tokens.OCCASION_LAST_TEN_INLAY_4};
            case EID_FITR: return new int[] {Tokens.OCCASION_EID_FITR_TOP, Tokens.OCCASION_EID_FITR_UPPER,
                Tokens.OCCASION_EID_FITR_LOWER, Tokens.OCCASION_EID_FITR_HORIZON, Tokens.OCCASION_EID_FITR_SUN,
                Tokens.OCCASION_EID_FITR_GROUND, Tokens.OCCASION_EID_FITR_PAGE_TOP, Tokens.OCCASION_EID_FITR_PAGE_MIDDLE,
                Tokens.OCCASION_EID_FITR_PAGE_END, Tokens.OCCASION_EID_FITR_LIGHT, Tokens.OCCASION_EID_FITR_SHADE,
                Tokens.OCCASION_EID_FITR_INLAY_1, Tokens.OCCASION_EID_FITR_INLAY_2, Tokens.OCCASION_EID_FITR_INLAY_3,
                Tokens.OCCASION_EID_FITR_INLAY_4};
            case EID_ADHA: return new int[] {Tokens.OCCASION_EID_ADHA_TOP, Tokens.OCCASION_EID_ADHA_UPPER,
                Tokens.OCCASION_EID_ADHA_LOWER, Tokens.OCCASION_EID_ADHA_HORIZON, Tokens.OCCASION_EID_ADHA_SUN,
                Tokens.OCCASION_EID_ADHA_GROUND, Tokens.OCCASION_EID_ADHA_PAGE_TOP, Tokens.OCCASION_EID_ADHA_PAGE_MIDDLE,
                Tokens.OCCASION_EID_ADHA_PAGE_END, Tokens.OCCASION_EID_ADHA_LIGHT, Tokens.OCCASION_EID_ADHA_SHADE,
                Tokens.OCCASION_EID_ADHA_INLAY_1, Tokens.OCCASION_EID_ADHA_INLAY_2, Tokens.OCCASION_EID_ADHA_INLAY_3,
                Tokens.OCCASION_EID_ADHA_INLAY_4};
            case NEW_YEAR: return new int[] {Tokens.OCCASION_NEW_YEAR_TOP, Tokens.OCCASION_NEW_YEAR_UPPER,
                Tokens.OCCASION_NEW_YEAR_LOWER, Tokens.OCCASION_NEW_YEAR_HORIZON, Tokens.OCCASION_NEW_YEAR_SUN,
                Tokens.OCCASION_NEW_YEAR_GROUND, Tokens.OCCASION_NEW_YEAR_PAGE_TOP, Tokens.OCCASION_NEW_YEAR_PAGE_MIDDLE,
                Tokens.OCCASION_NEW_YEAR_PAGE_END, Tokens.OCCASION_NEW_YEAR_LIGHT, Tokens.OCCASION_NEW_YEAR_SHADE,
                Tokens.OCCASION_NEW_YEAR_INLAY_1, Tokens.OCCASION_NEW_YEAR_INLAY_2, Tokens.OCCASION_NEW_YEAR_INLAY_3,
                Tokens.OCCASION_NEW_YEAR_INLAY_4};
            default: return new int[] {Tokens.OCCASION_MAWLID_TOP, Tokens.OCCASION_MAWLID_UPPER, Tokens.OCCASION_MAWLID_LOWER,
                Tokens.OCCASION_MAWLID_HORIZON, Tokens.OCCASION_MAWLID_SUN, Tokens.OCCASION_MAWLID_GROUND,
                Tokens.OCCASION_MAWLID_PAGE_TOP, Tokens.OCCASION_MAWLID_PAGE_MIDDLE, Tokens.OCCASION_MAWLID_PAGE_END,
                Tokens.OCCASION_MAWLID_LIGHT, Tokens.OCCASION_MAWLID_SHADE, Tokens.OCCASION_MAWLID_INLAY_1,
                Tokens.OCCASION_MAWLID_INLAY_2, Tokens.OCCASION_MAWLID_INLAY_3, Tokens.OCCASION_MAWLID_INLAY_4};
        }
    }

    /** The occasion has a place of its own in the window; on every other day it shows a country. */
    boolean placed() { return occasion == Occasion.EID_ADHA || occasion == Occasion.MAWLID || occasion == Occasion.NEW_YEAR; }

    // ---------------------------------------------------------------- surfaces

    /** A card on the page, as an opaque colour for panels and rows of their own; raised is one step lighter. */
    int card() { return mix(page[1], shade, 0.72f); }
    int raised() { return mix(card(), light, 0.12f); }
    /** Secondary words on the page and its cards: plaster sunk a little into the hour, where lapis has mist-400. */
    int quiet() { return mix(card(), Tokens.PLASTER_100, 0.76f); }
    /** The key hints, straight on the page, which is lighter at its foot than any card. */
    int hint() { return mix(page[2], Tokens.PLASTER_100, 0.86f); }
    /** Hairline round a card. */
    int line() { return alpha(light, 0.24f); }

    // ---------------------------------------------------------------- colours

    static int mix(int a, int b, float t) {
        return Color.rgb(Math.round(Color.red(a) + (Color.red(b) - Color.red(a)) * t),
            Math.round(Color.green(a) + (Color.green(b) - Color.green(a)) * t),
            Math.round(Color.blue(a) + (Color.blue(b) - Color.blue(a)) * t));
    }

    static int alpha(int c, float a) {
        return (c & 0xFFFFFF) | Math.round(a * 255) << 24;
    }

    /** Night mode: most of the way to its near-black ground, so the scene is still there at about a third of the light. */
    static int dim(int c) {
        return mix(Tokens.LAPIS_900, c, 0.34f);
    }
}
