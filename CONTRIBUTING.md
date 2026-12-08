# Contributing

Thank you for your interest in the project! Below are some guidelines for contributors.

## 🚀 How to get started
1. Fork the repository
2. Create a branch: `git checkout -b feature/name` or `fix/name`
3. Make changes and commit: `git commit -m "Description"`
4. Push the branch: `git push origin feature/name`
5. Create a Pull Request

- If possible, try to duplicate changes for older versions of the game so that the mod update is relevant for them as well.

## 🧱 Architecture

### Modules and build

The Gradle build uses Architectury Loom and official Mojang mappings. Use JDK 21 for mod development. The standalone public API targets Java 17 and is shared across supported Minecraft versions and loaders.

| Path | Responsibility |
| --- | --- |
| [`common/`](common) | Shared Minecraft client and server code. Owns chat formatting, the JDA bot, configuration, account linking, networking payloads, and client UI and rendering. |
| [`fabric/`](fabric) | Fabric entry points, lifecycle hooks, networking registration and dispatch, and Fabric-specific compatibility. |
| [`neoforge/`](neoforge) | NeoForge entry point, event bus subscriptions, networking registration and dispatch, and NeoForge-specific compatibility and mixins. |
| [`api/`](api) | Separately published Java API with no Minecraft or JDA dependencies. Both loader distributions bundle the API alongside the implementation in `common`. |
| [`buildSrc/`](buildSrc) | Gradle tasks for generated build constants, localization accessors, and translation updates. |
| [`data/`](data) | Versioned Minecraft item icons and Minecraft locale JSON used by the mod through URLs tied to the Minecraft-version branch. The mod's own language files, emoji data, and UI assets live in [`common/src/main/resources`](common/src/main/resources). |

Run `./gradlew build` from the repository root. The Fabric and NeoForge builds each bundle the shared code, the API, and runtime libraries such as JDA with Shadow, then remap the resulting mod JAR with Loom.

### Entry points and data flow

- **Startup and shutdown.** `DiscordChatModFabric` and `DiscordChatModNeoForge` load configuration, install `DiscordChatApiImpl`, and hook into their loader's server lifecycle. `DiscordChatMod` owns the shared lifecycle and JDA connection. The dedicated server connects on startup. An integrated server connects when opened to LAN, or at singleplayer startup when `connectDiscordInSingleplayer` is enabled. Once JDA is ready, the mod initializes guild contexts, server status, slash commands, and Discord-side account linking. Shutdown tears down those services and the Discord connection.
- **Minecraft → Discord.** `PlayerListMixin` hooks player chat, while `MinecraftEvents` handles game events such as joins, deaths, and advancements. `CommonMessageFormatter` handles player message formatting and `DiscordMessageFormatter` builds Discord-specific event and message output. `DiscordMessageSender` resolves channel targets by category and guild context and sends through the bot or a webhook.
- **Discord → Minecraft.** The JDA listener `DiscordEvents` accepts messages from tracked channels and prepares Minecraft components for text, mentions, attachments, and stickers. `MinecraftMessageSender` delivers them to players. `DiscordEvents` also handles relay to other configured guilds.
- **Minecraft client ↔ server.** Both loader modules register the payloads and bridge them to `PacketHandler`. Shared code sends through `PlatformPacketDistributor` and uses `BigPacketsTransceiver` to split and reassemble large payloads. The game client requests Discord members, custom emoji, and stickers for chat input. Image uploads use a separate payload flow through `ImageTransceiver`. The chat bridge works with the mod installed only on the server. In-chat image rendering, emoji picking, and chat input enhancements require the client mod.
- **Account linking.** `AccountLinking` connects the game and Discord lifecycles to `AccountLinkService`. Minecraft and Discord commands use the same service, which coordinates link codes and persistent storage. The feature classes apply configured behavior such as join requirements, role and nickname synchronization, and notifications.
- **Public API.** `DiscordChatApi` is the entry point for other mods. The implementation in `api_impl` registers channels, resolves routes, applies rate limits, and uses the existing Discord sender. It also exposes connection events and read-only account-link access. See the wiki for dependency setup, registration, and usage examples. [Public API for developers](https://github.com/denisnumb/discord-chat-mod/wiki/Public-API-for-developers)

### Java package reference

In the tables for `common`, `api`, `fabric`, and `neoforge`, package names are relative to `com.denisnumb.discord_chat_mod`. Each table lists the packages declared by the module's Java sources.

#### `common`

| Package | Responsibility |
| --- | --- |
| Base package | Mod lifecycle and JDA connection, Minecraft and client event handlers, and server log relay. |
| `api_impl` | Runtime API implementation, channel registration and routing, rate limits, message delivery, and the linked-account adapter. |
| `chat` | Shared player message formatting, Minecraft component formatting and delivery, and custom chat type registration. |
| `chat.message_part` | Finds and represents parts of chat input for formatting with a message context. |
| `chat.model` | Minecraft message context and death message components. |
| `chat.placeholder` | Chat placeholder definitions and the values used to resolve them. |
| `chat.template` | Typed Minecraft message templates, parameters, and placeholder substitution. |
| `chat_images` | Client image loading and cache, image viewer, and attachment preview and send screen. |
| `chat_images.clipboard` | Reads images from the clipboard on Linux, macOS, and Windows. |
| `chat_images.model` | Static and animated images, dimensions, placeholders, and chat line layout data. |
| `chat_images.utils` | Image processing helpers, including GIF and WebP support. |
| `commands` | Minecraft commands for mentions, stickers, item display, and config reload. |
| `commands.set_avatar` | Avatar URL command and persistent storage for player overrides. |
| `commands.vanilla` | Chat-aware implementations of vanilla commands such as `/say`, `/tellraw`, and `/teammsg`. |
| `compat.permissions` | Permission metadata abstraction and adapters for LuckPerms and FTB Ranks. |
| `compat.vanish` | Shared vanish and player-visibility contract and provider. |
| `compat.webmap` | Supported web map providers for generating coordinate links. |
| `compat.xaero` | Xaero waypoint parsing and waypoint data. |
| `config` | Config loading, editing, defaults, comments, and TOML header formatting. |
| `config.configs` | Config schemas for client and common settings, guilds, formatting, account linking, API, logs, proxy, web maps, and webhooks. |
| `config.core` | Config parameters and builders, section abstractions, and migration support. |
| `discord` | JDA message listener, guild context registry, and server status handling. |
| `discord.chat` | Discord message formatting, channel resolution, and bot and webhook delivery. |
| `discord.chat.model` | Discord message bodies, rendered message variants, and attachments. |
| `discord.chat.template` | Typed Discord text and JSON templates and their parameter definitions. |
| `discord.data_providers` | Discord member, custom emoji, and sticker lookups and client data. |
| `discord.model` | Configured guild contexts, channel categories, and Discord mention and user data. |
| `discord.slash_commands` | Discord slash command registration and dispatch, plus Minecraft command output capture. |
| `discord.slash_commands.permissions` | Permission rules and checks for Discord slash commands. |
| `discord.utils` | Discord mention and URL helpers, request handling, and conversion of embeds to Minecraft components. |
| `emoji` | Unicode emoji data, emoji parsing helpers, and layout and layout caching. |
| `emoji.picker` | Emoji picker popup, catalog and entries, and recently used emoji storage. |
| `gui` | Shared client widgets for chat input buttons, button layout, and player selection. |
| `linking` | Account-link lifecycle, service and listeners, link codes, and persistent link storage. |
| `linking.commands` | Minecraft command for linking a Discord account. |
| `linking.discord` | Discord commands, event listeners, and helpers for account linking. |
| `linking.features` | Guild membership, join gate, whitelist, roles, nicknames, and player notifications. |
| `linking.model` | Account-link records, linking results, role sync direction, and unlink reasons. |
| `locale` | Translation lookup and locale storage, plus generated Minecraft and Discord locale providers. |
| `markdown` | Markdown parsing and preview, conversion between Markdown and Minecraft components, and legacy formatting conversion. |
| `mixin` | Hooks into Minecraft for chat UI, rendering, suggestions, screenshots, login, and command handling. |
| `mixin.chat_style` | Hooks for custom chat types and game-generated messages such as joins, leaves, deaths, and advancements. |
| `network` | Shared packet handlers, payload splitting and reassembly, and the loader-specific dispatch interface. |
| `network.emoji` | Requests and multipart responses for Discord custom emoji data. |
| `network.image` | Multipart image transfers between game client and server, including server-side forwarding. |
| `network.image.model` | Image payload data, recipient target types, and target serialization. |
| `network.mentions` | Requests and multipart responses for Discord mention suggestions. |
| `network.sticker` | Requests and multipart responses for Discord sticker data. |
| `utils` | Shared helpers for Minecraft components, names, text and colors, item display, icons, and player avatars. |

#### `api`

| Package | Responsibility |
| --- | --- |
| `api` | Public entry point and contracts for mod handles, channels, messages and attachments, delivery results, bot connection state, and linked accounts. |
| `api.spi` | Installs the runtime implementation and coordinates callbacks waiting for API availability. |

#### `fabric`

| Package | Responsibility |
| --- | --- |
| `fabric` | Fabric entry point, configuration and locale initialization, and server lifecycle registration. |
| `fabric.client` | Fabric client entry point and client networking setup. |
| `fabric.compat.vanish` | Fabric adapter and Melius Vanish integration. |
| `fabric.network` | Fabric payload registration, receiver handlers, and distribution. |

#### `neoforge`

| Package | Responsibility |
| --- | --- |
| `neoforge` | NeoForge entry point, initialization, and event bus hooks for server lifecycle and command registration. |
| `neoforge.compat.vanish` | NeoForge adapter and Vanishmod integration. |
| `neoforge.mixin` | NeoForge-specific hooks for the chat edit box and screenshot handling. |
| `neoforge.mixin.compat` | Hook into Vanishmod's player vanish handling. |
| `neoforge.network` | NeoForge payload registration, receiver handlers, and distribution. |

#### `buildSrc` and tests

| Package or source set | Responsibility |
| --- | --- |
| `com.denisnumb.buildtools` | Gradle tasks that fill missing translations and generate version constants and typed localization accessors. |
| `com.denisnumb.buildtools.translation` | Translation providers, language-file handling, and protection for placeholders and formatting during machine translation. |
| `common/src/test/java` (unnamed package) | JUnit bootstrap scaffold for initializing Minecraft in tests. |

### Where to make changes

- Add shared behavior to `common` and reuse the formatter, sender, service, or packet handler that already owns it. Put loader event registration and loader-specific APIs in the corresponding platform module.
- For chat changes, trace the direction first. Minecraft component templates live in `chat.template`, while Discord text and JSON templates live in `discord.chat.template`. Keep both paths in mind when changing shared formatting.
- For new network features, define the payload and shared handling in `common`, register it on both loaders, and keep client classes out of dedicated-server execution paths.
- For config changes, update the schema under `config.configs` and use the existing migration support when changing a persisted key. For API changes, keep the published contracts in `api` and the JDA and Minecraft implementation in the `api_impl` package of `common`.
- When changing a mixin, check the relevant `*.mixins.json` in both loader modules. Their lists determine which hooks load and which are client-only.

## 🧪 Testing
- Make sure that the added/fixed functionality works correctly and does not break existing mod functions.
- Make sure the mod starts and works correctly on both the server and client side **not only in the IDE, but also in the actual working environment**

## 💡 Code Style
- Use clear variable and function names
- Follow the existing codestyle and project architecture principles.
- If a class contains a lot of functions, it might be worth splitting it into several separate files.
- If a package contains many files, it may be worth separating some of the classes into one common subpackage.
- Format code before PR

## 🌍 Localization
- Add new localization keys **only to `en_us.json`**. Run `./gradlew :common:fillMissingTranslations` to machine-translate them into every other lang file and inserts them in the same place as in `en_us.json`. Existing translations are never overwritten, so feel free to fix auto-translated strings by hand.
- To add a new language, create an empty `xx_yy.json` (`{}`) next to `en_us.json` and run `./gradlew :common:fillMissingTranslations`.
- `./gradlew :common:fillMissingTranslations --check` only lists missing keys. Settings (`locale.*`) are in `gradle.properties`.

---

# Mod update for the new version of the game

The following flowchart is currently in use:

1. Clone the current branch for the latest version of the game.
   
3. In the root `gradle.properties` file, change the following values ​​to match the version you want to port the mod to:
    - `minecraft_version`
    - `fabric_loader_version`
    - `fabric_api_version`
    - `neoforge_version`
      
4. In the root `build.gradle` file, in the `plugins` dependency specification (at the very top of the file), change the version of `dev.architectury.loom` to the current version.
   
5. Try building the project to update all dependencies and mappings. If you try to build with them, you'll get compatibility errors between the old version and the new one.
  
6. Fix all compatibility errors to preserve the mod's functionality.

- ℹ️ Compatibility errors are most likely to occur in classes that interact with the game's `net.minecraft.*` classes. When upgrading to a new version of Minecraft, the names and signatures of classes and methods often change, and sometimes some classes may be removed. Almost all changes are usually detailed here: https://docs.neoforged.net/primer/docs/
  
- ⚠️ When upgrading, it's important to test the full functionality of each Mixin class (classes in all `mixin` packages). If necessary, rewrite the implementation of functionality to reflect changes in the original game classes.
  
6. Ensure that all conditions in the `#Testing` section of this guide are met.
  
7. Submit a Pull Request to create a new branch in the original repository named after the Minecraft version to which the mod was ported.

ℹ️ Following this scheme is optional if you have a more convenient and practical way to upgrade to the new version.

---

## 📄 License
By submitting code, you agree that it will be distributed under the current project license.
