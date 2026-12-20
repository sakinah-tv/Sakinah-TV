package tv.afnon.home;

import android.content.Context;
import android.content.SharedPreferences;
import android.os.SystemClock;
import android.view.accessibility.AccessibilityEvent;

/**
 * How often each app is opened, for the order of the apps on Home and in All apps. Each open adds 1 to the app's
 * score and scores halve every two weeks, so the order follows habits slowly rather than the last app opened. Kept
 * only on this TV (SharedPreferences "usage"); nothing sends it anywhere.
 *
 * Opens are seen through the window events the remote buttons service already gets, so an app opened with its own
 * button on the remote, or from another app, counts too. {@link Apps#launch} also counts, for when that service is
 * off; the two see the same open, so one app counts once a minute at most.
 */
final class Usage {
    private Usage() {}

    private static final double HALF_LIFE_MS = 14 * 24 * 3600_000d;
    private static final long ONCE_MS = 60_000;

    /** The last app counted, and when (elapsedRealtime). */
    private static String last;
    private static long lastAt;
    /** The app in front, so its later screens don't count as opening it again; null on Home. */
    private static String front;

    private static SharedPreferences prefs(Context c) {
        return c.getSharedPreferences("usage", Context.MODE_PRIVATE);
    }

    /** An app was opened. Main thread. */
    static void opened(Context c, String pkg) {
        long up = SystemClock.elapsedRealtime();
        if (pkg.equals(last) && up - lastAt < ONCE_MS) return;
        last = pkg;
        lastAt = up;
        SharedPreferences p = prefs(c);
        long now = System.currentTimeMillis();
        p.edit().putString(pkg, (score(p, pkg, now) + 1) + ":" + now).apply();
    }

    /** RemoteKeys, for every window that comes up: counts an app when one of its screens follows something else. */
    static void onWindowChanged(Context c, AccessibilityEvent e) {
        if (e.getEventType() != AccessibilityEvent.TYPE_WINDOW_STATE_CHANGED) return;
        if (e.getPackageName() == null || e.getClassName() == null) return;
        String pkg = e.getPackageName().toString(), cls = e.getClassName().toString();
        if (pkg.equals(front)) return;
        if (pkg.equals(c.getPackageName())) {
            // Afnon's other screens (the call, Settings) leave the app underneath where it was.
            if (cls.equals(MainActivity.class.getName())) front = null;
            return;
        }
        // Toasts, volume bars, keyboards and system panels are not apps being opened.
        if (!Redirects.isActivity(c, pkg, cls) || Apps.launchIntent(c, pkg) == null) return;
        front = pkg;
        opened(c, pkg);
    }

    /** Every app's score now; an app never opened is missing. */
    static java.util.Map<String, Double> scores(Context c) {
        SharedPreferences p = prefs(c);
        long now = System.currentTimeMillis();
        java.util.Map<String, Double> out = new java.util.HashMap<>();
        for (String pkg : p.getAll().keySet()) out.put(pkg, score(p, pkg, now));
        return out;
    }

    private static double score(SharedPreferences p, String pkg, long now) {
        String s = p.getString(pkg, null);
        if (s == null) return 0;
        int colon = s.indexOf(':');
        try {
            double score = Double.parseDouble(s.substring(0, colon));
            // A TV's clock can be behind until it finds the network: never grow a score for that.
            long age = Math.max(0, now - Long.parseLong(s.substring(colon + 1)));
            return score * Math.pow(0.5, age / HALF_LIFE_MS);
        } catch (RuntimeException e) {
            return 0;
        }
    }
}
