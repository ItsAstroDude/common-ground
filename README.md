# Common Ground

Client-side Fabric mod for Minecraft 26.3. Several launcher instances share the same singleplayer worlds, safely.

Work in progress — see the phases in the commit history.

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
