package tv.afnon.home;

import android.content.Context;
import android.graphics.drawable.GradientDrawable;
import android.util.TypedValue;
import android.view.Gravity;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.TextView;

import java.util.Date;

/** Shared reminder content for Home and the non-interactive banner above other apps. */
final class PrayerNotice extends LinearLayout {
    private final Text t;
    private final TextView title;
    private final String prayer;
    private final Date time;
    private long minutes = -1;

    PrayerNotice(Context context, Text t, Sky sky, PrayerDay day, Date now) {
        super(context);
        this.t = t;
        time = day.nextTime;
        prayer = day.friday && day.nextIndex == PrayerDay.DHUHR ? t.jumuah() : t.prayerNames()[day.nextIndex];
        setGravity(Gravity.CENTER_VERTICAL);
        setLayoutDirection(t.ar ? LAYOUT_DIRECTION_RTL : LAYOUT_DIRECTION_LTR);

        FrameLayout badge = new FrameLayout(context);
        GradientDrawable disc = new GradientDrawable();
        disc.setShape(GradientDrawable.OVAL);
        disc.setColor(Sky.alpha(sky.shade, 0.82f));
        disc.setStroke(Ui.ipx(2), sky.line());
        badge.setBackground(disc);
        Icon bell = new Icon(context, Icon.BELL, 1.7f);
        bell.setColor(Tokens.GOLD_400);
        badge.addView(bell, new FrameLayout.LayoutParams(Ui.ipx(40), Ui.ipx(40), Gravity.CENTER));
        addView(badge, new LayoutParams(Ui.ipx(76), Ui.ipx(76)));

        LinearLayout words = new LinearLayout(context);
        words.setOrientation(VERTICAL);
        words.setClipChildren(false);
        TextView label = line(R.font.alexandria_medium, 18, Tokens.GOLD_400);
        if (!t.ar) label.setLetterSpacing(0.16f);
        label.setText(t.apLabel());
        words.addView(label);
        title = line(t.ar ? R.font.amiri_bold : R.font.marcellus_regular, 42, Tokens.PLASTER_100);
        update(now);
        words.addView(title);
        Screen.lineHeight(title, 1.3f);
        TextView sub = line(R.font.alexandria_regular, 22, sky.quiet());
        sub.setText(t.adhanAt() + " " + Screen.clock(t, time, Prefs.clock24(context), 1f) + t.sep() + t.city());
        words.addView(sub);
        LayoutParams lp = new LayoutParams(0, LayoutParams.WRAP_CONTENT, 1);
        lp.setMarginStart(Ui.ipx(24));
        addView(words, lp);
    }

    private TextView line(int font, int size, int color) {
        TextView v = new TextView(getContext());
        v.setTypeface(getResources().getFont(font));
        v.setTextSize(TypedValue.COMPLEX_UNIT_PX, Ui.px(size));
        v.setTextColor(color);
        v.setGravity(Gravity.START);
        return v;
    }

    /** The Home card can stay open for the entire reminder window. */
    void update(Date now) {
        long left = Screen.secondsUntil(time, now);
        long rounded = (left + 59) / 60;
        if (minutes == rounded) return;
        minutes = rounded;
        title.setText(t.apTitle(prayer, minutes, Screen.duration(left, false)));
    }
}
