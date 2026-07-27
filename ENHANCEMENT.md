# SmartTube 4K+ development snapshot

This fork adds a low-memory video enhancement path to SmartTube for Android TV.
It is based on the MIT-licensed [SmartTube](https://github.com/yuliskov/SmartTube)
project and preserves its original license and attribution.

## Implemented in the first vertical slice

- A `4K+` action next to the HQ action in playback controls.
- Short press toggles enhancement without navigating settings.
- Long press opens `Auto / Fast GPU / AI` mode selection.
- `MediaCodec -> SurfaceTexture -> external OES texture -> GLES2 -> display` rendering.
- A single-pass, luminance-adaptive sharpen/upscale shader with anti-halo clamping.
- No `Bitmap`, CPU frame copy, disk frame, history buffer, or 4K intermediate FBO.
- RAM, OpenGL ES, Vulkan, and ABI capability reporting.
- Safe fallback from AI to Fast GPU while the ncnn runtime is not bundled.
- A distinct `app.smarttube.enhanced` package for the F-Droid development flavor.

## Current limits

- The current renderer is the Lite/Fast backend, not a neural network.
- AI is visible as an experimental requested mode and honestly reports Fast fallback.
- HDR color processing has not been validated; use the original path for HDR testing.
- Rotated/flipped playback falls back to SmartTube's TextureView path.
- Real-device GPU, thermal, long-play, and A/V-sync tests are still required.

## Build

The repository needs JDK 11 and an Android SDK. From PowerShell:

```powershell
.\build-4k.ps1
```

The APKs are written under `smarttubetv/build/outputs/apk/stfdroid/debug/`.

Use a single Gradle worker for this old multi-module project. Running overlapping builds can
leave locked/incomplete intermediate resource folders on Windows.
