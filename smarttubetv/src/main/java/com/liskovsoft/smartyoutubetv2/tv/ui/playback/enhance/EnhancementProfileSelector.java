package com.liskovsoft.smartyoutubetv2.tv.ui.playback.enhance;

/**
 * Pure policy used by the UI and renderer to select a safe enhancement backend.
 * Keep this class free of Android dependencies so the fallback policy is unit-testable.
 */
public final class EnhancementProfileSelector {
    public static final int MODE_AUTO = 0;
    public static final int MODE_FAST = 1;
    public static final int MODE_AI = 2;

    public static final int BACKEND_OFF = 0;
    public static final int BACKEND_FAST = 1;
    public static final int BACKEND_AI = 2;

    private EnhancementProfileSelector() {
    }

    public static int selectBackend(int requestedMode, boolean supportsGlEs2,
                                    boolean supportsVulkan, boolean is64Bit,
                                    long totalRamMb, boolean aiRuntimeReady) {
        if (!supportsGlEs2) {
            return BACKEND_OFF;
        }

        if (requestedMode == MODE_AI && supportsVulkan && is64Bit &&
                totalRamMb >= 2_750 && aiRuntimeReady) {
            return BACKEND_AI;
        }

        // Auto and unavailable AI both fail open to the low-memory, single-pass path.
        return BACKEND_FAST;
    }

    public static float selectSharpenStrength(int requestedMode, long totalRamMb) {
        if (totalRamMb > 0 && totalRamMb < 1_500) {
            return 0.12f;
        }

        return requestedMode == MODE_FAST ? 0.24f : 0.18f;
    }
}
