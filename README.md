# Discord & Chat Images

Connect Minecraft and Discord with two-way chat, customizable messages, and images directly in Minecraft chat.

<a href="https://www.curseforge.com/minecraft/mc-mods/discord-chat-connect/files">
  <img src="https://custom-icon-badges.demolab.com/badge/CurseForge-Download-orange?logo=curseforge&logoColor=white" height="40" alt="Download on CurseForge">
</a>
<br>
<a href="https://modrinth.com/mod/discord-chat-connect/versions">
  <img src="https://custom-icon-badges.demolab.com/badge/Modrinth-Download-1bd96a?logo=modrinth&logoColor=white" height="40" alt="Download on Modrinth">
</a>

Install the mod on the Minecraft server for the chat bridge. Players can also install it on their clients to display images in chat, share screenshots, and use emoji and mention suggestions.

## Quick start

1. Download the build that matches your Minecraft version and mod loader. Put the JAR in the server's `mods` folder.
2. Create and invite a Discord bot if needed. See the [Discord bot setup guide](https://github.com/denisnumb/discord-chat-mod/wiki/Quick-Start).
3. Start the Minecraft server once to generate the config, then stop it.
4. Open `config/discord_chat_mod-common.toml`. Set `discordBotToken` and fill in `guildId` and `defaultChannelId` in the `[[guilds]]` section.
5. Start the server again, and everything is ready for the game!

> [!TIP]
> Enable Developer Mode in Discord under **User Settings → Advanced** to copy server and channel IDs from their context menus.

> [!IMPORTANT]
> Keep the bot token private. Remove it before sharing your config or screenshots of your settings.

### Configuration builder

Use the [online Configuration Builder](https://denisnumb.github.io/discord-chat-mod-config-builder/) to create a configuration or import and edit existing `discord_chat_mod-common.toml` and `discord_chat_mod-client.toml` files. Export the TOML files and put them in the `config` folder of the server or client you are configuring.

## Features

### Server features

- **Two-way chat and multiple Discord servers.** Relay chat between Minecraft and Discord and route message categories to different channels.
- **Chat customization.** Set message templates for Minecraft and Discord, use Markdown and colored text, and optionally send to Discord through webhooks.
- **Server activity.** Share joins, leaves, advancements and deaths. Show server status in a pinned message and the bot's presence.
- **Account linking.** Link Minecraft and Discord accounts and configure role or nickname sync, guild membership requirements, and whitelist behavior.
- **Commands.** Use `/mention` and `/send_sticker` from Minecraft. Configure Discord slash commands and their permissions.
- **Public API.** Let other mods send messages, embeds, and attachments through the configured Discord bot and read linked accounts.

<details>
<summary>Two-way chat and multiple Discord servers</summary>

**Two-way chat**

![Relayed messages in Minecraft chat](https://github.com/user-attachments/assets/41d2ef05-8eac-4af2-9e8e-dce7f94f9d67)

![Relayed messages in Discord](https://github.com/user-attachments/assets/dc89d6c8-d9ba-4dee-9d92-afe14214b6f6)

**Multi-server relay**

![Minecraft chat in a multi-server Discord setup](https://github.com/user-attachments/assets/c10aaee2-7117-4d1f-8904-bbd1961b1ade)

![Relayed messages in the first Discord server](https://github.com/user-attachments/assets/cadba07b-9b9e-4487-82bb-1cce8a01ccb3)

![Relayed messages in the second Discord server](https://github.com/user-attachments/assets/48cc41b2-a1bf-4d53-8566-dd08cacec2b7)

</details>

<details>
<summary>Message templates, Markdown, and webhook mode</summary>

**Minecraft chat templates**

![Customized Minecraft chat messages](https://github.com/user-attachments/assets/6789a9c2-c817-45dd-b635-4c8e0eddae7f)

![Another Minecraft chat customization example](https://github.com/user-attachments/assets/ffc80931-64a8-40b0-8030-73cbbb87bbd6)

**Markdown in Minecraft chat**

![Markdown formatting in Minecraft chat](https://github.com/user-attachments/assets/04505f09-6cce-4f44-aa47-c5a775a586fb)

**Bot and webhook messages**

<img width="291" height="70" alt="Discord chat message sent by the bot" src="https://github.com/user-attachments/assets/c9e589b4-12a2-4388-a01b-64ff001ed035" />

<img width="247" height="68" alt="Discord chat message sent through a webhook" src="https://github.com/user-attachments/assets/61a01cd9-b40d-407d-88e3-f94023b819be" />

</details>

<details>
<summary>Status, advancements, and death messages</summary>

![Pinned Minecraft server status in Discord](https://github.com/user-attachments/assets/0a799918-0522-4031-841c-865b48a6a161)

![Minecraft server status in the bot presence](https://github.com/user-attachments/assets/c8d36abf-3e77-450d-b82b-1ea296227d84)

![Minecraft advancement notification in Discord](https://github.com/user-attachments/assets/f4523142-f88e-44ea-8544-05b75cc554a0)

![Another Minecraft advancement notification in Discord](https://github.com/user-attachments/assets/cc4e6dd1-52bf-4d27-8e17-ac38786c494f)

![Minecraft event notification in Discord](https://github.com/user-attachments/assets/5a5dd58a-014d-429a-a9c6-132cc70d008b)

</details>

<details>
<summary>Mention and sticker commands</summary>

![Demonstration of the mention command](https://github.com/user-attachments/assets/c9eefdad-e838-48be-95d7-921a2d83f6a1)

![Mention command example in Minecraft](https://github.com/user-attachments/assets/9bbfbd84-cd6b-4343-b502-8af9989c2331)

![Sticker command example](https://github.com/user-attachments/assets/32f5849c-659d-486e-bd7b-ae57bf9488ea)

</details>

### Client features

- **Images in chat.** View images, animated GIFs, and Discord stickers.
- **Screenshot sharing.** Share a screenshot using the button in Minecraft chat.
- **Chat input.** Type `@` for Discord member suggestions or `:` for emoji, or open the emoji picker from the chat input. The client also shows a live formatting preview and sticker previews.

<details>
<summary>Images, GIFs, and Discord stickers in Minecraft chat</summary>

**Discord stickers**

![Discord sticker displayed in Minecraft chat](https://github.com/user-attachments/assets/614ca97a-d132-4139-83a0-df09487ce344)

![Another Discord sticker displayed in Minecraft chat](https://github.com/user-attachments/assets/5fd9db85-113a-48e6-b6a1-defe50beaebd)

**Animated GIFs and multiple images**

![Animated GIF playing in Minecraft chat](https://github.com/user-attachments/assets/b95fbb85-910e-4fce-86e9-9da0ef0984f5)

![Several images displayed in one chat message](https://github.com/user-attachments/assets/38aa0f32-d228-4820-93f5-d63854f5139c)

![Demonstration of multiple images in Minecraft chat](https://github.com/user-attachments/assets/0309898b-e66b-475b-9b8e-4a079aceb38c)

</details>

<details>
<summary>Screenshot sharing</summary>

![Screenshot sharing controls in Minecraft](https://github.com/user-attachments/assets/d6cbe85b-744b-4ce8-ab86-31d2d4622ec9)

![Screenshot sharing workflow in Minecraft](https://github.com/user-attachments/assets/06ae57e0-cdd6-4a77-bac2-cf583ed5e16e)

![Screenshot sharing result](https://github.com/user-attachments/assets/c8f3c4fd-4c00-4dca-b226-cfdd5260804c)

![Demonstration of screenshot sharing](https://github.com/user-attachments/assets/5b63a459-2bcf-4b3e-bea8-1250d8112033)

</details>

<details>
<summary>Mention suggestions and emoji picker</summary>

**Mention suggestions**

![Discord mention autocomplete in Minecraft chat](https://github.com/user-attachments/assets/5c8fcd9d-9a8c-4d3b-9778-494ad952cfd9)

![Discord user suggestions in the chat input](https://github.com/user-attachments/assets/8d2c8bc4-d6bd-4bdb-bd7b-0dc40099bdfa)

**Emoji**

<img width="330" height="420" alt="Screenshot 2026-12-08 215508" src="https://github.com/user-attachments/assets/2f8baf8d-c540-43c6-9202-e5e56f2ac851" />
<img width="330" height="420" alt="Screenshot 2026-12-08 215524" src="https://github.com/user-attachments/assets/9f90bf99-c35a-4cfc-80bf-b69f807482de" />

![Emoji autocomplete in the Minecraft chat input](https://github.com/user-attachments/assets/eedc957e-f505-48e2-ab99-548d53f4ded4)

<img width="355" height="292" alt="Emoji picker in Minecraft" src="https://github.com/user-attachments/assets/98c9c127-fc98-4b42-85a1-7508a9a2e164" />

</details>

### Singleplayer and LAN

The integrated Minecraft server can connect to Discord when you open your world to LAN. To connect as soon as you enter singleplayer, enable `connectDiscordInSingleplayer` in the common config. The integrated server closes when the host leaves the world.

<details>
<summary>Local session example</summary>

![Local Minecraft session example](https://github.com/user-attachments/assets/5696c2cf-baf1-4b57-bc8e-ab192de2dc7f)

</details>

## Integrations and compatibility

These mods are optional. Check their downloads for your Minecraft version and loader.

| Integration | What it does |
| --- | --- |
| [Vanishmod](https://www.curseforge.com/minecraft/mc-mods/vanishmod) and [Melius Vanish](https://www.curseforge.com/minecraft/mc-mods/meliusvanish) | Respect vanished players' visibility when relaying events and displaying server information. |
| [LuckPerms](https://www.curseforge.com/minecraft/mc-mods/luckperms) and FTB Ranks ([Fabric](https://www.curseforge.com/minecraft/mc-mods/ftb-ranks-fabric) · [NeoForge](https://www.curseforge.com/minecraft/mc-mods/ftb-ranks-forge)) | Use player prefixes and suffixes in chat templates and permission groups for Discord role sync. |
| [Xaero's Minimap](https://www.curseforge.com/minecraft/mc-mods/xaeros-minimap) | Format shared waypoints as readable text in Discord. With a web map configured, waypoint coordinates can link to [BlueMap](https://www.curseforge.com/minecraft/mc-mods/bluemap), [Dynmap](https://www.curseforge.com/minecraft/mc-mods/dynmapforge), or [squaremap](https://www.curseforge.com/minecraft/mc-mods/squaremap). |

The mod is also compatible with [Emojiful](https://www.curseforge.com/minecraft/mc-mods/emojiful), [Styled Chat](https://www.curseforge.com/minecraft/mc-mods/styled-chat), and [Chat Animation](https://www.curseforge.com/minecraft/mc-mods/chatanimation). For Emojiful, enable `emojifulCompatibility` in the client config to hide this mod's emoji picker and attachment buttons.

## Documentation

| Topic | Guide |
| --- | --- |
| Connect multiple Discord servers and route messages to channels | [Discord Server Configuration](https://github.com/denisnumb/discord-chat-mod/wiki/Discord-server-configuration) |
| Configure linking, roles, nicknames, and access rules | [Account Linking](https://github.com/denisnumb/discord-chat-mod/wiki/Account-Linking) |
| Configure message styles and templates | [Minecraft Chat Customization](https://github.com/denisnumb/discord-chat-mod/wiki/Minecraft-Chat-Customization) · [Discord Chat Customization](https://github.com/denisnumb/discord-chat-mod/wiki/Discord-Chat-Customization) · [Markdown and colored text](https://github.com/denisnumb/discord-chat-mod/wiki/Markdown-and-colored-text) |
| Set up webhook delivery | [Webhook mode](https://github.com/denisnumb/discord-chat-mod/wiki/Webhook-mode) |
| Configure API channels, rate limits, and mentions | [Public API for administrators](https://github.com/denisnumb/discord-chat-mod/wiki/Public-API) |
| Use the API in another mod | [Public API for developers](https://github.com/denisnumb/discord-chat-mod/wiki/Public-API-for-developers) |

## Support and contributing

- For setup examples and configuration details, see the [wiki](https://github.com/denisnumb/discord-chat-mod/wiki).
- To report a bug, ask a question, or request a feature, use [GitHub Issues](https://github.com/denisnumb/discord-chat-mod/issues/new/choose).
- To work on the mod, start from the repository's default branch and read [CONTRIBUTING.md](CONTRIBUTING.md) for the architecture and contribution guidelines.

## Credits

Emoji graphics are [Twemoji](https://github.com/discord/twemoji) as modified by Discord, licensed under [CC-BY 4.0](https://creativecommons.org/licenses/by/4.0/). Emoji names and categories come from Discord's emoji picker data ([@emoji-platform-data/discord](https://www.npmjs.com/package/@emoji-platform-data/discord), [discord-emoji](https://www.npmjs.com/package/discord-emoji)).

## MineUniverse Approve
```
MU-AEA21A01
```
