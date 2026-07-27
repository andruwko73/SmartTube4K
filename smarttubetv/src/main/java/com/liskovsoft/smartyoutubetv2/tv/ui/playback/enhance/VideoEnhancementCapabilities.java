package com.liskovsoft.smartyoutubetv2.tv.ui.playback.enhance;

import android.app.ActivityManager;
import android.app.ActivityManager.MemoryInfo;
import android.content.Context;
import android.content.pm.ConfigurationInfo;
import android.content.pm.PackageManager;
import android.os.Build;

public final class VideoEnhancementCapabilities {
    private final boolean mSupportsGlEs2;
    private final boolean mSupportsVulkan;
    private final boolean mIs64Bit;
    private final long mTotalRamMb;

    public VideoEnhancementCapabilities(Context context) {
        Context appContext = context.getApplicationContext();
        ActivityManager activityManager =
                (ActivityManager) appContext.getSystemService(Context.ACTIVITY_SERVICE);
        ConfigurationInfo configurationInfo = activityManager != null ?
                activityManager.getDeviceConfigurationInfo() : null;
        mSupportsGlEs2 = configurationInfo != null && configurationInfo.reqGlEsVersion >= 0x20000;
        mTotalRamMb = readTotalRamMb(activityManager);
        mSupportsVulkan = Build.VERSION.SDK_INT >= Build.VERSION_CODES.N &&
                appContext.getPackageManager().hasSystemFeature(PackageManager.FEATURE_VULKAN_HARDWARE_LEVEL);
        mIs64Bit = is64BitDevice();
    }

    public boolean supportsFastBackend() {
        return mSupportsGlEs2;
    }

    public boolean supportsVulkan() {
        return mSupportsVulkan;
    }

    public boolean is64Bit() {
        return mIs64Bit;
    }

    public long getTotalRamMb() {
        return mTotalRamMb;
    }

    public int resolveBackend(int requestedMode) {
        return EnhancementProfileSelector.selectBackend(requestedMode, mSupportsGlEs2,
                mSupportsVulkan, mIs64Bit, mTotalRamMb, false);
    }

    public String getSummary() {
        String gl = mSupportsGlEs2 ? "OpenGL ES 2+" : "OpenGL ES < 2";
        String vulkan = mSupportsVulkan ? "Vulkan" : "no Vulkan";
        String abi = mIs64Bit ? "64-bit" : "32-bit";
        String ram = mTotalRamMb > 0 ? mTotalRamMb + " MB RAM" : "RAM unknown";
        return gl + " · " + vulkan + " · " + abi + " · " + ram;
    }

    private static long readTotalRamMb(ActivityManager activityManager) {
        if (activityManager == null) {
            return 0;
        }

        MemoryInfo memoryInfo = new MemoryInfo();
        activityManager.getMemoryInfo(memoryInfo);
        return memoryInfo.totalMem / (1024L * 1024L);
    }

    private static boolean is64BitDevice() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP) {
            return Build.SUPPORTED_64_BIT_ABIS != null && Build.SUPPORTED_64_BIT_ABIS.length > 0;
        }

        return Build.CPU_ABI != null && Build.CPU_ABI.contains("64");
    }
}
