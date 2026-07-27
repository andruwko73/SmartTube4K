package com.liskovsoft.smartyoutubetv2.tv.ui.playback.enhance;

import android.content.Context;
import android.content.SharedPreferences;

public final class VideoEnhancementSettings {
    private static final String PREFS_NAME = "video_enhancement";
    private static final String KEY_ENABLED = "enabled";
    private static final String KEY_MODE = "mode";

    private final SharedPreferences mPreferences;
    private final VideoEnhancementCapabilities mCapabilities;

    public VideoEnhancementSettings(Context context) {
        Context appContext = context.getApplicationContext();
        mPreferences = appContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
        mCapabilities = new VideoEnhancementCapabilities(appContext);
    }

    public boolean isEnabled() {
        return mPreferences.getBoolean(KEY_ENABLED, false) && mCapabilities.supportsFastBackend();
    }

    public void setEnabled(boolean enabled) {
        mPreferences.edit().putBoolean(KEY_ENABLED, enabled).apply();
    }

    public int getMode() {
        return mPreferences.getInt(KEY_MODE, EnhancementProfileSelector.MODE_AUTO);
    }

    public void setMode(int mode) {
        if (mode < EnhancementProfileSelector.MODE_AUTO || mode > EnhancementProfileSelector.MODE_AI) {
            mode = EnhancementProfileSelector.MODE_AUTO;
        }
        mPreferences.edit().putInt(KEY_MODE, mode).apply();
    }

    public int getResolvedBackend() {
        return isEnabled() ? mCapabilities.resolveBackend(getMode()) :
                EnhancementProfileSelector.BACKEND_OFF;
    }

    public float getSharpenStrength() {
        return EnhancementProfileSelector.selectSharpenStrength(getMode(), mCapabilities.getTotalRamMb());
    }

    public boolean isAiFallbackActive() {
        return isEnabled() && getMode() == EnhancementProfileSelector.MODE_AI &&
                getResolvedBackend() != EnhancementProfileSelector.BACKEND_AI;
    }

    public VideoEnhancementCapabilities getCapabilities() {
        return mCapabilities;
    }
}
