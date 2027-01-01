# Minimal Music

A client-side Fabric mod for Minecraft 1.20.1 that makes music play much less often: by default one song every Minecraft day (20 minutes).

## Settings

Open **Options > Music & Sounds > Minimal Music** (top right).

| Setting | Default | What it does |
| --- | --- | --- |
| Mod enabled | On | Off restores normal music timing |
| Music volume | 25% | The same setting as Minecraft's Music slider |
| Time between songs | 20 min | Start of one song to start of the next, 1 to 120 minutes |
| Random variation | 0% | Lets each gap drift by up to 50% either way |
| First song after | 25 mins | Wait before the first song after launching the game |
| Legacy songs only | Off | Only the 12 original C418 survival tracks |
| Legacy creative | Off | Adds the 6 C418 creative tracks to the legacy list |
| Also limit title screen music | Off | Applies the timing to the title screen too |

The 25% volume is applied once, on first launch. After that your own choice is kept.

The dragon fight and credits music always play as normal. Music discs are not affected.

## Build on GitHub

1. Put these files in a repository, keeping the folder paths. The workflow must be at `.github/workflows/build.yml`.
2. Open the **Actions** tab and wait for **Build mod** to finish.
3. Open the finished run and download the `minimal-music` artifact. Unzip it to get the `.jar`.
4. Install Fabric Loader for 1.20.1 and put the jar in your `mods` folder. Fabric API is not needed.

## Adding versions later

- `MinimalConfig` and `SongTimer` have no Minecraft code and can be reused as they are.
- Minecraft 1.20.3 renamed the music files (for example `hal1` became `subwoofer_lullaby`), so `sounds.json` needs new names from that version on.
- The mixins and settings screen will need checking against each new version.
