<p align="center">
  <img src="src/main/resources/assets/bookpaste/icon.png" width="128" height="128" alt="BookPaste logo">
</p>

<h1 align="center">BookPaste</h1>

<p align="center">
  <a href="https://modrinth.com/project/pfokf5Ct/versions"><img src="https://img.shields.io/modrinth/dt/pfokf5Ct?style=for-the-badge&amp;logo=modrinth&amp;logoColor=white&amp;label=Modrinth&amp;color=137B47" alt="Download BookPaste on Modrinth"></a>
  <a href="https://www.curseforge.com/minecraft/mc-mods/bookpaste/files/all"><img src="https://img.shields.io/curseforge/dt/1506720?style=for-the-badge&amp;logo=curseforge&amp;logoColor=white&amp;label=CurseForge&amp;color=B63D18" alt="Download BookPaste on CurseForge"></a>
</p>

<p align="center">Paste long text into Minecraft books and signs without splitting it by hand.</p>

## Quick start

Put the BookPaste JAR for your Minecraft version and loader in `mods/`, not the `-sources.jar`. On Fabric, install [Fabric API](https://modrinth.com/mod/fabric-api) too.

Open a **Book and Quill** or a **sign**, place the cursor and press <kbd>Ctrl</kbd> + <kbd>V</kbd>. On macOS, use <kbd>Cmd</kbd> instead of <kbd>Ctrl</kbd>.

- **Books:** Text flows onto new pages automatically. Press <kbd>F8</kbd> to fill each page (**Smart fill**) or keep paragraphs together when possible (**Whole paragraphs**).
- **Signs:** Text wraps onto empty lines below the cursor, stopping at the first occupied line.
- **Undo:** Press <kbd>Ctrl</kbd> + <kbd>Z</kbd> to undo the last paste in that editor. This restores your original text if the clipboard still holds the remainder.

**Out of room?** BookPaste copies the rest to your clipboard. Open another book or sign and paste again. If everything fits, the clipboard stays unchanged. If you see a clipboard warning, check its contents first.

## Compatibility

| Loader | Minecraft versions for BookPaste 2.4 | Settings |
| --- | --- | --- |
| Fabric | 1.16–1.21.11 and 26.1–26.4 | [Mod Menu](https://modrinth.com/mod/modmenu) or `/bookpaste` in chat (when supported) |
| Forge | 1.20–1.20.1 | Mods screen |
| NeoForge | 1.21–1.21.1 | Mods screen |

`/bookpaste` runs on your client and needs no server permissions. On Fabric 1.16–1.16.1 or builds without client commands, use Mod Menu or edit `config/bookpaste.json` with the game closed.

BookPaste supports **Scribble** and **Scholar** and includes nine languages.

<details>
<summary>Choosing a JAR and matching dependencies</summary>

Each Fabric JAR covers the range in its filename. For example, use the `1.16.2-1.16.5` JAR for Minecraft 1.16.4. **1.17 and 1.17.1 need separate JARs.**

Use the full Fabric API for your exact Minecraft version. These builds work with older releases:

| Minecraft | Compatible Fabric API |
| --- | --- |
| 1.16 | `0.14.1+build.372-1.16` (avoid `0.14.2+build.373-1.16` on 1.16) |
| 1.16.1 | `0.18.0+build.387-1.16.1` |
| 1.17 | `0.36.0+1.17` |
| 1.19 | `0.58.0+1.19` |
| 1.19.1 | `0.58.5+1.19.1` |

- **Forge:** Java 17. Minimum Forge 46.0.1 for 1.20 or 47.0.0 for 1.20.1.
- **NeoForge:** Java 21. Minimum NeoForge 21.0.0-beta for 1.21 or 21.1.1 for 1.21.1.

</details>

<details>
<summary>Formatting, paste hints and optional integrations</summary>

- To change the formatting shortcut and keep it available while typing, choose a function key without modifiers.
- The hint above the hotbar shows how much text is left. For very long texts, it skips the estimate of extra books or signs and shows the character count instead.
- For more than 100 pages at a **Scholar lectern**, use compatible Scholar versions and BookPaste 2.4 on both sides. Older BookPaste servers cap lecterns at 100 pages without changing the limit for books in hand. Scholar 1.2.10 on Minecraft 1.21.1 needs a newer NeoForge build than BookPaste alone, such as 21.1.265.
- When connecting to Minecraft 1.13.2 or earlier through **ViaFabricPlus** or an active **ViaFabric** translation, pastes are limited to 50 pages and 256 UTF-16 units per page. A lower server limit still applies. BookPaste checks the active ViaFabric connection, not its global setting.

</details>

## Page limits

In singleplayer, choose a custom limit or keep the default **100 pages**. Switching back to the default preserves your last custom value.

For longer books in multiplayer, install BookPaste on **both the server and the client**. The same JAR works on either side. The server limit is read-only in your settings and never changes your singleplayer limit.

<details>
<summary>Server configuration and players without BookPaste</summary>

Edit `config/bookpaste.json` and restart the server. For example, to allow 750 pages:

```json
{
  "customBookPages": true,
  "maxPages": 750
}
```

Set `customBookPages` to `false` for the default limit. When enabled, `maxPages: 0` removes BookPaste's cap. Negative values are invalid. Minecraft's packet and NBT size limits still apply.

- **With BookPaste:** If the book exceeds the limit, the editor blocks saving or signing and keeps the draft open.
- **Without BookPaste:** The editor still allows up to 100 pages. If the server sets a lower limit, players get a private warning the first time they open a Book and Quill, not when reading a signed book. Switching books, respawning or reconnecting won't repeat it. A limit change triggers a new notice on the next edit. BookPaste tracks these warnings in memory using a UUID and a limit revision per player. Restarting the server clears this history.
- **If a save is rejected:** A normal over-limit edit to a book in hand won't disconnect the player. The server keeps the **last saved book**, not the rejected draft. A separate private notice appears once per connection or when the limit changes. On Fabric 1.16 through 1.17, players without BookPaste may still see local edits until an inventory refresh or reconnect. Later Fabric versions, Forge and NeoForge request a refresh immediately.

</details>

## Development

<details>
<summary>Build from source with Gradle and Stonecutter</summary>

Use a complete checkout, including the Gradle wrapper and `versions/dependencies/`. No local scripts, prebuilt JARs, or `.tools` directory are required.

Set `JAVA_HOME` to **JDK 25**. Install **JDK 17** for Forge and **JDK 21** for NeoForge. If Gradle can't find those toolchains, set `JDK17_HOME` and `JDK21_HOME`. The first build downloads Gradle and its dependencies.

| Shell | Build all targets |
| --- | --- |
| Windows PowerShell | `.\gradlew.bat buildAll` |
| Linux / macOS | `sh ./gradlew buildAll` |

After `buildAll` succeeds, use **`build/release/2.4/`**. It contains 21 Fabric JARs, one Forge JAR and one NeoForge JAR, grouped by loader. Each loader folder has a separate `sources/` directory for matching source archives. Files in `build/work/` are intermediate outputs.

Replace `buildAll` with `listTargets` to list targets or `:26.4-fabric:build` to update just one target. Other files stay in place, so move unrelated files out of the release folder before rebuilding. Mod Menu is a compile-only dependency; install the version that matches your game.

</details>

[Report a bug](https://github.com/SvyatON/bookpaste/issues) with your Minecraft version, loader, BookPaste version and steps to reproduce it.

[Apache License 2.0](LICENSE) · [NOTICE](NOTICE) · By SvyatON
