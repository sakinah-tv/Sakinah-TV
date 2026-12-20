package tv.afnon.home;

import android.content.Context;

import java.util.Calendar;
import java.util.Date;

/**
 * When the reminder and the call to prayer are due. The remote buttons service checks every few seconds and
 * shows them; Home shows its own reminder card while it is in front, and the screensaver steps aside for the call.
 */
final class Reminders {
    private Reminders() {}

    /** How long after a prayer time the call screen may still open (the check runs every 15 s). */
    static final long CALL_WINDOW_MS = 120_000;

    /** Set by Home while it is in front: the reminder becomes Home's own card instead of the banner. */
    interface HomeCard {
        void showReminder();
    }

    static HomeCard home;

    /** The prayer whose time began within the last two minutes and has the whole adhan; -1 if none. */
    static int dueCall(Context c, PrayerDay day, Date now) {
        return due(c, day, now, Prefs.FULL);
    }

    /** The prayer whose time began within the last two minutes and only says «حان الآن موعد صلاة …»; -1 if none. */
    static int dueAnnounce(Context c, PrayerDay day, Date now) {
        return Prefs.silenceAll(c) ? -1 : due(c, day, now, Prefs.SPOKEN);
    }

    private static int due(Context c, PrayerDay day, Date now, int sound) {
        if (!Prefs.cityConfirmed(c)) return -1;
        for (int i = 0; i < 6; i++) {
            if (i == PrayerDay.SUNRISE) continue;
            long since = now.getTime() - day.times[i].getTime();
            if (since >= 0 && since < CALL_WINDOW_MS && Prefs.sound(c, i) == sound) return i;
        }
        return -1;
    }

    /** Whether «اقترب موعد صلاة …» is said with the reminder. */
    static boolean speaks(Context c) {
        return Prefs.remindVoice(c) && !Prefs.silenceAll(c);
    }

    /** The next thing to be heard: which prayer's, when, and what. */
    static final class Sound {
        /** One more than {@link Prefs}' sounds: the spoken reminder before a prayer. */
        static final int REMINDER = 3;
        final int prayer, kind;
        final Date at;
        final boolean friday;

        private Sound(int prayer, int kind, Date at, boolean friday) {
            this.prayer = prayer;
            this.kind = kind;
            this.at = at;
            this.friday = friday;
        }
    }

    /** What will be heard next, today or tomorrow; null when nothing will (all silenced, or no city yet). */
    static Sound next(Context c, Date now) {
        if (Prefs.silenceAll(c) || !Prefs.cityConfirmed(c)) return null;
        Calendar midnight = Calendar.getInstance();
        midnight.setTime(now);
        for (int d = 0; d < 2; d++) {
            // The second round is tomorrow from its first second: its times, none of them past.
            Date from = d == 0 ? now : midnight.getTime();
            PrayerDay day = new PrayerDay(c, from);
            for (int i = 0; i < 6; i++) {
                if (i == PrayerDay.SUNRISE || (d == 0 && i == PrayerDay.FAJR && day.times[i].after(day.times[PrayerDay.ISHA]))) continue;
                int minutes = Prefs.remindMinutes(c);
                Date reminder = new Date(day.times[i].getTime() - minutes * 60_000L);
                if (minutes > 0 && Prefs.remindVoice(c) && reminder.after(now)) return new Sound(i, Sound.REMINDER, reminder, day.friday);
                int sound = Prefs.sound(c, i);
                if (sound != Prefs.SILENT && day.times[i].after(now)) return new Sound(i, sound, day.times[i], day.friday);
            }
            midnight.add(Calendar.DAY_OF_MONTH, 1);
            midnight.set(Calendar.HOUR_OF_DAY, 0);
            midnight.set(Calendar.MINUTE, 0);
            midnight.set(Calendar.SECOND, 0);
            midnight.set(Calendar.MILLISECOND, 0);
        }
        return null;
    }

    /** Whether the next prayer is inside the reminder window (Settings: 5 to 30 minutes before, or off). */
    static boolean dueReminder(Context c, PrayerDay day, Date now) {
        int minutes = Prefs.remindMinutes(c);
        if (minutes <= 0 || !Prefs.cityConfirmed(c)) return false;
        long left = Screen.secondsUntil(day.nextTime, now);
        return left > 0 && left <= minutes * 60L;
    }
}
