package tv.afnon.home;

import android.media.AudioManager;

/**
 * The volume for an adhan on a TV that is muted or at 0, and putting it back afterwards. Only used when someone asked
 * to hear it there: in Settings ({@link Prefs#mutedVolume}), or with Play on the call screen. Otherwise a muted TV
 * stays muted.
 */
final class AdhanVolume {
    /** Play pressed on a muted TV: a fifth of the loudest. */
    static final int ASKED = 20;

    private final AudioManager am;
    /** The volume to put back, or -1 when nothing was changed. */
    private int before = -1;
    private boolean wasMuted;
    /** What it was raised to: if it has changed since, someone used the remote and it stays theirs. */
    private int given;

    AdhanVolume(AudioManager am) {
        this.am = am;
    }

    /** Whether nothing would be heard now. */
    boolean silent() {
        return am != null && (am.isStreamMute(AudioManager.STREAM_MUSIC) || am.getStreamVolume(AudioManager.STREAM_MUSIC) == 0);
    }

    /** To percent of the TV's loudest, and unmuted. */
    void raise(int percent) {
        if (am == null || before >= 0) return;
        int stream = AudioManager.STREAM_MUSIC;
        before = am.getStreamVolume(stream);
        wasMuted = am.isStreamMute(stream);
        if (wasMuted) am.adjustStreamVolume(stream, AudioManager.ADJUST_UNMUTE, 0);
        am.setStreamVolume(stream, Math.max(1, Math.round(am.getStreamMaxVolume(stream) * percent / 100f)), 0);
        given = am.getStreamVolume(stream);
    }

    /** As it was, unless the remote changed it meanwhile. */
    void restore() {
        if (am == null || before < 0) return;
        int stream = AudioManager.STREAM_MUSIC;
        if (!am.isStreamMute(stream) && am.getStreamVolume(stream) == given) {
            am.setStreamVolume(stream, before, 0);
            if (wasMuted) am.adjustStreamVolume(stream, AudioManager.ADJUST_MUTE, 0);
        }
        before = -1;
    }
}
