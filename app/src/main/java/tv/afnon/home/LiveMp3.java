package tv.afnon.home;

import android.media.MediaDataSource;

import java.io.IOException;
import java.io.InputStream;
import java.net.HttpURLConnection;
import java.net.URL;

/**
 * A live MP3 of variable bitrate, as MediaPlayer can take it. MediaTek's MP3 reader (TCL and many other TVs) reads such a
 * file to its end to learn how long it is, so a live one, Cairo's, stayed on "connecting" for good (found on a TCL
 * G08). This reads the stream for the player and, until the player is {@link #ready}, says that what has come so far is
 * all there is. The player then starts, and from there on the stream goes on as it comes.
 *
 * <p>One thread reads the stream while it plays. The player only looks back a little, so the latest half
 * megabyte is kept, with the beginning, which it reads again once it knows what it has.
 */
final class LiveMp3 extends MediaDataSource {

    private static final int TIMEOUT_MS = 15_000, MAX_REDIRECTS = 3;
    private static final int HEAD = 1 << 16, RING = 1 << 19;
    /** Heard before the "end": enough to know the format and start with a few seconds in hand. */
    private static final int ENOUGH = 48 * 1024;

    private final String url;
    private final byte[] head = new byte[HEAD], ring = new byte[RING];
    private long end;
    private boolean done, ready;
    private HttpURLConnection connection;

    LiveMp3(String url) {
        this.url = url;
        new Thread(this::run, "live-mp3").start();
    }

    private void run() {
        try (InputStream in = open()) {
            byte[] b = new byte[8192];
            for (int r; (r = in.read(b)) >= 0; ) if (!append(b, 0, r)) return;
        } catch (IOException ignored) {
            // The stream ends here for the player, and Radio connects again.
        } finally {
            close();
        }
    }

    /** Follows redirects itself: Cairo's goes from https to http, which HttpURLConnection won't follow. */
    private InputStream open() throws IOException {
        URL u = new URL(url);
        for (int i = 0; i <= MAX_REDIRECTS; i++) {
            HttpURLConnection c = (HttpURLConnection) u.openConnection();
            synchronized (this) {
                if (done) throw new IOException("closed");
                connection = c;
            }
            c.setConnectTimeout(TIMEOUT_MS);
            c.setReadTimeout(TIMEOUT_MS);
            c.setInstanceFollowRedirects(false);
            // Android's own names the TV's model.
            c.setRequestProperty("User-Agent", "Mozilla/5.0");
            int code = c.getResponseCode();
            if (code == 200) return c.getInputStream();
            String to = c.getHeaderField("Location");
            c.disconnect();
            if (code / 100 != 3 || to == null) throw new IOException("HTTP " + code);
            u = new URL(u, to);
        }
        throw new IOException("too many redirects");
    }

    private synchronized boolean append(byte[] b, int off, int len) {
        for (int i = 0; i < len; i++, end++) {
            if (end < HEAD) head[(int) end] = b[off + i];
            ring[(int) (end % RING)] = b[off + i];
        }
        notifyAll();
        return !done;
    }

    /** The player knows what it has and starts: from now on it waits for more instead of meeting an end. */
    synchronized void ready() {
        ready = true;
    }

    @Override
    public synchronized int readAt(long position, byte[] buffer, int offset, int size) {
        if (size == 0) return 0;
        while (position >= end && !done) {
            if (!ready && end >= ENOUGH) return -1;
            try {
                wait();
            } catch (InterruptedException e) {
                return -1;
            }
        }
        if (position >= end) return -1;
        boolean early = position < HEAD;
        if (!early && position < end - RING) return -1;
        int n = (int) Math.min(size, (early ? Math.min(end, HEAD) : end) - position);
        for (int i = 0; i < n; i++) {
            long p = position + i;
            buffer[offset + i] = early ? head[(int) p] : ring[(int) (p % RING)];
        }
        return n;
    }

    @Override
    public long getSize() {
        return -1;
    }

    /** Also frees a player that is waiting for more. */
    @Override
    public void close() {
        HttpURLConnection c;
        synchronized (this) {
            done = true;
            c = connection;
            connection = null;
            notifyAll();
        }
        // Closing a connection can touch the network, which the main thread may not.
        if (c != null) new Thread(c::disconnect, "live-mp3-close").start();
    }
}
