package com.liskovsoft.smartyoutubetv2.tv.ui.playback.actions;

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.Typeface;
import android.graphics.drawable.BitmapDrawable;
import androidx.leanback.widget.PlaybackControlsRow.MultiAction;
import com.liskovsoft.smartyoutubetv2.tv.R;

/** A compact 4K+ action rendered without an extra bitmap asset. */
public final class VideoEnhanceAction extends MultiAction {
    public static final int INDEX_OFF = 0;
    public static final int INDEX_ON = 1;

    public VideoEnhanceAction(Context context) {
        super(R.id.action_video_enhance);

        BitmapDrawable[] drawables = new BitmapDrawable[] {
                createIcon(context, Color.WHITE),
                createIcon(context, ActionHelpers.getIconHighlightColor(context))
        };
        setDrawables(drawables);
        setLabels(new String[] {
                context.getString(R.string.video_enhancement_enable),
                context.getString(R.string.video_enhancement_disable)
        });
        setIndex(INDEX_OFF);
    }

    private static BitmapDrawable createIcon(Context context, int color) {
        float density = context.getResources().getDisplayMetrics().density;
        int size = Math.max(64, Math.round(48 * density));
        Bitmap bitmap = Bitmap.createBitmap(size, size, Bitmap.Config.ARGB_8888);
        Canvas canvas = new Canvas(bitmap);
        Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG | Paint.SUBPIXEL_TEXT_FLAG);
        paint.setColor(color);
        paint.setTextAlign(Paint.Align.CENTER);
        paint.setTypeface(Typeface.create(Typeface.DEFAULT, Typeface.BOLD));
        paint.setTextSize(size * 0.34f);
        Paint.FontMetrics metrics = paint.getFontMetrics();
        float baseline = size / 2f - (metrics.ascent + metrics.descent) / 2f;
        canvas.drawText("4K+", size / 2f, baseline, paint);
        return new BitmapDrawable(context.getResources(), bitmap);
    }
}
