# Changelog

## 0.1.1

### Changed
- New mod icon, shown in Mod Menu.

## 0.1.0 — first release (Minecraft 26.3)

### Added
- Shared saves folder (`%APPDATA%\CommonGround\saves` by default) whose worlds appear in every instance's world list with a **Shared** tag. Play, edit, delete, back up and re-create work like normal worlds.
- **Shared folder** toggle on the Create World screen.
- **To shared...** button on the world list: **Copy** a world into the shared folder, or **Move** it (copy, verify every file by size and SHA-256, then delete the original). Name clashes ask to keep both; nothing is overwritten.
- Shared-world backups go to a `backups` folder next to the shared saves folder.
- Missing-mods warning: shared worlds record their content mods on save; opening one without them lists what's missing, with **Back up & open anyway** or **Cancel**.
- Shared worlds last played on a newer Minecraft version are refused instead of vanilla's warning (config **Block newer-version worlds**).
- Config screen via Mod Menu + Cloth Config, and a **Verbose logging** option.
