# Common Ground

Client-side Fabric mod for Minecraft 26.3. Several launcher instances share the same singleplayer worlds, safely.

- Worlds in the shared folder appear in every instance's world list with a **Shared** tag. Open, delete, edit, back up and recreate work like normal worlds; vanilla's `session.lock` still stops two instances opening one world at once.
- **Create World → Game → Shared folder: ON** saves a new world straight into the shared folder.
- **To shared...** (next to the world search box) copies or moves a world into the shared folder. A move copies, checks every file's size and SHA-256, and only then deletes the original. A name clash asks you; nothing is overwritten.
- Shared-world backups go to `backups` next to the shared saves folder.

Work in progress: mod-mismatch and newer-version guards come next.

## Config

`config/commonground.json` (or ModMenu + Cloth Config):

- `sharedPath` — shared saves folder. Default `%APPDATA%\CommonGround\saves`, the same for every instance.
- `blockNewerVersions` — refuse shared worlds last played on a newer Minecraft version.
- `verboseLogging` — extra `[CommonGround]` lines in `latest.log`.

## Build

```powershell
$env:JAVA_HOME = 'C:\Program Files\Eclipse Adoptium\jdk-25.0.4.101-hotspot'
.\gradlew.bat build
```
