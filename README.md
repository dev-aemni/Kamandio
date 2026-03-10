# Kamandio Terminal
Kamandio is a modular Java Swing terminal with custom commands, aliases, themes, titles, slideshows, and media utilities.

## Quick Start
1. Open terminal in project root.
2. Run:
```bat
run.cmd
```

## Requirements
- Windows
- Java JDK (with `javac` available in `PATH`)

## Key Commands
- `helpx` quick command list
- `features` print project features from `info/FEATURES.md`
- `alias`, `alias name='cmd'`, `alias -d name`
- `scan`, `fetch`, `hash`, `ports`, `proc`
- `slideshow theme {folder} {seconds} [set]`
- `slideshow title {folder} {seconds} [set]`
- `play music {path} [nonstop] [loop] [set] [unset]`
- `play video {path} [nonstop] [loop] [set] [unset]`
- `*q` instant quit

## Project Folders
- `com/` Java source
- `th/` `.kmdth` theme files
- `kmdtitle/` `.kmdtitle` title files
- `imgsThemes/` image theme assets (`.kmdith`)
- `info/FEATURES.md` detailed feature doc
- `user_preferences.json` persisted startup preferences
- `aliases.kmd` persisted aliases

## Publishing Notes
- Run `RELEASE_CHECKLIST.md` before each release.
- Track release changes in `CHANGELOG.md`.
- Keep backward compatibility for config files where possible.

