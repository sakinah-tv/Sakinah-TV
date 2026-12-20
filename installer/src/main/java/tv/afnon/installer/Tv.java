package tv.afnon.installer;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.io.IOException;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;


/**
 * What the installer asks of the TV once connected: Afnon's setup provider (its cities, apps and buttons, so the
 * installer keeps no copies), and packages for the cleanup and its undo file.
 * Worker thread only.
 */
final class Tv {
    private static final String SETUP = "content://tv.sakinah.home.setup/";
    /** What the cleanup turned off, one package a line, kept on the TV so any phone can undo it. */
    static final String CLEANED = "/data/local/tmp/afnon-cleaned.txt";

    private final Adb adb;

    Tv(Adb adb) {
        this.adb = adb;
    }

    // Afnon

    /** Installed Afnon's version name ("0.5"), or null if it isn't installed. */
    String afnonVersion() throws IOException, InterruptedException {
        Matcher m = Pattern.compile("versionName=(\\S+)")
                .matcher(adb.shell("dumpsys package " + Setup.PACKAGE + " | grep -m1 versionName").out);
        return m.find() ? m.group(1) : null;
    }

    /** The TV's maker and model, as it names itself ("TCL 55P7K"). */
    String name() throws IOException, InterruptedException {
        return adb.shell("echo $(getprop ro.product.manufacturer) $(getprop ro.product.model)").out.trim();
    }

    /**
     * The original Afnon (and its trial build) if it is on: it would call every prayer a second time, and both write
     * the same remote-button table.
     */
    List<String> afnons() throws IOException, InterruptedException {
        List<String> on = new ArrayList<>();
        for (String line : adb.shell("pm list packages -e tv.afnon.home").out.split("\n"))
            if (line.trim().matches("package:tv\\.afnon\\.home[.\\w]*")) on.add(line.trim().substring(8));
        return on;
    }

    /**
     * Off, not uninstalled: the TV's own app settings turn it back on, with what was set in it. Only once Sakinah TV has
     * taken over the remote's buttons, a second or two after its service starts: on a TCL, a button that still opens
     * an app that is off restarts the TV's whole interface. False when one had to stay on.
     */
    boolean turnOff(List<String> packages) throws IOException, InterruptedException {
        boolean all = true;
        for (String p : packages) {
            String held = "settings list global | grep '^CustomKey_' | grep -q 'package=" + p + ";'";
            all &= adb.shell("for i in 1 2 3 4 5 6 7 8 9 10; do " + held + " || break; sleep 1; done; "
                    + "if " + held + "; then false; else pm disable-user --user 0 " + p + "; fi").ok();
        }
        return all;
    }

    /** A query on Afnon's setup provider (its JSON), or null when this Afnon has none (0.5 and older). */
    String query(String path) throws IOException, InterruptedException {
        Adb.Result r = adb.shell("content query --uri " + SETUP + path);
        int at = r.out.indexOf("json=");
        return at < 0 ? null : r.out.substring(at + 5).trim();
    }

    JSONObject info() throws IOException, InterruptedException {
        try {
            String s = query("info");
            return s == null ? null : new JSONObject(s);
        } catch (JSONException e) {
            return null;
        }
    }

    JSONArray list(String path) throws IOException, InterruptedException {
        try {
            String s = query(path);
            return s == null ? new JSONArray() : new JSONArray(s);
        } catch (JSONException e) {
            return new JSONArray();
        }
    }

    /**
     * Sets settings given as name, value, name, value…, in one shell: each ADB shell costs about a second on a TCL,
     * while the inserts themselves are quick. True if the last one took.
     */
    boolean set(String... nameValue) throws IOException, InterruptedException {
        List<String> inserts = new ArrayList<>();
        for (int i = 0; i + 1 < nameValue.length; i += 2) {
            inserts.add("content insert --uri " + SETUP + "settings --bind name:s:" + nameValue[i]
                    + " --bind value:s:" + quote(nameValue[i + 1]));
        }
        return adb.shell(String.join("; ", inserts)).ok();
    }

    /** An app's icon as PNG bytes, or null. */
    byte[] icon(String pkg) throws IOException, InterruptedException {
        byte[] b = adb.bytes("content read --uri " + SETUP + "icon/" + pkg);
        // A PNG starts 0x89 'P' 'N' 'G'; anything else is an error message.
        return b.length > 8 && (b[0] & 0xff) == 0x89 && b[1] == 'P' ? b : null;
    }

    // Cleanup

    Set<String> enabledPackages() throws IOException, InterruptedException {
        Set<String> out = new HashSet<>();
        for (String line : adb.shell("pm list packages -e").out.split("\n")) {
            line = line.trim();
            if (line.startsWith("package:")) out.add(line.substring(8));
        }
        return out;
    }

    Set<String> disabledPackages() throws IOException, InterruptedException {
        Set<String> out = new HashSet<>();
        for (String line : adb.shell("pm list packages -d").out.split("\n")) {
            line = line.trim();
            if (line.startsWith("package:")) out.add(line.substring(8));
        }
        return out;
    }

    /** What earlier cleanups turned off: still off (checked), and back on since (a firmware update, say). */
    static final class Cleaned {
        final List<String> off = new ArrayList<>(), backOn = new ArrayList<>();
    }

    Cleaned cleaned() throws IOException, InterruptedException {
        Cleaned out = new Cleaned();
        Set<String> listed = new LinkedHashSet<>();
        for (String line : adb.shell("cat " + CLEANED + " 2>/dev/null").out.split("\n")) {
            if (!line.trim().isEmpty()) listed.add(line.trim());
        }
        if (listed.isEmpty()) return out;
        Set<String> enabled = enabledPackages();
        for (String p : listed) (enabled.contains(p) ? out.backOn : out.off).add(p);
        return out;
    }

    /** Turns one package off for the TV's user (not uninstalled) and notes it for undo. */
    boolean disable(String pkg) throws IOException, InterruptedException {
        Adb.Result r = adb.shell("pm disable-user --user 0 " + pkg);
        boolean ok = r.ok() && !r.out.contains("Exception");
        // Noted only once: the undo list holds each package one time.
        if (ok) adb.shell("grep -qx '" + pkg + "' " + CLEANED + " 2>/dev/null || echo " + pkg + " >> " + CLEANED);
        return ok;
    }

    boolean enable(String pkg) throws IOException, InterruptedException {
        return adb.shell("pm enable " + pkg).ok();
    }

    void forgetCleaned() throws IOException, InterruptedException {
        adb.shell("rm -f " + CLEANED);
    }

    private static String quote(String s) {
        return "'" + s.replace("'", "'\\''") + "'";
    }
}
