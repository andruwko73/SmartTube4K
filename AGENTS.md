# SmartTube 4K+ Agent Notes

## Project purpose

- This is an experimental SmartTube fork for low-memory Android TV devices.
- The product goal is a one-motion `4K+` playback action that improves old, low-resolution video without buffering full frames in RAM.
- The current implementation is a lightweight GPU shader. The selectable AI mode is a declared fallback to Fast GPU; no neural runtime or AI model is bundled yet.

## Important paths

- Player integration: `smarttubetv/src/main/java/com/liskovsoft/smartyoutubetv2/tv/ui/playback/`
- Enhancement policy: `smarttubetv/src/main/java/com/liskovsoft/smartyoutubetv2/tv/ui/playback/enhance/`
- GPU rendering: `smarttubetv/src/main/java/com/liskovsoft/smartyoutubetv2/tv/ui/playback/mod/surface/EnhancingSurfaceViewWrapper.java`
- Product and limitation notes: `ENHANCEMENT.md`
- Local build entry point: `build-4k.ps1`

## Safety and scope

- Never commit signing keys, credentials, tokens, local SDK/JDK copies, APKs, Gradle caches, device data, or downloaded media.
- Keep `.toolchains/`, `dist/`, and Android build outputs ignored.
- Preserve the upstream MIT license and SmartTube attribution.
- Do not describe the current shader backend as neural AI or claim true source-detail recovery.
- Do not add downloading, re-uploading, DRM bypass, or copyright-evasion behavior unless a future task explicitly and lawfully scopes it.

## Verification

- Build with JDK 11 using `./build-4k.ps1` from PowerShell.
- Run only one Gradle build at a time on Windows and keep `--max-workers=1`.
- Unit-test the selector with `./gradlew.bat :smarttubetv:testStfdroidDebugUnitTest --no-daemon --max-workers=1` under JDK 11.
- Before publishing, inspect `git status --short`, `git diff --check`, staged paths, and repository visibility.
- Real Android TV playback, A/V sync, HDR behavior, heat, frame pacing, and long-play stability remain mandatory device gates.

## New chat handoff

- Read `.codex/prompts/project-handoff.md` before changing code.
- Recall Agentmemory only with the exact tag `project:smarttube_4k`.
- Activate this repository in Serena and read `core`, then the linked curated memories.
- Trust the current repository if old memory conflicts with code, and correct stale memory instead of silently following it.
