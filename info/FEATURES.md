# KAMANDIO TERMINAL [ULTIMATE]
System architecture: Java Swing GUI + CMD wrapper core

## Core Engines
1. ID Obfuscation Engine
- `id {text}` convert text/path to numeric ID
- `id -decode {id}` decode ID back to original text/path

2. Corrupt Engine
- `corrupt {file}` encode/obfuscate file
- `corrupt -decode {file}` restore file
- `corrupt -preview {file} as image|text` preview decoded content

3. LEM Archiver
- `lem {path}` create `.lem` archive
- `lem -extract {path}` extract archive

4. UTX Engine
- `utx -m {file}` convert file to invisible payload
- `utx -export {file.utx} as {name}` recover original data

## Terminal UX
1. Multi-session tabs
- New/close/switch tab support
- Hotkeys: `Ctrl+T`, `Ctrl+W`, `Ctrl+Tab`, `Ctrl+Shift+Tab`
- Tab auto-renames from first command entered
- Close warning appears if tab has command/input activity

2. Alias system (persistent)
- Stored in `aliases.kmd`
- `alias` list
- `alias name='command'` add/update
- `alias -d name` delete

3. Linux-style convenience translation
- `ls`, `cp`, `mv`, `rm`, `cat`, `grep`, `pwd`, `clear`, `ifconfig`, `touch`, `nano`, `vim`

## Command Modules
1. Utility
- `scan {ip} [timeout_ms]`
- `fetch`
- `hash {file} [md5|sha1|sha256]`
- `open {path}`
- `features` show this markdown file in terminal

2. Custom
- `helpx` quick command reference
- `ports` list local listening ports with PID info
- `proc list [filter]` list process snapshot
- `proc find {name}` process search
- `proc kill {pid}` terminate process by PID
- `play music {path} [nonstop] [loop] [set] [unset]`
- `play video {path} [nonstop] [loop] [set] [unset]`

3. Slideshow
- `slideshow theme {folder} {seconds} [set]`
- `slideshow title {folder} {seconds} [set]`
- `slideshow stop`
- Ignores non-matching files in folder (`.kmdth` for theme, `.kmdtitle` for title)
- Optional `set` saves startup behavior in `user_preferences.json`

## Media Notes
- Audio mode attempts internal playback.
- Video mode opens a dedicated video tab and launches file in system player.
- `nonstop` plays all matching media files from folder (ignores other file types).
- `set` persists startup autoplay to `user_preferences.json`.
- `unset` removes persisted autoplay preference.

## Themes and Titles
1. Import commands
- `set theme import th\\file.kmdth`
- `set title import kmdtitle\\file.kmdtitle`

2. Theme presets (`th\\*.kmdth`)
- `neoncyber.kmdth`, `hackermatrix.kmdth`, `arcticice.kmdth`, `sunsetglow.kmdth`
- `purplevoid.kmdth`, `retrodos.kmdth`, `nightshift2.kmdth`, `ember2.kmdth`
- `mint2.kmdth`, `aurora3.kmdth`, `obsidian3.kmdth`

3. Title presets (`kmdtitle\\*.kmdtitle`)
- `cyberskull.kmdtitle`, `hackergrid_ascii.kmdtitle`, `spacestation.kmdtitle`
- `minimalcool.kmdtitle`, `dragonconsole.kmdtitle`, `aicore.kmdtitle`
