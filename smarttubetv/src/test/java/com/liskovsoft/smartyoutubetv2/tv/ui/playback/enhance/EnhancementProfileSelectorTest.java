package com.liskovsoft.smartyoutubetv2.tv.ui.playback.enhance;

import org.junit.Test;

import static org.junit.Assert.assertEquals;

public class EnhancementProfileSelectorTest {
    @Test
    public void noGlDisablesEnhancement() {
        assertEquals(EnhancementProfileSelector.BACKEND_OFF,
                EnhancementProfileSelector.selectBackend(
                        EnhancementProfileSelector.MODE_AUTO, false, false, false, 1024, false));
    }

    @Test
    public void aiRequestFallsBackToFastUntilRuntimeIsReady() {
        assertEquals(EnhancementProfileSelector.BACKEND_FAST,
                EnhancementProfileSelector.selectBackend(
                        EnhancementProfileSelector.MODE_AI, true, true, true, 4096, false));
    }

    @Test
    public void aiRequiresVulkan64BitAndEnoughRam() {
        assertEquals(EnhancementProfileSelector.BACKEND_AI,
                EnhancementProfileSelector.selectBackend(
                        EnhancementProfileSelector.MODE_AI, true, true, true, 3072, true));
        assertEquals(EnhancementProfileSelector.BACKEND_FAST,
                EnhancementProfileSelector.selectBackend(
                        EnhancementProfileSelector.MODE_AI, true, false, true, 4096, true));
        assertEquals(EnhancementProfileSelector.BACKEND_FAST,
                EnhancementProfileSelector.selectBackend(
                        EnhancementProfileSelector.MODE_AI, true, true, true, 2048, true));
    }

    @Test
    public void lowRamUsesConservativeStrength() {
        assertEquals(0.12f,
                EnhancementProfileSelector.selectSharpenStrength(
                        EnhancementProfileSelector.MODE_FAST, 1024), 0.0001f);
    }
}
