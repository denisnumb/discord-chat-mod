package com.denisnumb.discord_chat_mod.config;

import com.denisnumb.discord_chat_mod.chat.template.MessageTypes;
import com.denisnumb.discord_chat_mod.chat.template.TemplatePlaceholder;
import com.denisnumb.discord_chat_mod.discord.chat.template.TemplateTypes;

import java.util.Set;
import java.util.stream.Collectors;

import static com.denisnumb.discord_chat_mod.chat.template.TemplateParameter.*;
import static com.denisnumb.discord_chat_mod.config.ConfigDefaults.*;

public final class ConfigComments {
    private ConfigComments() {}

    static final String CONFIG_BUILDER_URL = "https://denisnumb.github.io/discord-chat-mod-config-builder/";
    static final String WIKI_URL = "https://github.com/denisnumb/discord-chat-mod/wiki";

    public static final String CONFIG_HEADER_TEMPLATE = """
            Discord & Chat Images %s Configuration

            Config Builder: %s
            Use the web editor to make changes to this file.

            Wiki: %s
            See setup guides, examples, and configuration details.
            """;

    public static String joinParameters(Set<TemplatePlaceholder> parameters) {
        return parameters.stream()
                .map(TemplatePlaceholder::toString)
                .collect(Collectors.joining(", "));
    }

    public static final String DISCORD_BOT_TOKEN_COMMENT = """
                     Bot access token\
                    
                     [!] Make sure all Privileged Gateway Intents are enabled on https://discord.com/developers/applications/<your_app_id>/bot\
                    
                     [!] Make sure the bot has the following permissions on the server:\
                    
                     [!] - VIEW_CHANNEL\
                    
                     [!] - MESSAGE_SEND\
                    
                     [!] - MESSAGE_SEND_IN_THREADS\
                    
                     [!] - MESSAGE_EMBED_LINKS\
                    
                     [!] - MESSAGE_ATTACH_FILES\
                    
                     [!] - PIN_MESSAGES\
                    
                     [!] - MESSAGE_HISTORY\
                    """;

    public static final String MOD_LOCALE_COMMENT = " Mod locale";

    public static final String UTC_OFFSET_HOURS_COMMENT
            = """
             The offset of the current time from UTC in hours.\

             Used to generate timestamps for message style configurations.\
            """;

    public static final String ENABLE_BOT_PRESENCE_STATUS_COMMENT
            = """
             If true, the bot's Discord presence (custom status) will display the current online player count, e.g. "Online: 3/20".\

             Set to false to disable the presence status entirely (the bot will appear without a custom status).\
            """;

    public static final String MENTION_BOTS_COMMENT
            = """
             If true, Discord bots are included in the @-autocomplete shown in Minecraft chat and can be mentioned from the server.\

             Set to false to hide bots from the autocomplete and stop resolving "@botname" in player messages into a Discord mention.\
            """;

    public static final String CONNECT_DISCORD_IN_SINGLEPLAYER_COMMENT
            = " If \"true\", the Discord bot connects as soon as a singleplayer world is loaded, without requiring \"Open to LAN\"";

    public static final String PERMISSIONS_PROVIDER_COMMENT
            = """
             Source of player prefixes/suffixes ({prefix} and {suffix} style parameters) and of player groups (role synchronization of accountLinking).\

             Allowed values:\

             "auto" — LuckPerms if it is installed, otherwise FTB Ranks if it is installed, otherwise disabled\

             "luckperms" — LuckPerms groups; prefix and suffix are taken from LuckPerms meta (& color codes and &#RRGGBB are supported)\

             "ftbranks" — FTB Ranks: a "group" is a rank ID (only ranks players are added to, not ranks with conditions).\

                          Prefix and suffix are the text before and after {name} in the ftbranks.name_format node, e.g. "&bVIP {name}".\

                          Note: FTB Ranks already applies ftbranks.name_format to the {player} display name\

             "none" — disabled\

             Without LuckPerms or FTB Ranks the {prefix}/{suffix} parameters are empty and role synchronization does not work.\

             Note: the vanilla {player} display name already contains the scoreboard team prefix/suffix\
            """;

    // =================================================================================================================
    //                                              LOGS CONFIG COMMENTS
    // =================================================================================================================

    public static final String LOGS_SECTION_COMMENT = String.format(
            """
             Control Discord message logging, in-game error notifications, and forwarding server logs and player commands.\

             See also: %s\
            """,
            WIKI_URL + "/Discord-errors-in-Minecraft-chat"
    );

    public static final String LOG_DISCORD_MESSAGES_COMMENT = " Do logging to the server console messages from discord";

    public static final String LOG_DISCORD_ERRORS_TO_SERVER_CHAT_COMMENT = " Notify about internal Discord interaction errors in the server's in-game chat";

    public static final String DISCORD_ERRORS_CHAT_PLAYER_SELECTOR_COMMENT
            = " If logDiscordErrorsToServerChat=true, then the errors in the chat will be seen by players with the specified selector" +
            "\n By default, \"@a\" — all players. You can specify a specific nickname or attribute, for example, \"@a[tag=admin]\"";

    public static final String SERVER_LOGS_TO_DISCORD_ENABLED_COMMENT
            = """
             Enable sending server logs to Discord\
            
             [!] When enabling, you must also specify a serverLogsChannelId in the guilds section\
            """;

    public static final String SERVER_LOGS_TO_DISCORD_LOGGING_LEVEL_COMMENT
            = " The minimum level of logs that will be sent to Discord.\n Possible values: ERROR, WARN, INFO";

    public static final String SERVER_LOGS_PATTERN_COMMENT
            = """
             Log4j pattern for formatting server logs sent to Discord.\

             Common placeholders: %d{HH:mm:ss} (time), %t (thread), %level (level), %logger{1} (class), %msg (message), %n (newline)\

             Example (clean): "[%d{HH:mm:ss}] %msg%n"\

             Example (verbose): "[%d{HH:mm:ss}] [%t/%level] (%logger{1}) %msg%n"\
            """;

    public static final String COMMAND_LOG_ENABLED_COMMENT
            = """
             Enable logging of commands executed by players to a Discord channel (Guild defaultChannel by default).\

             Command log channel can be overridden for each guild in the guilds.channelOverrides section.\

             Only commands from players whose permission level is at least commandLogMinPermissionLevel are logged.\
            """;

    public static final String COMMAND_LOG_MIN_PERMISSION_LEVEL_COMMENT
            = " Minimum permission level required for a player's commands to be logged (0-4)." +
            "\n 0 = all players, 2 = operators (default), 3 = admins, 4 = owners.";

    public static final String COMMAND_LOG_IGNORED_COMMANDS_COMMENT
            = """
             Comma-separated list of root command names to skip (without the leading /).\
            
             Matching is case-insensitive. Example: ["msg", "tell", "w", "help", "list"]\
            
             Leave blank to log every command that passes the permission level filter.\
            """;

    // =================================================================================================================
    //                                          DISCORD GUILD CONFIG COMMENTS
    // =================================================================================================================

    public static final String GUILDS_SECTION_COMMENT = String.format(
            """
             Connect Discord guilds and choose the channels used for messages, logs, and commands.\
             Copy the entire [[guilds]] block to connect another guild.\

             Wiki: %s\
            """,
            WIKI_URL + "/Discord-server-configuration"
    );

    public static final String GUILD_ID_COMMENT = " Discord guild ID. All channels in this block belong to this guild.";

    public static final String DEFAULT_CHANNEL_ID_COMMENT
            = " Discord channel ID for messaging with MineCraft\n [!] Make sure the bot has access to the channel and all the permissions listed above.";

    public static final String SERVER_LOGS_CHANNEL_ID_COMMENT
            = " Discord channel ID for logs from Minecraft Server console\n Leave blank if you don't want to send server logs to this guild.";

    public static final String ENABLE_PINNED_STATUS_MESSAGE_COMMENT = " Create a pinned message with the current server status and player list";

    public static final String ENABLE_SLASH_COMMANDS_COMMENT
            = " If true, slash commands will be enabled for this guild (/list, /uptime, /tps, /cmd)";

    // =================================================================================================================
    //                                        SLASH COMMAND PERMISSIONS COMMENTS
    // =================================================================================================================

    public static final String SLASH_COMMAND_PERMISSIONS_DEFAULT_COMMENT
            = """
             Permissions for executing server commands via the /cmd slash command.\

             By default, /cmd is denied for everyone. To grant access, add sections for Discord roles (see the example below).\

             Wiki: %s\
            """.formatted(WIKI_URL + "/Discord-server-configuration#slash-command-permissions");

    public static final String SLASH_COMMAND_PERMISSIONS_EXAMPLE_ROLE_COMMENT
            = """
             Role-specific permission overrides. Replace "ExampleRole" with a role name or role ID.\
    
             You can define multiple sections like this for different roles.\

             If a user has several roles listed here, for each command the highest role (by Discord role order) that allows or denies it decides.\

             To set permissions for all members regardless of their roles, add a section named "@everyone". It has the lowest priority.\
            """;

    public static final String SLASH_COMMAND_PERMISSIONS_EXAMPLE_ROLE_ALLOW_COMMENT
            = """
             List of /cmd server commands allowed for this role.\
    
             Use ["*"] to allow all commands, or specify command names like ["ban", "kick"].\
    
             Everything not listed here is denied automatically.\
            """;

    public static final String SLASH_COMMAND_PERMISSIONS_EXAMPLE_ROLE_DENY_COMMENT
            = """
             List of /cmd server commands denied for this role.\
    
             Deny takes priority over allow. A command present in both lists will always be denied.\
    
             In most cases this can be left empty, since unlisted commands are already denied.\
    
             Deny is mainly useful to restrict command list when allow = ["*"].\
            """;

    // =================================================================================================================
    //                                            ACCOUNT LINKING COMMENTS
    // =================================================================================================================

    public static final String ACCOUNT_LINKING_SECTION_COMMENT
            = """
             Linking of Minecraft accounts with Discord accounts.\

             How to link: the player runs /discord link in the game and gets a one-time code, then enters /link code:<code> in Discord.\

             A Minecraft account is linked to a Discord account (not to a member of a particular guild), so linking works in every guild from the [[guilds]] list.\

             The linked role, nicknames and role synchronization are configured for each guild in its [guilds.accountLinking] section.\

             Discord commands /link and /unlink are registered in every guild from the [[guilds]] list, regardless of the guild's enableSlashCommands value.\

             In-game commands: /discord link, /discord unlink, /discord status,\

             /discord admin unlink <player> and /discord admin info <player> (for operators; from Discord they are available via /cmd).\

             Wiki: %s\
            """.formatted(WIKI_URL + "/Account-Linking");

    public static final String ACCOUNT_LINKING_ENABLED_COMMENT = " Enable linking Minecraft accounts to Discord accounts.";

    public static final String ACCOUNT_LINKING_USE_DISCORD_DISPLAY_NAME_COMMENT
            = String.format("""
             Show the linked account's Discord display name in Minecraft and in %s message templates.\

             Uses the server nickname when one Discord server is connected and the member is available.\

             Otherwise uses the global display name, falling back to the Discord username.\

             Keeps existing name formatting and custom nicknames set by other mods.\
            """, PLAYER);

    public static final String ACCOUNT_LINKING_USE_DISCORD_ROLE_COLOR_COMMENT
            = """
             Color the minecraft player's display name using their highest colored role on Discord.\

             Uses the first configured Discord server the linked account belongs to.\

             Existing name colors take priority. If the role has no color, the message template can set one.\
            """;

    public static final String ACCOUNT_LINKING_LINK_CODE_TTL_SECONDS_COMMENT
            = " How long the one-time link code is valid, in seconds.";

    public static final String ACCOUNT_LINKING_MAX_ACCOUNTS_PER_DISCORD_USER_COMMENT
            = " Maximum number of Minecraft accounts that can be linked to one Discord account.";

    public static final String ACCOUNT_LINKING_UNLINK_ON_GUILD_LEAVE_COMMENT
            = """
             If true, accounts are unlinked when the Discord user is no longer a member of any guild from the [[guilds]] list\

             (left, was kicked or banned). Leaving one of several guilds does not unlink the account.\

             Users who left while the server was offline are unlinked on the next Discord connection.\
            """;

    public static final String ACCOUNT_LINKING_WHITELIST_LINKED_PLAYERS_COMMENT
            = """
             If true, the server whitelist is managed by account linking. The whitelist itself must be enabled on the server\

             - the player is added to the whitelist after linking and removed when the account is unlinked (including leaving the guilds)\

             - a player who is not whitelisted and not linked sees a link code instead of the "not whitelisted" message (dedicated server only)\

             Players added manually (/whitelist add <name>, also from Discord via /cmd) can join without linking.\
            """;

    public static final String ACCOUNT_LINKING_ROLE_SYNC_DIRECTION_COMMENT
            = """
             Synchronization of Discord roles with player groups (LuckPerms groups or FTB Ranks ranks, see permissionsProvider).\

             Roles are mapped to groups in the [guilds.accountLinking.roleSyncMapping] section of each guild.\

             Roles and groups are mirrored: a role added/removed in any guild or a group added/removed in the game\

             is added/removed everywhere - on all linked accounts of the user and in all guilds where the group is mapped.\

             A guild without roleSyncMapping is not affected.\

             This setting sets the primary side, the source of truth on full synchronization (server start, Discord connection,\

             config reload, player join, joining/leaving a guild): changes made on the other side while the server was stopped\

             or the bot was disconnected are reverted. A new link merges both sides (nothing is removed).\

             Allowed values:\

             "DISCORD_TO_MINECRAFT" — a group is given if the user has its role in at least one guild. On unlinking the groups are removed from the account\

             "MINECRAFT_TO_DISCORD" — a role is given if at least one linked account has its group. On unlinking the roles follow the remaining accounts\

             [!] Everyone who can manage the mapped roles in any of the guilds or edit player groups can give the privilege everywhere.\
            """;


    // =================================================================================================================
    //                                         GUILD ACCOUNT LINKING COMMENTS
    // =================================================================================================================

    public static final String GUILD_ACCOUNT_LINKING_COMMENT
            = """
             Account linking settings for this guild (used if accountLinking.enabled = true).\

             [!] linkedRole and roleSyncMapping require the Manage Roles permission, nicknameSync requires Manage Nicknames.\

             [!] The bot's highest role must be above the roles it manages.\

             Wiki: %s\
            """.formatted(WIKI_URL + "/Discord-server-configuration#account-linking");

    public static final String GUILD_ACCOUNT_LINKING_LINKED_ROLE_COMMENT
            = """
             Discord role (ID or name) of this guild that is given to members with a linked account and removed when the account is unlinked.\

             You can use it to hide channels from members who have not linked their account yet (in the Discord channel permissions).\

             Leave blank to disable.\
            """;

    public static final String GUILD_ACCOUNT_LINKING_NICKNAME_SYNC_COMMENT
            = """
             If true, the nickname of linked members in this guild is changed according to nicknameTemplate.\

             The nickname is reset when the account is unlinked. The nickname of the guild owner cannot be changed by bots.\
            """;

    public static final String GUILD_ACCOUNT_LINKING_NICKNAME_TEMPLATE_COMMENT = String.format(
            """
             Discord nickname template (max. 32 characters, longer values are cut)\

             Parameters: %s\
            """,
            joinParameters(TemplateTypes.LinkedMemberNickname.BASE_PARAMETERS)
    );

    public static final String GUILD_ACCOUNT_LINKING_ROLE_SYNC_MAPPING_COMMENT
            = """
             Discord role of this guild (ID or name) = player group name. Leave empty to disable role synchronization in this guild.\

             A group mapped in several guilds links their roles: see accountLinking.roleSyncDirection.\

             Only listed roles and groups are changed by the mod. Examples:\

             "123456789012345678" = "vip"\

             "Moderator" = "moderator"\

             One role per group: a role or a group cannot be listed twice in the same guild (such entries are ignored).\

             Roles managed by integrations (Server Booster, bot roles) cannot be given or removed by the bot\

             and are synchronized only from Discord to Minecraft.\

             Requires LuckPerms or FTB Ranks.\
            """;

    // =================================================================================================================
    //                                              WEBHOOK MODE COMMENTS
    // =================================================================================================================

    public static final String WEBHOOK_MODE_SECTION_COMMENT = String.format(
            """
             Send server and player messages via Discord webhooks and customize their names and avatars.\

             Wiki: %s\
            """,
            WIKI_URL + "/Webhook-mode#webhook-mode-configuration"
    );

    public static final String ENABLE_WEBHOOK_MODE_COMMENT
            = """
             If true, server and player messages will be sent in webhook mode.\
            
             [!] The bot must have Manage Webhooks permission\
            """;

    public static final String WEBHOOK_SERVER_NAME_COMMENT = " Webhook name for displaying server messages";

    public static final String WEBHOOK_SERVER_AVATAR_URL_COMMENT
            = " Avatar url for the webhook for displaying server messages" +
            "\n Leave blank to display the connected bot's avatar";

    public static final String ENABLE_SET_AVATAR_URL_COMMAND_COMMENT
            = " If true, then all players will have access to the /set_avatar_url <url> command to set a custom avatar, which will be used instead of the webhookPlayerAvatarUrl parameter." +
            "\n The /remove_avatar_url command will also be available to remove an avatar.";

    public static final String WEBHOOK_PLAYER_AVATAR_URL_COMMENT
            = String.format("""
             Url to get the player's display avatar\

             You can specify a link with dynamic parameters <uuid>, <name> and <texture>, which will be automatically substituted when requesting an image\

             <uuid> - player's UUID\

             <name> - player's nickname\

             <texture> - texture hash from the player's GameProfile (works with skin mods like Fabric Tailor or SkinRestorer that write into the server-side profile). Example: https://mc-heads.net/avatar/<texture>\

             Default: %s\
            """, WEBHOOK_PLAYER_AVATAR_URL_DEFAULT);

    public static final String WEBHOOK_PLAYER_DEFAULT_AVATAR_URL_COMMENT
            = String.format(" Url to get the player's display avatar if dynamic link is invalid" +
            "\n Default: %s", WEBHOOK_PLAYER_DEFAULT_AVATAR_URL_DEFAULT);

    // =================================================================================================================
    //                                              DISCORD PROXY COMMENTS
    // =================================================================================================================

    public static final String DISCORD_PROXY_SECTION_COMMENT
            = " Set an HTTP proxy for connections from the mod to Discord.";

    public static final String PROXY_HOSTNAME_COMMENT
            = " HTTP proxy hostname. Leave blank to connect to Discord without a proxy.";

    public static final String PROXY_USER_COMMENT
            = " Leave blank if no certificate required.";

    // =================================================================================================================
    //                                                WEB MAP COMMENTS
    // =================================================================================================================

    public static final String WEB_MAP_SECTION_COMMENT
            = " Format Xaero's Minimap waypoints sent to Discord and optionally link them to a web map.";

    public static final String FORMAT_XAERO_WAYPOINTS_COMMENT
            = """
             If true, waypoints shared to the chat by Xaero's Minimap ("xaero-waypoint:Home:H:957:65:4616:...") are sent to Discord as readable text:\

             [Overworld] Home (957, 65, 4616)\

             If webMapLinkTemplate is set, the text becomes a link to this place on the web map.\

             The text is set by discordXaeroWaypointStyle in the [discordChatStyle] section.\

             Messages in the game are not changed, so Xaero's Minimap still recognizes shared waypoints.\
            """;

    public static final String WEB_MAP_LINK_TEMPLATE_COMMENT = String.format(
            """
             Link to a place on the web map. Leave blank to send waypoints to Discord without links\

             Parameters: %s\

             Examples:\

             BlueMap: "https://map.example.com/#{world}:{x}:{y}:{z}:200:0:0:0:1:flat"\

             squaremap: "https://map.example.com/?world={world}&zoom=3&x={x}&z={z}"\

             Dynmap: "https://map.example.com/?worldname={world}&mapname=flat&zoom=6&x={x}&y={y}&z={z}"\
            """,
            joinParameters(TemplateTypes.WebMapLink.BASE_PARAMETERS)
    );

    // =================================================================================================================
    //                                                 PUBLIC API COMMENTS
    // =================================================================================================================

    public static final String API_SECTION_COMMENT
            = """
             Public API: other mods can send messages to Discord through this mod.\

             Their channels are set per guild in [guilds.modChannels].\

             Wiki: %s\
            """.formatted(WIKI_URL + "/Public-API");

    public static final String API_ENABLED_COMMENT
            = " If false, messages of other mods are not sent to Discord.";

    public static final String API_DISABLED_MODS_COMMENT
            = " Ids of mods whose messages are not sent to Discord, e.g. [\"mymod\"].";

    public static final String API_MAX_MESSAGES_PER_MINUTE_COMMENT
            = " Maximum number of messages one mod can send per minute. Excess messages are dropped. 0 - unlimited.";

    public static final String API_ALLOW_EVERYONE_MENTIONS_COMMENT
            = " If false, @everyone and @here in messages of other mods never notify anyone, even if the mod allows it.";

    public static final String API_LOG_MESSAGES_COMMENT
            = " If true, every message of other mods is logged to the server console with its result.";

    public static final String MOD_CHANNELS_COMMENT
            = """
             Channels of other mods (public API). Keys are added automatically when a mod registers a channel.\

             Empty: the mod's default (the default channel or disabled, see the comment of the key). -1: disabled.\
            """;

    // =================================================================================================================
    //                                             CHANNEL OVERRIDES COMMENTS
    // =================================================================================================================

    public static final String CHANNEL_OVERRIDES_SECTION_COMMENT = String.format(
            """
             Route individual message types to separate channels in this Discord guild.\

             Wiki: %s\
            """,
            WIKI_URL + "/Discord-server-configuration#channel-overrides"
    );

    public static final String DUPLICATE_MESSAGES_COMMENT
            = " If true, messages will still be sent to the main channel, but will also be duplicated to the specified channels.";

    public static final String PINNED_STATUS_MESSAGE_CHANNEL_ID_COMMENT
            = " Overrides the default channel for pinned server status message. If empty, uses defaultChannelId.";

    public static final String DEATHS_CHANNEL_ID_COMMENT
            = " Overrides the default channel for player death messages. If empty, uses defaultChannelId." +
            "\n Specify \"-1\" to disable sending death messages to Discord";

    public static final String ADVANCEMENTS_CHANNEL_ID_COMMENT
            = " Overrides the default channel for player advancement messages. If empty, uses defaultChannelId." +
            "\n Specify \"-1\" to disable sending player advancement messages to Discord";

    public static final String SERVER_START_STOP_CHANNEL_ID_COMMENT
            = " Overrides the default channel for server started/closed messages. If empty, uses defaultChannelId." +
            "\n Specify \"-1\" to disable sending server started/closed messages to Discord";

    public static final String PLAYER_JOIN_LEAVE_CHANNEL_ID_COMMENT
            = " Overrides the default channel for player join/leave messages. If empty, uses defaultChannelId." +
            "\n Specify \"-1\" to disable sending player join/leave messages to Discord";

    public static final String PLAYER_CHAT_MESSAGES_CHANNEL_ID_COMMENT
            = " Overrides the default channel for messages from players in Minecraft chat. If empty, uses defaultChannelId." +
            "\n Specify \"-1\" to disable sending messages from Minecraft players chat to Discord";

    public static final String IMAGES_CHANNEL_ID_COMMENT
            = " Overrides the default channel for images sent from Minecraft. If empty, uses defaultChannelId." +
            "\n Specify \"-1\" to disable sending images from Minecraft to Discord";

    public static final String TELLRAW_CHANNEL_ID_COMMENT
            = " Overrides the default channel for messages sent using /tellraw @a command. If empty, uses defaultChannelId." +
            "\n Specify \"-1\" to disable sending messages sent using /tellraw @a command to Discord";

    public static final String SAY_CHANNEL_ID_COMMENT
            = " Overrides the default channel for messages sent using /say command. If empty, uses defaultChannelId." +
            "\n Specify \"-1\" to disable sending messages send using /say command to Discord";

    public static final String ME_CHANNEL_ID_COMMENT
            = " Overrides the default channel for messages sent using /me command. If empty, uses defaultChannelId." +
            "\n Specify \"-1\" to disable sending messages send using /me command to Discord";

    public static final String COMMAND_LOG_CHANNEL_ID_COMMENT
            = " Overrides the default channel for logged player commands. If empty, uses defaultChannelId." +
            "\n Specify \"-1\" to disable sending command log messages to Discord";

    // =================================================================================================================
    //                                      MINECRAFT CHAT CUSTOMIZATION COMMENTS
    // =================================================================================================================

    public static final String MINECRAFT_CHAT_STYLE_SECTION_COMMENT = String.format(
            """
             Customize how messages are displayed in Minecraft chat.\
            
             For each format, you can use dynamic parameters specified in the comment above the parameter.\

             Global parameters available for all styles listed below:\

             %s, %s, %s — Hours, minutes, and seconds at the time the message was sent. Example usage: "[%s:%s] <%s> %s"\

             %s, %s, %s, %s — the player's coordinates and dimension name\

             %s, %s — the player's prefix and suffix from the permissions mod (see permissionsProvider). Available wherever the %s parameter is present\

             Wiki: %s\
            """,
            HH, MM, SS,
            HH, MM, PLAYER, MESSAGE,
            X, Y, Z, DIMENSION,
            PREFIX, SUFFIX, PLAYER,
            WIKI_URL + "/Minecraft-Chat-Customization"
    );

    public static final String ENABLE_MINECRAFT_CHAT_CUSTOMIZATION_COMMENT
            = " Enable the custom message styles below.\n [!] Make sure you don't have other chat styling mods installed.";

    public static final String MINECRAFT_CHAT_LINK_COLOR_COMMENT
            = " Color of links in game chat";

    public static final String MINECRAFT_DISCORD_MESSAGES_STYLE_COMMENT = String.format(
            """
            Style for displaying Discord messages in game chat\
           
            Parameters: %s\
           
            Default: "%s"\
           """,
            joinParameters(MessageTypes.DiscordMessage.BASE_PARAMETERS),
            MINECRAFT_DISCORD_MESSAGES_STYLE_DEFAULT
    );

    public static final String MINECRAFT_PLAYER_MESSAGE_STYLE_COMMENT = String.format(
            """
            Chat message from player\
           
            Parameters: %s\
           
            Default: "%s"\
           """,
            joinParameters(MessageTypes.PlayerMessage.BASE_PARAMETERS),
            MINECRAFT_PLAYER_MESSAGE_STYLE_DEFAULT
    );

    public static final String MINECRAFT_PLAYER_JOINED_STYLE_COMMENT = String.format(
            """
            Player joined the game\
           
            Parameters: %s\
           
            Default: "%s"\
           """,
            joinParameters(MessageTypes.PlayerJoined.BASE_PARAMETERS),
            MINECRAFT_PLAYER_JOINED_STYLE_DEFAULT
    );

    public static final String MINECRAFT_PLAYER_LEFT_STYLE_COMMENT = String.format(
            """
            Player left the game\
           
            Parameters: %s\
           
            Default: "%s"\
           """,
            joinParameters(MessageTypes.PlayerLeft.BASE_PARAMETERS),
            MINECRAFT_PLAYER_LEFT_STYLE_DEFAULT
    );

    public static final String MINECRAFT_PLAYER_DEATH_STYLE_COMMENT = String.format(
            """
             Player death message\

             Death messages are composite and contain: Player Name, Cause of Death, Second Entity (optional), Murder Weapon (optional).\

             You can customize them separately using the configuration fields below.\

             Parameters: %s, %s, %s, %s\
            """,
            DEATH_CAUSE,
            PLAYER,
            SECOND_ENTITY,
            ITEM
    );

    public static final String MINECRAFT_PLAYER_ADVANCEMENT_TASK_STYLE_COMMENT = String.format(
            """
            Player has made the advancement\
           
            Parameters: %s\
           
            Default: "%s"\
           """,
            joinParameters(MessageTypes.AdvancementTask.BASE_PARAMETERS),
            MINECRAFT_PLAYER_ADVANCEMENT_TASK_STYLE_DEFAULT
    );

    public static final String MINECRAFT_PLAYER_ADVANCEMENT_GOAL_STYLE_COMMENT = String.format(
            """
            Player has reached the goal\
           
            Parameters: %s\
           
            Default: "%s"\
           """,
            joinParameters(MessageTypes.AdvancementGoal.BASE_PARAMETERS),
            MINECRAFT_PLAYER_ADVANCEMENT_GOAL_STYLE_DEFAULT
    );

    public static final String MINECRAFT_PLAYER_ADVANCEMENT_CHALLENGE_STYLE_COMMENT = String.format(
            """
            Player has completed the challenge\
           
            Parameters: %s\
           
            Default: "%s"\
           """,
            joinParameters(MessageTypes.AdvancementChallenge.BASE_PARAMETERS),
            MINECRAFT_PLAYER_ADVANCEMENT_CHALLENGE_STYLE_DEFAULT
    );

    public static final String MINECRAFT_TEAM_MESSAGE_SENT_STYLE_COMMENT = String.format(
            """
            Team message sent by the player\
           
            Parameters: %s\
           
            Default: "%s"\
           """,
            joinParameters(MessageTypes.TeamMessage.BASE_PARAMETERS),
            MINECRAFT_TEAM_MESSAGE_SENT_STYLE_DEFAULT
    );

    public static final String MINECRAFT_TEAM_MESSAGE_RECEIVED_STYLE_COMMENT = String.format(
            """
            Team message received from any player\
           
            Parameters: %s\
           
            Default: "%s"\
           """,
            joinParameters(MessageTypes.TeamMessage.BASE_PARAMETERS),
            MINECRAFT_TEAM_MESSAGE_RECEIVED_STYLE_DEFAULT
    );

    public static final String MINECRAFT_TELL_MESSAGE_SENT_STYLE_COMMENT = String.format(
            """
            Private message sent by the player using /tell or /msg command\
           
            Parameters: %s\
           
            Default: "%s"\
           """,
            joinParameters(MessageTypes.TellOutgoingMessage.BASE_PARAMETERS),
            MINECRAFT_TELL_MESSAGE_SENT_STYLE_DEFAULT
    );

    public static final String MINECRAFT_TELL_MESSAGE_RECEIVED_STYLE_COMMENT = String.format(
            """
            Private message received from any player who used the /tell or /msg command\
           
            Parameters: %s\
           
            Default: "%s"\
           """,
            joinParameters(MessageTypes.TellIncomingMessage.BASE_PARAMETERS),
            MINECRAFT_TELL_MESSAGE_RECEIVED_STYLE_DEFAULT
    );

    public static final String MINECRAFT_SAY_COMMAND_STYLE_COMMENT = String.format(
            """
            Chat message from player sent using /say command\
           
            Parameters: %s\
           
            Default: "%s"\
           """,
            joinParameters(MessageTypes.PlayerMessage.BASE_PARAMETERS),
            MINECRAFT_SAY_COMMAND_STYLE_DEFAULT
    );

    public static final String MINECRAFT_ME_COMMAND_STYLE_COMMENT = String.format(
            """
            Chat message from player sent using /me command\
           
            Parameters: %s\
           
            Default: "%s"\
           """,
            joinParameters(MessageTypes.PlayerMessage.BASE_PARAMETERS),
            MINECRAFT_ME_COMMAND_STYLE_DEFAULT
    );

    // =================================================================================================================
    //                                      DISCORD CHAT CUSTOMIZATION COMMENTS
    // =================================================================================================================

    public static final String DISCORD_CHAT_STYLE_SECTION_COMMENT = String.format(
            """
             Customize how messages from Minecraft are formatted in Discord.\

             The message format is specified in JSON format. You can remove the parameter from the configuration to get the default value\

             For each format, you can use dynamic parameters specified in the comment above the parameter.\

             Global parameters available for all styles listed below:\

             %s — link to the player's avatar (available wherever the %s parameter is present)\

             %s, %s, %s, %s — the player's coordinates and dimension name (available wherever the %s parameter is present)\

             %s, %s — the player's prefix and suffix from the permissions mod without formatting (available wherever the %s parameter is present)\

             %s — current number of seconds in the system. It's convenient to substitute when using Discord timestamps, for example: <t:%s:R>\

             %s — A string with the current date and time in the format "2025-11-02T10:00:00.000Z". May be useful for embed timestamps.\

             Wiki: %s\
            """,
            PLAYER_AVATAR_URL, PLAYER,
            X, Y, Z, DIMENSION, PLAYER,
            PREFIX, SUFFIX, PLAYER,
            TIMESTAMP, TIMESTAMP,
            DATETIME,
            WIKI_URL + "/Discord-Chat-Customization#about-configuration"
    );

    public static final String DISCORD_PLAYER_MESSAGE_STYLE_COMMENT
            = " Chat message from player\n Parameters: " + joinParameters(TemplateTypes.PlayerMessage.BASE_PARAMETERS);

    public static final String DISCORD_PLAYER_MESSAGE_WEBHOOK_STYLE_COMMENT = String.format(
            """
             Chat message from player (if webhook mode is enabled) \
            
             Parameters: %s\
            """,
            joinParameters(TemplateTypes.PlayerMessage.BASE_PARAMETERS)
    );

    public static final String DISCORD_PLAYER_JOINED_STYLE_COMMENT = String.format(
            """
             Player joined the game\
            
             Parameters: %s\
            """,
            joinParameters(TemplateTypes.PlayerJoined.BASE_PARAMETERS)
    );

    public static final String DISCORD_PLAYER_LEFT_STYLE_COMMENT = String.format(
            """
             Player left the game\
            
             Parameters: %s\
            """,
            joinParameters(TemplateTypes.PlayerLeft.BASE_PARAMETERS)
    );

    public static final String DISCORD_PLAYER_DEATH_CAUSE_STYLE_COMMENT = String.format(
            """
             You can apply Markdown to individual components of the death message using the parameters below.\

             They will ultimately be compiled into the %s substitution parameter, which you can use to form the final message in Discord.\
            """,
            DEATH_MESSAGE
    );

    public static final String DISCORD_PLAYER_DEATH_MESSAGE_STYLE_COMMENT = String.format(
            """
             Player death message (configure parameters above)\

             Parameters: %s\
            """,
            joinParameters(TemplateTypes.DeathMessage.BASE_PARAMETERS)
    );

    public static final String DISCORD_PLAYER_ADVANCEMENT_TASK_STYLE_COMMENT = String.format(
            """
             Player has made the advancement\
            
             Parameters: %s\
            """,
            joinParameters(TemplateTypes.AdvancementTask.BASE_PARAMETERS)
    );

    public static final String DISCORD_PLAYER_ADVANCEMENT_GOAL_STYLE_COMMENT = String.format(
            """
             Player has reached the goal\
            
             Parameters: %s\
            """,
            joinParameters(TemplateTypes.AdvancementGoal.BASE_PARAMETERS)
    );

    public static final String DISCORD_PLAYER_ADVANCEMENT_CHALLENGE_STYLE_COMMENT = String.format(
            """
             Player has completed the challenge\
            
             Parameters: %s\
            """,
            joinParameters(TemplateTypes.AdvancementChallenge.BASE_PARAMETERS)
    );

    public static final String DISCORD_SAY_COMMAND_STYLE_COMMENT = String.format(
            """
             Chat message from player sent using /say command\
            
             Parameters: %s\
            """,
            joinParameters(TemplateTypes.PlayerMessage.BASE_PARAMETERS)
    );

    public static final String DISCORD_ME_COMMAND_STYLE_COMMENT = String.format(
            """
             Chat message from player sent using /me command\
            
             Parameters: %s\
            """,
            joinParameters(TemplateTypes.PlayerMessage.BASE_PARAMETERS)
    );

    public static final String DISCORD_ME_COMMAND_WEBHOOK_STYLE_COMMENT = String.format(
            """
             Chat message from player sent using /me command (if webhook mode is enabled)\
            
             Parameters: %s\
            """,
            joinParameters(TemplateTypes.PlayerMessage.BASE_PARAMETERS)
    );

    public static final String DISCORD_TELLRAW_COMMAND_STYLE_COMMENT = String.format(
            """
             Chat message from send using /tellraw @a command\

             Parameters: %s\
            """,
            joinParameters(TemplateTypes.TellrawMessage.BASE_PARAMETERS)
    );

    public static final String DISCORD_COMMAND_LOG_STYLE_COMMENT = String.format(
            """
             Command executed by a player above the configured permission level\

             Parameters: %s\
            """,
            joinParameters(TemplateTypes.CommandLog.BASE_PARAMETERS)
    );

    public static final String DISCORD_IMAGE_MESSAGE_STYLE_COMMENT = String.format(
            """
             Image from player\
            
             Parameters: %s\
            """,
            joinParameters(TemplateTypes.ImageMessage.BASE_PARAMETERS)
    );

    public static final String DISCORD_IMAGE_MESSAGE_WEBHOOK_STYLE_COMMENT = String.format(
            """
             Image from player (if webhook mode is enabled)\
            
             Parameters: %s\
            """,
            joinParameters(TemplateTypes.ImageMessage.BASE_PARAMETERS)
    );

    public static final String DISCORD_ITEM_DISPLAY_STYLE_COMMENT = String.format(
            """
             Item shown by a player with the /show_item command or the [i] placeholder in a chat message\

             For the [i] placeholder: "content" (if set) replaces [i] in the message text, "embed" (if set) is attached to the message.\

             Parameters: %s\
            """,
            joinParameters(TemplateTypes.ItemDisplay.BASE_PARAMETERS)
    );

    public static final String DISCORD_SERVER_STARTED_MESSAGE_STYLE_COMMENT = String.format(
            """
             Server started message\
            
             Parameters: %s\
            """,
            joinParameters(TemplateTypes.ServerStarted.BASE_PARAMETERS)
    );

    public static final String DISCORD_LOCAL_SERVER_STARTED_MESSAGE_STYLE_COMMENT = String.format(
            """
             Local server started message\
            
             Parameters: %s\
            """,
            joinParameters(TemplateTypes.LocalServerStated.BASE_PARAMETERS)
    );

    public static final String DISCORD_SERVER_CLOSED_MESSAGE_STYLE_COMMENT = String.format(
            """
             Server closed message\
            
             Parameters: %s\
            """,
            joinParameters(TemplateTypes.ServerClosed.BASE_PARAMETERS)
    );

    public static final String DISCORD_PINNED_STATUS_MESSAGE_SERVER_UNAVAILABLE_STYLE_COMMENT = String.format(
            """
             Pinned server status message when server is unavailable\
            
             Parameters: %s\
            """,
            joinParameters(TemplateTypes.PinnedStatusUnavailable.BASE_PARAMETERS)
    );

    public static final String DISCORD_PINNED_STATUS_MESSAGE_SERVER_AVAILABLE_STYLE_COMMENT = String.format(
            """
             Pinned server status message when server is available but there are no players\
            
             Parameters: %s\
            """,
            joinParameters(TemplateTypes.PinnedStatusAvailable.BASE_PARAMETERS)
    );

    public static final String DISCORD_PINNED_STATUS_MESSAGE_PLAYER_LIST_DELIMITER_COMMENT = String.format(
            " The characters separating player nicknames in the %s parameter for the pinned status message style",
            PLAYER_LIST
    );

    public static final String DISCORD_PINNED_STATUS_MESSAGE_PLAYER_LIST_NICKNAME_STYLE_COMMENT = String.format(
            """
             Style of a single nickname in the %s parameter of a pinned status message\
            
             Parameters: %s (counter can be used to number players in order)\
            """,
            PLAYER_LIST,
            joinParameters(TemplateTypes.PlayerListNickname.BASE_PARAMETERS)
    );

    public static final String DISCORD_PINNED_STATUS_MESSAGE_STYLE_COMMENT = String.format(
            """
             Pinned server status message when there are players on the server\
            
             Parameters: %s\
            """,
            joinParameters(TemplateTypes.PinnedStatusOnlinePlayers.BASE_PARAMETERS)
    );

    public static final String DISCORD_GUILD_FORWARDED_MESSAGE_WEBHOOK_USERNAME_STYLE_COMMENT = String.format(
            """
             The webhook username displayed in Discord when forwarding a message from another guild\
            
             Parameters: %s\
            """,
            joinParameters(TemplateTypes.GuildForwardedMessageWebhookUsername.BASE_PARAMETERS)
    );

    public static final String DISCORD_GUILD_FORWARDED_MESSAGE_STYLE_COMMENT = String.format(
            """
              Style of a message forwarded from another guild\
             
              Parameters: %s\
             """,
            joinParameters(TemplateTypes.GuildForwardedMessage.BASE_PARAMETERS)
    );

    public static final String DISCORD_XAERO_WAYPOINT_STYLE_COMMENT = String.format(
            """
             Style of a waypoint shared by Xaero's Minimap in messages sent to Discord (see the [webMap] section)\

             If there is a link to the web map, the whole text becomes a link\

             Parameters: %s\
            """,
            joinParameters(TemplateTypes.SharedWaypoint.BASE_PARAMETERS)
    );

    // =================================================================================================================
    //                                             CLIENT CONFIG COMMENTS
    // =================================================================================================================

    public static final String EMOJIFUL_COMPATIBILITY_COMMENT = """
                     Can be set to "true" for correct compatibility with the Emojiful mod. Enabling this option:\
                    
                     1) Disables Discord Chat Mod's emoji suggestions to avoid conflicts with Emojiful\
                    
                     2) Disables Discord Chat Mod's rendering of custom Discord Emoji\
                    
                     3) Convert emoji sent from Discord to their names. For example, "\uD83D\uDE03" will be converted to ":smiley:"\
                    """;

    public static final String MAX_CHAT_HISTORY_COMMENT = """
                     Maximum number of messages in the chat.\
                    
                     When the number of messages exceeds this value, old messages are automatically deleted.\
                    
                     By default, this value is 100 in the vanilla game.\
                    """;

    public static final String MAX_IMAGE_CACHE_SIZE_COMMENT = """
                     Maximum number of images in the cache.\

                     The image cache stores images sent by players, custom discord emojis and stickers.\

                     If the set limit is exceeded, the least frequently used images will be removed from the cache.\
                    """;

    public static final String IMAGE_LOAD_TIMEOUT_COMMENT = """
                     Maximum time in seconds for establishing a connection and reading data when loading an image via a link.\
                    """;

    public static final String ENABLE_ATTACH_IMAGE_BUTTON_COMMENT
            = " When set to \"true\" it adds a button to the right corner of the chat for selecting and sending an image from your computer.";

    public static final String ENABLE_CLIPBOARD_IMAGE_PASTE_COMMENT
            = " When set to \"true\" it allows pasting images from the clipboard into the chat by pressing Ctrl+V.";

    public static final String ENABLE_EMOJI_PICKER_BUTTON_COMMENT
            = " When set to \"true\" it adds a button to the right corner of the chat that opens a window for searching and inserting emojis and sending Discord stickers.";

    public static final String ENABLE_MARKDOWN_PREVIEW_COMMENT
            = " When set to \"true\", it displays a preview of Markdown styles while typing a message in the chat.";
}
