package tv.afnon.home;

import android.content.Context;
import android.content.SharedPreferences;
import android.os.Handler;
import android.os.Looper;
import android.os.SystemClock;

import org.json.JSONException;
import org.json.JSONObject;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.Locale;

/**
 * Home's weather card: the chosen city's weather now and today's high and low, from Open-Meteo (open-meteo.com, free
 * and without a key; its data is CC BY 4.0, credited in Settings and the README). Settings → Display → Weather turns
 * it off, and then nothing is asked.
 *
 * <p>A request holds only the city's coordinates from {@link Prefs#CITIES}, to two decimals, and a plain User-Agent
 * (Android's own names the TV's model). Home asks for it from its once-a-second tick, so only while Home is in front,
 * and at most once an hour for a city. While the TV is offline it tries to connect again every five minutes.
 */
final class Weather {
    private Weather() {}

    private static final long HOUR_MS = 3600_000, STALE_MS = 3 * HOUR_MS, OFFLINE_RETRY_MS = 5 * 60_000;

    /** What the card shows; temperatures in °C. */
    static final class Now {
        final double temp, high, low;
        /** WMO weather code (Text.sky, {@link #icon}). */
        final int code;
        final boolean day;

        Now(double temp, double high, double low, int code, boolean day) {
            this.temp = temp;
            this.high = high;
            this.low = low;
            this.code = code;
            this.day = day;
        }
    }

    private static final Handler main = new Handler(Looper.getMainLooper());
    private static boolean loading;
    /** elapsedRealtime before which a TV that couldn't connect doesn't try again. */
    private static long retryAt;

    /** The saved weather for the chosen city, or null if there is none younger than three hours. */
    static Now current(Context c) {
        SharedPreferences p = Prefs.of(c);
        if (!Prefs.city(c).id.equals(p.getString("weather_city", null))) return null;
        if (Math.abs(System.currentTimeMillis() - p.getLong("weather_time", 0)) > STALE_MS) return null;
        return new Now(p.getFloat("weather_temp", 0), p.getFloat("weather_high", 0), p.getFloat("weather_low", 0),
            p.getInt("weather_code", 0), p.getBoolean("weather_day", true));
    }

    /** Home's tick: asks if an hour has passed (or the city changed), and runs done on the main thread once saved. */
    static void refresh(Context context, Runnable done) {
        if (loading || SystemClock.elapsedRealtime() < retryAt || !Prefs.weatherOn(context)) return;
        Context c = context.getApplicationContext();
        SharedPreferences p = Prefs.of(c);
        Prefs.City city = Prefs.city(c);
        long since = System.currentTimeMillis() - p.getLong("weather_asked", 0);
        if (city.id.equals(p.getString("weather_asked_for", null)) && Math.abs(since) < HOUR_MS) return;
        loading = true;
        new Thread(() -> {
            // Saved before the request goes out, so a failed answer or a restart doesn't ask again within the hour.
            boolean asked = load(city, () -> p.edit().putLong("weather_asked", System.currentTimeMillis())
                .putString("weather_asked_for", city.id).apply(), p);
            main.post(() -> {
                loading = false;
                if (!asked) retryAt = SystemClock.elapsedRealtime() + OFFLINE_RETRY_MS;
                done.run();
            });
        }, "afnon-weather").start();
    }

    /** Asks and saves. False if Open-Meteo couldn't be reached at all, so nothing was asked. */
    private static boolean load(Prefs.City city, Runnable asking, SharedPreferences p) {
        HttpURLConnection c = null;
        boolean asked = false;
        try {
            c = (HttpURLConnection) new URL(String.format(Locale.US,
                "https://api.open-meteo.com/v1/forecast?latitude=%.2f&longitude=%.2f&current=temperature_2m,weather_code,is_day"
                    + "&daily=temperature_2m_max,temperature_2m_min&timezone=auto&forecast_days=1", city.lat, city.lng)).openConnection();
            c.setRequestProperty("User-Agent", "Afnon");
            c.setConnectTimeout(15_000);
            c.setReadTimeout(15_000);
            c.connect();
            asking.run();
            asked = true;
            if (c.getResponseCode() != 200) return true;
            ByteArrayOutputStream body = new ByteArrayOutputStream();
            try (InputStream in = c.getInputStream()) {
                byte[] buf = new byte[4096];
                for (int n; (n = in.read(buf)) > 0; ) body.write(buf, 0, n);
            }
            JSONObject all = new JSONObject(body.toString("UTF-8"));
            JSONObject now = all.getJSONObject("current"), today = all.getJSONObject("daily");
            p.edit().putString("weather_city", city.id).putLong("weather_time", System.currentTimeMillis())
                .putFloat("weather_temp", (float) now.getDouble("temperature_2m"))
                .putFloat("weather_high", (float) today.getJSONArray("temperature_2m_max").getDouble(0))
                .putFloat("weather_low", (float) today.getJSONArray("temperature_2m_min").getDouble(0))
                .putInt("weather_code", now.getInt("weather_code"))
                .putBoolean("weather_day", now.getInt("is_day") == 1).apply();
            return true;
        } catch (IOException | JSONException | RuntimeException e) {
            // The card keeps the last weather for three hours, then shows a dash.
            return asked;
        } finally {
            if (c != null) c.disconnect();
        }
    }

    /** The {@link Icon} for a WMO weather code. */
    static int icon(Now w) {
        int k = w.code;
        if (k == 0) return w.day ? Icon.SUN : Icon.MOON;
        if (k <= 2) return w.day ? Icon.CLOUD_SUN : Icon.CLOUD_MOON;
        if (k == 3) return Icon.CLOUD;
        if (k <= 48) return Icon.FOG;
        if (k >= 95) return Icon.STORM;
        if ((k >= 71 && k <= 77) || k == 85 || k == 86) return Icon.SNOW;
        return Icon.RAIN;
    }
}
