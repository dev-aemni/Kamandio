# Release Checklist

## 1. Build and Run
- [ ] `run.cmd` completes clean + compile without errors.
- [ ] App launches successfully on a clean machine.

## 2. Core Functional Tests
- [ ] `helpx` and `features` display correctly.
- [ ] Alias persistence works (`aliases.kmd`).
- [ ] Tabs work: new, close warning, switch, rename on first command.
- [ ] `*q` exits instantly.

## 3. Theme/Title Tests
- [ ] Load regular theme: `set theme import th\\neoncyber.kmdth`
- [ ] Load image theme: `set theme import imgsThemes\\img1.kmdith`
- [ ] Load title: `set title import kmdtitle\\cyberskull.kmdtitle`
- [ ] Slideshow theme/title works and ignores unrelated file types.

## 4. Media Tests
- [ ] `play music {path}` works or reports clear error.
- [ ] `play video {path}` opens video tab and launches file.
- [ ] `nonstop`, `loop`, `set`, `unset` flags behave correctly.
- [ ] Startup autoplay from `user_preferences.json` works when set.

## 5. Safety/Regression
- [ ] Dangerous deletes are still blocked in translated `rm`.
- [ ] Invalid inputs fail with readable messages (no silent crash).
- [ ] No command unexpectedly falls through to Windows shell when registered.

## 6. Docs and Release Metadata
- [ ] `README.md` is up to date.
- [ ] `info/FEATURES.md` matches current behavior.
- [ ] `CHANGELOG.md` has current release notes.
- [ ] `LICENSE` included.

## 7. Release Tag Plan
- [ ] Bump version (example: `v1.0.0`).
- [ ] Create release tag and attach notes.
- [ ] Publish binaries/package if available.

