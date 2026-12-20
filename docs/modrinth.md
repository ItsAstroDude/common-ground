# Modrinth listing

Everything needed to fill in the project page. The block under **Description** is the body
to paste; the rest are form fields.

---

## Form fields

| Field | Value |
|---|---|
| **Name** | Common Ground |
| **Summary** | Play the same singleplayer worlds from every launcher instance, with guards against missing mods and version downgrades. |
| **Icon** | `tools/icon_512.png` |
| **Categories** | Utility, Management |
| **Client side** | Required |
| **Server side** | Unsupported |
| **Licence** | CC0-1.0 |
| **Source** | `https://github.com/ItsAstroDude/common-ground` |
| **Issues** | `https://github.com/ItsAstroDude/common-ground/issues` |
| **Loader** | Fabric |
| **Game version** | 26.3 |
| **Version number** | The jar's own version, e.g. `0.1.0` |
| **Release channel** | Beta for `0.1.x` |
| **File** | `commonground-<version>.jar` from the GitHub release (not the `-sources` jar) |

Dependencies to declare on the version:

| Dependency | Type |
|---|---|
| Mod Menu | Optional |
| Cloth Config | Optional |

No Fabric API needed.

## Screenshots to capture

1. **The world list** with local worlds and a couple of Shared worlds, the cyan tag visible.
2. **The "To shared..." dialog** showing Copy / Move / Cancel.
3. **The Missing mods screen** listing at least one mod.
4. **Create World, Game tab** with "Shared folder: ON".
5. **The config screen** in Mod Menu.

---

## Description

# Common Ground

**One set of worlds, every instance.**

If you keep several launcher instances — a performance one, a modded one, a testing one —
each has its own `saves` folder, and your worlds end up scattered or copied around by hand.
Common Ground adds a shared saves folder that every instance with the mod can see. Your
instance's own worlds stay where they are; the shared ones appear next to them with a
**Shared** tag.

## What you get

- **Shared worlds in the normal world list.** Play, edit, delete, back up and re-create
  them exactly like any other world. Nothing new to learn.
- **Create straight into the shared folder.** A **Shared folder** toggle on the Create World
  screen.
- **Copy or move existing worlds.** Select a world and press **To shared...**.
  - **Copy** keeps the original and puts a separate copy in the shared folder.
  - **Move** copies, checks every file's size and SHA-256 against the original, and only
    then deletes the original. If anything doesn't match, the original is left alone.
  - If the shared folder already has a world with that folder name, you're asked to keep
    both under a new name. Nothing is ever overwritten.
- **Missing-mods warning.** Each save records the content mods the world uses — mods with
  their own blocks, items, creatures, biomes or dimensions, with versions. Opening the world
  from an instance that lacks one shows exactly which, with **Back up & open anyway** or
  **Cancel**. The world only opens if the backup succeeds. Client-side mods like Sodium or
  shaders don't count.
- **Newer-version guard.** Vanilla only warns before opening a world last played on a newer
  Minecraft version. For shared worlds, Common Ground refuses instead, so an older instance
  can't quietly damage it. You can turn this off.
- **Safe with two instances open.** Vanilla's world lock still applies across instances: a
  shared world open in one is shown as in use in the other and can't be opened twice.

## Setup

1. Install Common Ground in every instance you want to share between.
2. That's it. All instances use `%APPDATA%\CommonGround\saves` by default.

To use another folder (another drive, a synced folder), change **Shared saves folder** in the
config, in every instance, and restart. Shared-world backups go to a `backups` folder next to
it.

## Before you install

- **Same mods for modded worlds.** Content mods have to be present wherever you open a world
  that uses them. The warning tells you when they aren't; it can't supply them.
- **Copy means two separate worlds.** A copied world doesn't stay in sync with the original.
- **Not for cloud-synced folders used by two PCs at once.** The lock that stops two instances
  opening a world only works on one computer.

## Config

In Mod Menu (needs Cloth Config) or `config/commonground.json`:

| Option | Default | What it does |
|---|---|---|
| Shared saves folder | `%APPDATA%\CommonGround\saves` | Where shared worlds live |
| Block newer-version worlds | On | Refuse shared worlds last played on a newer version |
| Verbose logging | Off | Extra `[CommonGround]` lines in `latest.log` for bug reports |

## Requirements

- Minecraft 26.3, Fabric Loader 0.19.3 or newer, Java 25
- Optional: Mod Menu and Cloth Config for the settings screen

## Source

CC0, on [GitHub](https://github.com/ItsAstroDude/common-ground). Every release jar is built
by GitHub Actions from the tagged source, with its SHA-256 next to it.
