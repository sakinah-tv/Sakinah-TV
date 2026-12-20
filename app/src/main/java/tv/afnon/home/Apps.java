package tv.afnon.home;

import android.content.ActivityNotFoundException;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.pm.PackageManager;
import android.content.pm.ResolveInfo;
import android.graphics.PorterDuff;
import android.graphics.drawable.Drawable;
import android.text.TextUtils;
import android.widget.ImageView;

import java.text.Collator;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;

/** The apps Afnon shows: which exist, their names and icons, launching, and their order. */
final class Apps {
    private Apps() {}

    static final int FAVOURITE_SLOTS = 4;

    private static final String[] DEFAULT_FAVOURITES = {
        "com.google.android.youtube.tv", "net.mbc.shahidTV", "dev.ctv.tv", "com.tcl.browser"};
    /** Until apps have been opened, Home starts with the favourites, then these, then the rest by name. */
    static final String[] MORE_FIRST = {
        "com.google.android.youtube.tvmusic", "com.android.vending", "com.tcl.ui_mediaCenter",
        "com.alphainventor.filemanager", "com.sami.salaty_tv"};
    /**
     * Never listed: this launcher (by its own package), a previous one, the TV's own input/Live TV plumbing, and TCL's remote pairing
     * service, whose launcher entry is only a test screen ("TCL_BT_RCU_Service").
     */
    private static final Set<String> HIDDEN = new HashSet<>(Arrays.asList(
        "com.gathin.tvhome", "com.tcl.suspension", "com.tcl.tv", "com.tcl.tcl_bt_rcu_service"));

    private static final Map<String, String> AR_NAMES = new HashMap<>();
    private static final Map<String, String> EN_NAMES = new HashMap<>();
    static {
        AR_NAMES.put("com.google.android.youtube.tv", "يوتيوب");
        AR_NAMES.put("net.mbc.shahidTV", "شاهد");
        AR_NAMES.put("com.google.android.youtube.tvmusic", "يوتيوب ميوزك");
        AR_NAMES.put("com.android.vending", "متجر Play");
        AR_NAMES.put("com.tcl.ui_mediaCenter", "مشغل الوسائط");
        AR_NAMES.put("com.sami.salaty_tv", "صلاتي");
        AR_NAMES.put("com.android.tv.settings", "الإعدادات");
        AR_NAMES.put("com.google.android.play.games", "ألعاب Google Play");
        EN_NAMES.put("com.google.android.youtube.tv", "YouTube");
        EN_NAMES.put("net.mbc.shahidTV", "Shahid");
        EN_NAMES.put("com.android.vending", "Play Store");
    }

    private static List<String> cached;
    private static long cachedAt;
    /** Names asked from the package manager, which is slow; by package. */
    private static final Map<String, String> labels = new java.util.concurrent.ConcurrentHashMap<>();

    /** Drops the cached app list and names, after an install or uninstall or a change of the TV's language. */
    static synchronized void forget() {
        cached = null;
        labels.clear();
    }

    /**
     * Every app that has a TV or a phone-style launcher entry, one per package, not hidden. Cached for two
     * seconds: one screen build asks several times, and each query is slow on this TV.
     *
     * A phone-style entry alone does not count for a preinstalled, never-updated system app, unless Afnon knows it
     * by name or it is a saved favourite: on a Xiaomi MiTV-MOOQ0 those are Clock, MediaTek's Netflix watcher and a
     * vendor disclaimer screen, which showed up on Home as "com.mediatek.tv.serv…". Sideloaded phone apps still count.
     */
    static synchronized List<String> installed(Context c) {
        long now = android.os.SystemClock.uptimeMillis();
        if (cached != null && now - cachedAt < 2000) return new ArrayList<>(cached);
        PackageManager pm = c.getPackageManager();
        Set<String> found = new LinkedHashSet<>();
        Set<String> known = null;
        for (ResolveInfo r : pm.queryIntentActivities(
                new Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LEANBACK_LAUNCHER), 0)) {
            String p = r.activityInfo.packageName;
            if (!HIDDEN.contains(p) && !p.equals(c.getPackageName())) found.add(p);
        }
        for (ResolveInfo r : pm.queryIntentActivities(new Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LAUNCHER), 0)) {
            String p = r.activityInfo.packageName;
            if (HIDDEN.contains(p) || p.equals(c.getPackageName()) || found.contains(p)) continue;
            int flags = r.activityInfo.applicationInfo.flags;
            boolean stock = (flags & android.content.pm.ApplicationInfo.FLAG_SYSTEM) != 0
                && (flags & android.content.pm.ApplicationInfo.FLAG_UPDATED_SYSTEM_APP) == 0;
            if (stock) {
                if (known == null) known = known(c);
                if (!known.contains(p)) continue;
            }
            found.add(p);
        }
        cached = new ArrayList<>(found);
        cachedAt = now;
        return new ArrayList<>(cached);
    }

    /** Packages Afnon names, suggests or was told to keep on Home: always listed when installed. */
    private static Set<String> known(Context c) {
        Set<String> out = new HashSet<>(Arrays.asList(DEFAULT_FAVOURITES));
        out.addAll(Arrays.asList(MORE_FIRST));
        out.addAll(AR_NAMES.keySet());
        out.addAll(EN_NAMES.keySet());
        out.addAll(favourites(c));
        return out;
    }

    /**
     * The most used first ({@link Usage}). Apps never opened, and ties, go by the saved favourites, then
     * {@link #MORE_FIRST}, then by name in the screen's language: the order a new TV starts with.
     */
    static List<String> sorted(Context c, Text t) {
        List<String> out = installed(c);
        Map<String, Double> scores = Usage.scores(c);
        List<String> first = favourites(c);
        first.addAll(Arrays.asList(MORE_FIRST));
        Collator col = Collator.getInstance(t.ar ? new Locale("ar") : Locale.ENGLISH);
        out.sort((a, b) -> {
            int by = Double.compare(scores.getOrDefault(b, 0d), scores.getOrDefault(a, 0d));
            if (by != 0) return by;
            int ia = first.indexOf(a), ib = first.indexOf(b);
            if (ia != ib) return ia < 0 ? 1 : ib < 0 ? -1 : Integer.compare(ia, ib);
            return col.compare(name(c, t, a), name(c, t, b));
        });
        return out;
    }

    // ---------------------------------------------------------------- favourites

    private static SharedPreferences prefs(Context c) {
        return c.getSharedPreferences("afnon", Context.MODE_PRIVATE);
    }

    /** At most {@link #FAVOURITE_SLOTS}, in Home order. Uninstalled ones are kept, so a reinstall brings them back. */
    static List<String> favourites(Context c) {
        String s = prefs(c).getString("favourites", null);
        if (s == null) return new ArrayList<>(Arrays.asList(DEFAULT_FAVOURITES));
        List<String> out = new ArrayList<>();
        for (String p : s.split(",")) if (!p.isEmpty()) out.add(p);
        return out;
    }

    /**
     * The four the phone installer shows as favourites ({@link SetupProvider}): the saved ones that are installed,
     * topped up from the rest. Home only starts with them; from then on it goes by use ({@link #sorted}).
     */
    static List<String> slots(Context c, Text t) {
        List<String> installed = installed(c);
        List<String> out = new ArrayList<>();
        for (String p : favourites(c)) if (installed.contains(p) && out.size() < FAVOURITE_SLOTS) out.add(p);
        for (String p : sorted(c, t)) if (out.size() < FAVOURITE_SLOTS && !out.contains(p)) out.add(p);
        return out;
    }

    static void saveFavourites(Context c, List<String> favs) {
        prefs(c).edit().putString("favourites", TextUtils.join(",", favs)).apply();
    }

    // ---------------------------------------------------------------- one app

    static String name(Context c, Text t, String pkg) {
        if (t.ar && AR_NAMES.containsKey(pkg)) return AR_NAMES.get(pkg);
        if (EN_NAMES.containsKey(pkg)) return EN_NAMES.get(pkg);
        String known = labels.get(pkg);
        if (known != null) return known;
        try {
            PackageManager pm = c.getPackageManager();
            String label = pm.getApplicationLabel(pm.getApplicationInfo(pkg, 0)).toString();
            labels.put(pkg, label);
            return label;
        } catch (PackageManager.NameNotFoundException e) {
            return pkg;
        }
    }

    /**
     * For each app, what tells it from another with the same name: "From the TV's maker" or the end of its package; empty
     * for a name that is its alone.
     */
    static List<String> twins(Context c, Text t, List<String> pkgs, List<String> names) {
        List<String> out = new ArrayList<>();
        for (int i = 0; i < pkgs.size(); i++) {
            boolean twin = false;
            for (int k = 0; k < names.size(); k++) twin |= k != i && names.get(k).equalsIgnoreCase(names.get(i));
            if (!twin) {
                out.add("");
                continue;
            }
            boolean stock = false;
            try {
                stock = (c.getPackageManager().getApplicationInfo(pkgs.get(i), 0).flags & android.content.pm.ApplicationInfo.FLAG_SYSTEM) != 0;
            } catch (PackageManager.NameNotFoundException ignored) {
                // Going as it is being listed.
            }
            out.add(stock ? t.appOfTv() : pkgs.get(i));
        }
        // Two of them from the TV: their packages after all.
        for (int i = 0; i < out.size(); i++) for (int k = 0; k < i; k++) {
            if (!out.get(i).isEmpty() && out.get(i).equals(out.get(k)) && names.get(i).equalsIgnoreCase(names.get(k))) {
                out.set(i, pkgs.get(i));
                out.set(k, pkgs.get(k));
            }
        }
        return out;
    }

    static Drawable icon(Context c, String pkg) {
        if (pkg == null) return null;
        try {
            return c.getPackageManager().getApplicationIcon(pkg);
        } catch (PackageManager.NameNotFoundException e) {
            return null;
        }
    }

    /**
     * Shows an app's icon. In night mode it is multiplied by color.app-icon-tint: one colour filter on the
     * drawable (ImageView mutates it first, so the icon elsewhere is untouched), dimmer and a little warm, so a
     * bright logo doesn't glare. No extra view or layer. By day there is no filter.
     */
    static void showIcon(ImageView v, Drawable d) {
        if (d == null) return;
        v.setImageDrawable(d);
        if (Tokens.night) v.setColorFilter(Tokens.APP_ICON_TINT, PorterDuff.Mode.MULTIPLY);
    }

    /** The app's TV launch intent, or its phone one, or null if it isn't installed. */
    static Intent launchIntent(Context c, String pkg) {
        PackageManager pm = c.getPackageManager();
        Intent i = pm.getLeanbackLaunchIntentForPackage(pkg);
        return i != null ? i : pm.getLaunchIntentForPackage(pkg);
    }

    /** Opens the app's TV entry, or its phone-style one; back at its main screen, not wherever it was left. */
    static void launch(Context c, String pkg) {
        Intent i = launchIntent(c, pkg);
        if (i == null) return;
        try {
            c.startActivity(i.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_RESET_TASK_IF_NEEDED));
            if (Radio.on() && !pkg.equals(c.getPackageName())) Radio.stop();
            Usage.opened(c, pkg);
        } catch (ActivityNotFoundException | SecurityException ignored) {
            // The app went away or refuses outside launches; stay where we are.
        }
    }

    static boolean isLatin(String s) {
        for (int i = 0; i < s.length(); i++) if (Character.UnicodeBlock.of(s.charAt(i)) == Character.UnicodeBlock.ARABIC) return false;
        return true;
    }
}
