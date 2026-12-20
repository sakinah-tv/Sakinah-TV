package tv.afnon.home;

import android.content.Context;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.List;

/**
 * The morning and evening adhkar (assets/adhkar.txt): their words, when they are due, and how far today's reading got.
 * The morning's are offered from Fajr to Dhuhr, the evening's from Asr to Isha (pref adhkar turns the offer off).
 */
final class Adhkar {
    private Adhkar() {}

    static final int NONE = -1, MORNING = 0, EVENING = 1;

    static final class Dhikr {
        final String arabic, english, spanish, french, sourceAr, sourceEn;
        final int times;

        private Dhikr(String[] head, String arabic, String english, String spanish, String french) {
            times = Integer.parseInt(head[0].substring(head[0].lastIndexOf(' ') + 1));
            sourceAr = head[1];
            sourceEn = head[2];
            this.arabic = arabic.replace("\\n", "\n");
            this.english = english;
            this.spanish = spanish;
            this.french = french;
        }
    }

    static List<Dhikr> read(Context c, int which) {
        List<Dhikr> list = new ArrayList<>();
        String other = which == MORNING ? "@ pm" : "@ am";
        try (BufferedReader in = new BufferedReader(new InputStreamReader(c.getAssets().open("adhkar.txt"), StandardCharsets.UTF_8))) {
            for (String line; (line = in.readLine()) != null; ) {
                if (!line.startsWith("@ ")) continue;
                String arabic = in.readLine(), english = in.readLine(), spanish = in.readLine(), french = in.readLine();
                if (!line.startsWith(other)) list.add(new Dhikr(line.split("\\|"), arabic, english, spanish, french));
            }
        } catch (IOException e) {
            throw new IllegalStateException("adhkar.txt", e);   // it is inside the app
        }
        return list;
    }

    /** Whose time it is, whether or not they were read; NONE around noon and at night. */
    static int time(PrayerDay day, Date now) {
        // After Isha the Fajr slot is tomorrow's, so the first test fails then, as it should.
        if (!now.before(day.times[PrayerDay.FAJR]) && now.before(day.times[PrayerDay.DHUHR])) return MORNING;
        if (!now.before(day.times[PrayerDay.ASR]) && now.before(day.times[PrayerDay.ISHA])) return EVENING;
        return NONE;
    }

    /** What Home offers: the adhkar of this hour, until they are finished. */
    static int due(Context c, PrayerDay day, Date now) {
        int which = time(day, now);
        return which != NONE && Prefs.adhkar(c) && place(c, which, now) != DONE ? which : NONE;
    }

    static final int DONE = -1;

    /** Prefs adhkar_at0 and adhkar_at1: "2026354:3" is the fourth one on that day; another day starts again. */
    static int place(Context c, int which, Date now) {
        String at = Prefs.of(c).getString("adhkar_at" + which, "");
        return at.startsWith(dayOf(now) + ":") ? Integer.parseInt(at.substring(at.indexOf(':') + 1)) : 0;
    }

    static void keepPlace(Context c, int which, Date now, int at) {
        Prefs.of(c).edit().putString("adhkar_at" + which, dayOf(now) + ":" + at).apply();
    }

    static String dayOf(Date now) {
        Calendar k = Calendar.getInstance();
        k.setTime(now);
        return "" + (k.get(Calendar.YEAR) * 1000 + k.get(Calendar.DAY_OF_YEAR));
    }
}
