# Resume SmartTube 4K+

Work only in `C:\Users\Admin\Documents\git\SmartTube4K`.

Before editing:

1. Read `AGENTS.md` and `ENHANCEMENT.md`.
2. Recall Agentmemory using the exact project tag `project:smarttube_4k`; do not mix it with `project:signal_processor` or the legacy `project:SmartTube` namespace.
3. Activate this repository in Serena and read `core`, `architecture`, `current_state`, `testing`, and `release` if present.
4. Inspect `git status --short`, `git log --oneline -8`, `git remote -v`, and `git submodule status --recursive`.
5. Give a short report explaining what exists, why it was built, what was verified, and the first unfinished task. Do not change code until that report is complete.

Current product truth to verify against the repository:

- `4K+` is a quick playback action; short press toggles it and long press selects `Auto / Fast GPU / AI`.
- The implemented backend is a low-memory GLES2 adaptive sharpen/upscale shader.
- AI currently falls back visibly to Fast GPU; no neural model is bundled.
- The app ID for the F-Droid development flavor is `app.smarttube.enhanced`.
- Real-TV performance, thermal, HDR, frame-pacing, A/V-sync, and long-play tests are still required.

Continue from the first unfinished item in the curated `current_state` memory after confirming that it still matches the code.
