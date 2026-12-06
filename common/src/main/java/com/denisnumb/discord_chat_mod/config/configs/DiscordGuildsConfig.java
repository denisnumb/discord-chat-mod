package com.denisnumb.discord_chat_mod.config.configs;

import com.denisnumb.discord_chat_mod.api_impl.ApiRegistry;
import com.denisnumb.discord_chat_mod.discord.chat.template.StringTemplate;
import com.denisnumb.discord_chat_mod.discord.chat.template.TemplateTypes;
import com.denisnumb.discord_chat_mod.discord.model.ChannelCategory;
import com.denisnumb.discord_chat_mod.discord.slash_commands.permissions.SlashCommandPermissions;
import com.electronwill.nightconfig.core.CommentedConfig;
import com.mojang.logging.LogUtils;
import org.slf4j.Logger;

import java.util.*;

import static com.denisnumb.discord_chat_mod.config.ConfigComments.*;
import static com.denisnumb.discord_chat_mod.config.ConfigDefaults.*;

public final class DiscordGuildsConfig {
    private DiscordGuildsConfig() {}

    public static final String CATEGORY_KEY = "guilds";

    private static final String GUILD_ID_KEY = "guildId";
    private static final String DEFAULT_CHANNEL_ID_KEY = "defaultChannelId";
    private static final String SERVER_LOGS_CHANNEL_ID_KEY = "serverLogsChannelId";
    private static final String ENABLE_PINNED_STATUS_MESSAGE_KEY = "enablePinnedStatusMessage";
    private static final String ENABLE_SLASH_COMMANDS_KEY = "enableSlashCommands";
    private static final String SLASH_COMMAND_PERMISSIONS_KEY = "slashCommandPermissions";
    private static final String CHANNEL_OVERRIDES_KEY = "channelOverrides";
    private static final String DUPLICATE_MESSAGES_KEY = "duplicateMessages";
    private static final String ACCOUNT_LINKING_KEY = "accountLinking";
    private static final String LINKED_ROLE_KEY = "linkedRole";
    private static final String NICKNAME_SYNC_KEY = "nicknameSync";
    private static final String NICKNAME_TEMPLATE_KEY = "nicknameTemplate";
    private static final String ROLE_SYNC_MAPPING_KEY = "roleSyncMapping";
    private static final String MOD_CHANNELS_KEY = "modChannels";

    private static final String SLASH_COMMAND_PERMISSIONS_EXAMPLE_ROLE_KEY = "ExampleRole";
    private static final String SLASH_COMMAND_PERMISSIONS_ALLOW_KEY = "allow";
    private static final String SLASH_COMMAND_PERMISSIONS_DENY_KEY = "deny";
    private static final String SLASH_COMMAND_PERMISSIONS_EVERYONE_KEY = "@everyone";

    private static final Logger LOGGER = LogUtils.getLogger();
    public static List<DiscordGuildConfig> discordGuildConfigs;

    public record DiscordGuildConfig(
            String guildId,
            String defaultChannelId,
            String serverLogsChannelId,
            boolean duplicateMessages,
            boolean enablePinnedStatusMessage,
            boolean enableSlashCommands,
            Map<String, SlashCommandPermissions> slashCommandPermissions,
            Map<String, String> channelOverrides,
            AccountLinkingGuildConfig accountLinking,
            Map<String, String> modChannels
    ) { }

    public record AccountLinkingGuildConfig(
            String linkedRole,
            boolean nicknameSync,
            StringTemplate<TemplateTypes.LinkedMemberNickname> nicknameTemplate,
            Map<String, String> roleSyncMapping
    ) { }

    public static List<CommentedConfig> load(CommentedConfig commonConfig){
        List<CommentedConfig> guildList = commonConfig.getOrElse(CATEGORY_KEY, getDefaultGuildConfig(commonConfig));
        discordGuildConfigs = new ArrayList<>();

        for (CommentedConfig guildConfig : guildList) {
            String guildId = guildConfig.getOrElse(GUILD_ID_KEY, GUILD_ID_DEFAULT);
            if (discordGuildConfigs.stream().map(DiscordGuildConfig::guildId).toList().contains(guildId))
                continue;

            prepareGuildConfig(guildConfig, guildId);

            String mainChannelId = guildConfig.get(DEFAULT_CHANNEL_ID_KEY);
            String serverLogsChannelId = guildConfig.get(SERVER_LOGS_CHANNEL_ID_KEY);
            boolean enablePinnedStatusMessage = guildConfig.get(ENABLE_PINNED_STATUS_MESSAGE_KEY);
            boolean enableSlashCommands = guildConfig.get(ENABLE_SLASH_COMMANDS_KEY);

            Map<String, SlashCommandPermissions> slashCommandPermissions
                    = loadSlashCommandPermissions(guildConfig.get(SLASH_COMMAND_PERMISSIONS_KEY), guildId);

            CommentedConfig overrides = guildConfig.get(CHANNEL_OVERRIDES_KEY);
            boolean duplicateMessages = overrides.get(DUPLICATE_MESSAGES_KEY);
            Map<String, String> channelOverrides = loadChannelOverrides(overrides, guildId);

            AccountLinkingGuildConfig accountLinking = loadAccountLinkingConfig(guildConfig.get(ACCOUNT_LINKING_KEY), guildId);
            Map<String, String> modChannels = loadModChannels(guildConfig.get(MOD_CHANNELS_KEY), guildId);

            discordGuildConfigs.add(
                    new DiscordGuildConfig(
                            guildId,
                            mainChannelId,
                            serverLogsChannelId,
                            duplicateMessages,
                            enablePinnedStatusMessage,
                            enableSlashCommands,
                            slashCommandPermissions,
                            channelOverrides,
                            accountLinking,
                            modChannels
                    )
            );
        }

        return guildList;
    }

    private static void prepareGuildConfig(CommentedConfig guildConfig, String guildId) {
        createFieldIfNotExists(guildConfig, guildId, DEFAULT_CHANNEL_ID_KEY, DEFAULT_CHANNEL_ID_DEFAULT, DEFAULT_CHANNEL_ID_COMMENT);
        createFieldIfNotExists(guildConfig, guildId, SERVER_LOGS_CHANNEL_ID_KEY, SERVER_LOGS_CHANNEL_ID_DEFAULT, SERVER_LOGS_CHANNEL_ID_COMMENT);
        createFieldIfNotExists(guildConfig, guildId, ENABLE_PINNED_STATUS_MESSAGE_KEY, ENABLE_PINNED_STATUS_MESSAGE_DEFAULT, ENABLE_PINNED_STATUS_MESSAGE_COMMENT);
        createFieldIfNotExists(guildConfig, guildId, ENABLE_SLASH_COMMANDS_KEY, ENABLE_SLASH_COMMANDS_DEFAULT, ENABLE_SLASH_COMMANDS_COMMENT);

        boolean addExampleRole = false;
        if (!guildConfig.contains(SLASH_COMMAND_PERMISSIONS_KEY)) {
            LOGGER.info("[guildId: {}] Adding missing section \"{}\"", guildId, SLASH_COMMAND_PERMISSIONS_KEY);
            guildConfig.set(SLASH_COMMAND_PERMISSIONS_KEY, guildConfig.createSubConfig());
            guildConfig.setComment(SLASH_COMMAND_PERMISSIONS_KEY, SLASH_COMMAND_PERMISSIONS_DEFAULT_COMMENT);
            addExampleRole = true;
        }

        // Must run before anything reads the section: removes the legacy mode/allow/deny keys
        migrateSlashCommandsConfig(guildConfig, guildId); // <= 2.7.0
        migrateSlashCommandPermissionsToRolesOnly(guildConfig, guildId); // <= 2.8.0

        CommentedConfig slashCommandPermissions = guildConfig.get(SLASH_COMMAND_PERMISSIONS_KEY);
        if (addExampleRole){
            CommentedConfig exampleRole = slashCommandPermissions.createSubConfig();
            createFieldIfNotExists(exampleRole, guildId, SLASH_COMMAND_PERMISSIONS_ALLOW_KEY, SLASH_COMMAND_PERMISSIONS_EXAMPLE_ROLE_ALLOW_DEFAULT, SLASH_COMMAND_PERMISSIONS_EXAMPLE_ROLE_ALLOW_COMMENT);
            createFieldIfNotExists(exampleRole, guildId, SLASH_COMMAND_PERMISSIONS_DENY_KEY, SLASH_COMMAND_PERMISSIONS_EXAMPLE_ROLE_DENY_DEFAULT, SLASH_COMMAND_PERMISSIONS_EXAMPLE_ROLE_DENY_COMMENT);
            slashCommandPermissions.set(SLASH_COMMAND_PERMISSIONS_EXAMPLE_ROLE_KEY, exampleRole);
            slashCommandPermissions.setComment(SLASH_COMMAND_PERMISSIONS_EXAMPLE_ROLE_KEY, SLASH_COMMAND_PERMISSIONS_EXAMPLE_ROLE_COMMENT);
        }

        if (!guildConfig.contains(CHANNEL_OVERRIDES_KEY)) {
            LOGGER.info("[guildId: {}] Adding missing section \"{}\"", guildId, CHANNEL_OVERRIDES_KEY);
            guildConfig.set(CHANNEL_OVERRIDES_KEY, guildConfig.createSubConfig());
        }

        CommentedConfig overrides = guildConfig.get(CHANNEL_OVERRIDES_KEY);
        createFieldIfNotExists(overrides, guildId, DUPLICATE_MESSAGES_KEY, DUPLICATE_MESSAGES_DEFAULT, DUPLICATE_MESSAGES_COMMENT);
        for (ChannelCategory category : ChannelCategory.values())
            createFieldIfNotExists(overrides, guildId, category.getConfigName(), OVERRIDE_CHANNEL_ID_DEFAULT, category.getConfigComment());

        if (!guildConfig.contains(ACCOUNT_LINKING_KEY)) {
            LOGGER.info("[guildId: {}] Adding missing section \"{}\"", guildId, ACCOUNT_LINKING_KEY);
            guildConfig.set(ACCOUNT_LINKING_KEY, guildConfig.createSubConfig());
            guildConfig.setComment(ACCOUNT_LINKING_KEY, GUILD_ACCOUNT_LINKING_COMMENT);
        }

        CommentedConfig accountLinking = guildConfig.get(ACCOUNT_LINKING_KEY);
        createFieldIfNotExists(accountLinking, guildId, LINKED_ROLE_KEY, GUILD_ACCOUNT_LINKING_LINKED_ROLE_DEFAULT, GUILD_ACCOUNT_LINKING_LINKED_ROLE_COMMENT);
        createFieldIfNotExists(accountLinking, guildId, NICKNAME_SYNC_KEY, GUILD_ACCOUNT_LINKING_NICKNAME_SYNC_DEFAULT, GUILD_ACCOUNT_LINKING_NICKNAME_SYNC_COMMENT);
        createFieldIfNotExists(accountLinking, guildId, NICKNAME_TEMPLATE_KEY, GUILD_ACCOUNT_LINKING_NICKNAME_TEMPLATE_DEFAULT, GUILD_ACCOUNT_LINKING_NICKNAME_TEMPLATE_COMMENT);
        if (!(accountLinking.get(ROLE_SYNC_MAPPING_KEY) instanceof CommentedConfig)) {
            accountLinking.set(ROLE_SYNC_MAPPING_KEY, accountLinking.createSubConfig());
            accountLinking.setComment(ROLE_SYNC_MAPPING_KEY, GUILD_ACCOUNT_LINKING_ROLE_SYNC_MAPPING_COMMENT);
        }

        ensureModChannels(guildConfig, guildId);

        // Migrate from old config versions
        migrateScreenshotChannelId(guildConfig, guildId);
    }

    private static <T> void createFieldIfNotExists(CommentedConfig config, String guildId, String key, T defaultValue, String comment) {
        if (!config.contains(key)) {
            LOGGER.info("[guildId: {}] Adding missing field \"{}\"", guildId, key);
            config.set(key, defaultValue);
            config.setComment(key, comment);
        }
    }

    private static List<CommentedConfig> getDefaultGuildConfig(CommentedConfig commonConfig){
        CommentedConfig exampleServer = commonConfig.createSubConfig();
        exampleServer.set(GUILD_ID_KEY, GUILD_ID_DEFAULT);
        exampleServer.setComment(GUILD_ID_KEY, GUILD_ID_COMMENT);
        exampleServer.set(DEFAULT_CHANNEL_ID_KEY, DEFAULT_CHANNEL_ID_DEFAULT);
        exampleServer.setComment(DEFAULT_CHANNEL_ID_KEY, DEFAULT_CHANNEL_ID_COMMENT);
        exampleServer.set(SERVER_LOGS_CHANNEL_ID_KEY, SERVER_LOGS_CHANNEL_ID_DEFAULT);
        exampleServer.setComment(SERVER_LOGS_CHANNEL_ID_KEY, SERVER_LOGS_CHANNEL_ID_COMMENT);
        exampleServer.set(ENABLE_PINNED_STATUS_MESSAGE_KEY, ENABLE_PINNED_STATUS_MESSAGE_DEFAULT);
        exampleServer.setComment(ENABLE_PINNED_STATUS_MESSAGE_KEY, ENABLE_PINNED_STATUS_MESSAGE_COMMENT);
        exampleServer.set(ENABLE_SLASH_COMMANDS_KEY, ENABLE_SLASH_COMMANDS_DEFAULT);
        exampleServer.setComment(ENABLE_SLASH_COMMANDS_KEY, ENABLE_SLASH_COMMANDS_COMMENT);

        CommentedConfig slashCommandPermissions = exampleServer.createSubConfig();
        CommentedConfig exampleRole = slashCommandPermissions.createSubConfig();
        exampleRole.set(SLASH_COMMAND_PERMISSIONS_ALLOW_KEY, SLASH_COMMAND_PERMISSIONS_EXAMPLE_ROLE_ALLOW_DEFAULT);
        exampleRole.setComment(SLASH_COMMAND_PERMISSIONS_ALLOW_KEY, SLASH_COMMAND_PERMISSIONS_EXAMPLE_ROLE_ALLOW_COMMENT);
        exampleRole.set(SLASH_COMMAND_PERMISSIONS_DENY_KEY, SLASH_COMMAND_PERMISSIONS_EXAMPLE_ROLE_DENY_DEFAULT);
        exampleRole.setComment(SLASH_COMMAND_PERMISSIONS_DENY_KEY, SLASH_COMMAND_PERMISSIONS_EXAMPLE_ROLE_DENY_COMMENT);
        slashCommandPermissions.set(SLASH_COMMAND_PERMISSIONS_EXAMPLE_ROLE_KEY, exampleRole);
        slashCommandPermissions.setComment(SLASH_COMMAND_PERMISSIONS_EXAMPLE_ROLE_KEY, SLASH_COMMAND_PERMISSIONS_EXAMPLE_ROLE_COMMENT);

        CommentedConfig overrides = exampleServer.createSubConfig();
        overrides.set(DUPLICATE_MESSAGES_KEY, DUPLICATE_MESSAGES_DEFAULT);
        overrides.setComment(DUPLICATE_MESSAGES_KEY, DUPLICATE_MESSAGES_COMMENT);

        for (ChannelCategory category : ChannelCategory.values()){
            overrides.set(category.getConfigName(), OVERRIDE_CHANNEL_ID_DEFAULT);
            overrides.setComment(category.getConfigName(), category.getConfigComment());
        }

        exampleServer.set(SLASH_COMMAND_PERMISSIONS_KEY, slashCommandPermissions);
        exampleServer.setComment(SLASH_COMMAND_PERMISSIONS_KEY, SLASH_COMMAND_PERMISSIONS_DEFAULT_COMMENT);

        exampleServer.set(CHANNEL_OVERRIDES_KEY, overrides);

        List<CommentedConfig> guildList = List.of(exampleServer);
        commonConfig.add(CATEGORY_KEY, guildList);

        return guildList;
    }

    public static void ensureModChannels(CommentedConfig guildConfig) {
        Object guildId = guildConfig.get(GUILD_ID_KEY);
        ensureModChannels(guildConfig, String.valueOf(guildId));
    }

    private static void ensureModChannels(CommentedConfig guildConfig, String guildId) {
        if (!(guildConfig.get(MOD_CHANNELS_KEY) instanceof CommentedConfig)) {
            guildConfig.set(MOD_CHANNELS_KEY, guildConfig.createSubConfig());
            guildConfig.setComment(MOD_CHANNELS_KEY, MOD_CHANNELS_COMMENT);
        }

        CommentedConfig modChannels = guildConfig.get(MOD_CHANNELS_KEY);
        for (ApiRegistry.ChannelDefinition channel : ApiRegistry.getChannels())
            createFieldIfNotExists(modChannels, guildId, channel.key().toString(), OVERRIDE_CHANNEL_ID_DEFAULT, channel.configComment());
    }

    private static Map<String, String> loadModChannels(CommentedConfig section, String guildId) {
        Map<String, String> result = new HashMap<>();

        for (CommentedConfig.Entry entry : section.entrySet()) {
            Object value = entry.getValue();
            if (value instanceof String || value instanceof Number)
                result.put(entry.getKey(), String.valueOf(value).trim());
            else
                LOGGER.warn("[guildId: {}] Ignoring \"{}.{}\": the value must be a channel id string", guildId, MOD_CHANNELS_KEY, entry.getKey());
        }

        return result;
    }

    private static boolean isEveryoneKey(String key, String guildId) {
        return key.equals(guildId) || key.equalsIgnoreCase(SLASH_COMMAND_PERMISSIONS_EVERYONE_KEY);
    }

    private static Map<String, SlashCommandPermissions> loadSlashCommandPermissions(CommentedConfig section, String guildId) {
        Map<String, SlashCommandPermissions> permissions = new LinkedHashMap<>();

        for (CommentedConfig.Entry entry : section.entrySet()) {
            if (!(entry.getValue() instanceof CommentedConfig roleConfig)) {
                LOGGER.warn("[guildId: {}] Ignoring \"{}.{}\": permissions are defined only inside role sections, e.g. [{}.{}.RoleName]",
                        guildId, SLASH_COMMAND_PERMISSIONS_KEY, entry.getKey(), CATEGORY_KEY, SLASH_COMMAND_PERMISSIONS_KEY);
                continue;
            }

            String key = isEveryoneKey(entry.getKey(), guildId) ? guildId : entry.getKey();
            List<String> allow = roleConfig.getOrElse(SLASH_COMMAND_PERMISSIONS_ALLOW_KEY, SLASH_COMMAND_PERMISSIONS_EXAMPLE_ROLE_ALLOW_DEFAULT);
            List<String> deny = roleConfig.getOrElse(SLASH_COMMAND_PERMISSIONS_DENY_KEY, SLASH_COMMAND_PERMISSIONS_EXAMPLE_ROLE_DENY_DEFAULT);

            if (permissions.putIfAbsent(key, new SlashCommandPermissions(allow, deny)) != null)
                LOGGER.warn("[guildId: {}] Section \"{}\" duplicates another {} section (guild ID / \"{}\"). Only the first one is used",
                        guildId, entry.getKey(), SLASH_COMMAND_PERMISSIONS_EVERYONE_KEY, SLASH_COMMAND_PERMISSIONS_EVERYONE_KEY);
        }

        return permissions;
    }

    private static AccountLinkingGuildConfig loadAccountLinkingConfig(CommentedConfig section, String guildId) {
        String linkedRole = String.valueOf(section.getOrElse(LINKED_ROLE_KEY, GUILD_ACCOUNT_LINKING_LINKED_ROLE_DEFAULT)).trim();
        boolean nicknameSync = section.getOrElse(NICKNAME_SYNC_KEY, GUILD_ACCOUNT_LINKING_NICKNAME_SYNC_DEFAULT);
        String nicknameTemplate = String.valueOf(section.getOrElse(NICKNAME_TEMPLATE_KEY, GUILD_ACCOUNT_LINKING_NICKNAME_TEMPLATE_DEFAULT));
        if (nicknameTemplate.isBlank())
            nicknameTemplate = GUILD_ACCOUNT_LINKING_NICKNAME_TEMPLATE_DEFAULT;

        Map<String, String> roleSyncMapping = new LinkedHashMap<>();
        CommentedConfig mapping = section.get(ROLE_SYNC_MAPPING_KEY);
        for (CommentedConfig.Entry entry : mapping.entrySet()) {
            if (entry.getValue() instanceof String group && !group.isBlank())
                roleSyncMapping.put(entry.getKey().trim(), group.trim());
            else
                LOGGER.warn("[guildId: {}] Ignoring \"{}.{}.{}\": the value must be a group name string",
                        guildId, ACCOUNT_LINKING_KEY, ROLE_SYNC_MAPPING_KEY, entry.getKey());
        }

        return new AccountLinkingGuildConfig(
                linkedRole,
                nicknameSync,
                new StringTemplate<>(nicknameTemplate),
                Collections.unmodifiableMap(roleSyncMapping)
        );
    }

    private static Map<String, String> loadChannelOverrides(CommentedConfig overrides, String guildId) {
        Map<String, String> channelOverrides = new HashMap<>();

        for (CommentedConfig.Entry entry : overrides.entrySet()) {
            if (entry.getKey().equals(DUPLICATE_MESSAGES_KEY))
                continue;

            String key = entry.getKey();
            String value = entry.getValue();

            boolean valid = false;
            for (ChannelCategory cat : ChannelCategory.values()) {
                if (cat.getConfigName().equalsIgnoreCase(key)) {
                    valid = true;
                    channelOverrides.put(cat.getConfigName(), value);
                    break;
                }
            }

            if (!valid)
                LOGGER.error("Unknown channel key \"{}\" in channel overrides for guildId: {}", key, guildId);
        }

        return channelOverrides;
    }

    // ==============================================================================
    //                                  MIGRATIONS
    // ==============================================================================

    private static final List<String> LEGACY_SLASH_PERMISSION_KEYS = List.of("mode", "allow", "deny");

    private static boolean hasLegacyKeys(CommentedConfig permissions) {
        return permissions != null && LEGACY_SLASH_PERMISSION_KEYS.stream().anyMatch(key -> isLegacyValue(permissions, key));
    }

    private static boolean isLegacyValue(CommentedConfig permissions, String key) {
        Object value = permissions.get(key);
        return value != null && !(value instanceof CommentedConfig);
    }

    private static List<String> readLegacyList(CommentedConfig permissions, String key) {
        Object value = permissions.get(key);
        return value instanceof List<?> list ? list.stream().map(String::valueOf).toList() : List.of();
    }

    /**
     * Migration method for configs generated with version 2.8.0 or less.
     * @since 2.9.0
     */
    private static void migrateSlashCommandPermissionsToRolesOnly(CommentedConfig guildConfig, String guildId) {
        CommentedConfig permissions = guildConfig.get(SLASH_COMMAND_PERMISSIONS_KEY);
        if (!hasLegacyKeys(permissions))
            return;

        Object modeRaw = permissions.get("mode");
        boolean topRole = modeRaw instanceof String mode && mode.trim().equalsIgnoreCase("top-role");
        List<String> legacyAllow = readLegacyList(permissions, "allow");
        List<String> legacyDeny = readLegacyList(permissions, "deny");

        for (String key : LEGACY_SLASH_PERMISSION_KEYS)
            if (isLegacyValue(permissions, key))
                permissions.remove(key);

        boolean hasEveryoneSection = permissions.entrySet().stream()
                .anyMatch(e -> e.getValue() instanceof CommentedConfig && isEveryoneKey(e.getKey(), guildId));

        if (!legacyAllow.isEmpty() || !legacyDeny.isEmpty()) {
            if (hasEveryoneSection) {
                LOGGER.warn("[guildId: {}] Legacy \"slashCommandPermissions.allow/deny\" were removed without migration: they were never applied because an {} section already exists",
                        guildId, SLASH_COMMAND_PERMISSIONS_EVERYONE_KEY);
            } else {
                CommentedConfig everyone = permissions.createSubConfig();
                everyone.set(SLASH_COMMAND_PERMISSIONS_ALLOW_KEY, legacyAllow);
                everyone.set(SLASH_COMMAND_PERMISSIONS_DENY_KEY, legacyDeny);
                permissions.set(SLASH_COMMAND_PERMISSIONS_EVERYONE_KEY, everyone);

                LOGGER.info("[guildId: {}] Migrating \"slashCommandPermissions.allow/deny\" → \"{}.{}\"",
                        guildId, SLASH_COMMAND_PERMISSIONS_KEY, SLASH_COMMAND_PERMISSIONS_EVERYONE_KEY);
                if (!topRole)
                    LOGGER.warn("[guildId: {}] These permissions now apply to ALL members, including those who have other configured roles. Please review the \"{}\" section", guildId, SLASH_COMMAND_PERMISSIONS_EVERYONE_KEY);
            }
        }

        if (topRole) {
            List<String> patchedRoles = new ArrayList<>();

            for (CommentedConfig.Entry entry : permissions.entrySet()) {
                if (!(entry.getValue() instanceof CommentedConfig roleConfig))
                    continue;
                if (isEveryoneKey(entry.getKey(), guildId))
                    continue;

                List<String> allow = roleConfig.getOrElse(SLASH_COMMAND_PERMISSIONS_ALLOW_KEY, SLASH_COMMAND_PERMISSIONS_EXAMPLE_ROLE_ALLOW_DEFAULT);
                List<String> deny = roleConfig.getOrElse(SLASH_COMMAND_PERMISSIONS_DENY_KEY, SLASH_COMMAND_PERMISSIONS_EXAMPLE_ROLE_DENY_DEFAULT);
                if (allow.contains("*") || deny.contains("*"))
                    continue;

                List<String> newDeny = new ArrayList<>(deny);
                newDeny.add("*");
                roleConfig.set(SLASH_COMMAND_PERMISSIONS_DENY_KEY, newDeny);

                patchedRoles.add(entry.getKey());
            }

            LOGGER.info("[guildId: {}] Option \"slashCommandPermissions.mode\" was removed (permissions are always merged by role priority). To keep the former \"top-role\" behaviour, \"*\" was added to {} of roles: {}", guildId, SLASH_COMMAND_PERMISSIONS_DENY_KEY, patchedRoles);
        }

        LOGGER.info("[guildId: {}] Legacy keys \"slashCommandPermissions.mode/allow/deny\" were removed. Permissions are now defined only in role sections", guildId);
    }

    /**
     * Migration method for configs generated with version 2.7.0 or less
     * @since 2.8.0
     */
    private static void migrateSlashCommandsConfig(CommentedConfig guildConfig, String guildId){
        CommentedConfig slashCommands = guildConfig.getOrElse("slashCommands", CommentedConfig.inMemory());

        if (slashCommands.contains("enableSlashCommands")) {
            boolean oldValue = slashCommands.get("enableSlashCommands");
            LOGGER.info("[guildId: {}] Migrating \"slashCommands.enableSlashCommands\" → \"{}\"", guildId, ENABLE_SLASH_COMMANDS_KEY);
            guildConfig.set(ENABLE_SLASH_COMMANDS_KEY, oldValue);
            guildConfig.setComment(ENABLE_SLASH_COMMANDS_KEY, ENABLE_SLASH_COMMANDS_COMMENT);
        }

        if (slashCommands.contains("slashCommandAllowedRoles")) {
            List<String> oldRoles = slashCommands.getOrElse("slashCommandAllowedRoles", List.of());
            if (!oldRoles.isEmpty()) {
                LOGGER.info("[guildId: {}] Migrating \"slashCommandAllowedRoles\" → \"{}\"", guildId, SLASH_COMMAND_PERMISSIONS_KEY);
                CommentedConfig slashCommandPermissions = guildConfig.get(SLASH_COMMAND_PERMISSIONS_KEY);

                for (String role : oldRoles) {
                    CommentedConfig roleConfig = slashCommandPermissions.createSubConfig();
                    roleConfig.set(SLASH_COMMAND_PERMISSIONS_ALLOW_KEY, List.of("*"));
                    slashCommandPermissions.set(role, roleConfig);
                }
            }
        }

        guildConfig.remove("slashCommands");
    }

    /**
     * Migration method for configs generated with version 2.7.0 or less
     * @since 2.8.0
     */
    private static void migrateScreenshotChannelId(CommentedConfig guildConfig, String guildId){
        CommentedConfig channelOverrides = guildConfig.getOrElse(CHANNEL_OVERRIDES_KEY, CommentedConfig.inMemory());

        if (channelOverrides.contains("screenshotsChannelId")){
            String oldValue = channelOverrides.get("screenshotsChannelId");
            channelOverrides.set(ChannelCategory.IMAGES.getConfigName(), oldValue);
            channelOverrides.remove("screenshotsChannelId");
            LOGGER.info("[guildId: {}] Migrating \"channelOverrides.screenshotsChannelId\" → \"{}.{}\"",
                    guildId, CHANNEL_OVERRIDES_KEY, ChannelCategory.IMAGES.getConfigName());
        }
    }
}
