package com.denisnumb.discord_chat_mod.config;

import com.denisnumb.discord_chat_mod.config.configs.*;
import com.denisnumb.discord_chat_mod.emoji.EmojiLayoutCache;
import com.electronwill.nightconfig.core.CommentedConfig;
import com.electronwill.nightconfig.core.file.CommentedFileConfig;
import org.jetbrains.annotations.Nullable;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.function.Consumer;

import static com.denisnumb.discord_chat_mod.config.ConfigComments.*;

public final class ConfigManager {
    private ConfigManager() {}

    private static final String CONFIG_DIR_NAME = "config";
    private static final String COMMON_PATH = "discord_chat_mod-" + CommonConfig.CATEGORY_KEY + ".toml";
    private static final String CLIENT_PATH = "discord_chat_mod-" + ClientConfig.CATEGORY_KEY + ".toml";
    private static final Object COMMON_LOCK = new Object();
    private static @Nullable CommentedFileConfig loadedCommonConfig;

    public static void load(boolean loadClient) {
        loadCommon();

        if (loadClient)
            loadClient();
    }

    @Nullable
    private static Path getConfigFile(String fileName){
        Path configDir = Paths.get(CONFIG_DIR_NAME);
        if (!Files.exists(configDir)) {
            try {
                Files.createDirectories(configDir);
            } catch (IOException e) {
                return null;
            }
        }

        return configDir.resolve(fileName);
    }

    private static void removeDeprecatedParameters(CommentedConfig config){
        config.remove("discordChannelId");
        config.remove("channelOverrides");
        config.remove("enablePinnedStatusMessage");
        config.remove("serverLogsChannelId");
        config.remove("logDiscordMessages");
        config.remove("logDiscordErrorsToServerChat");
        config.remove("discordErrorsChatPlayerSelector");
        config.remove("serverLogsToDiscordLoggingLevel");
        config.remove("serverLogsPattern");
        config.remove("commandLogEnabled");
        config.remove("commandLogMinPermissionLevel");
        config.remove("commandLogIgnoredCommands");
        config.remove("serverLogsCommandsOnly");
        config.remove("slashCommandAllowedRoles");
        config.remove("enableSlashCommands");
    }

    public static void editCommon(Consumer<CommentedConfig> editor) {
        synchronized (COMMON_LOCK) {
            if (loadedCommonConfig == null)
                return;

            editor.accept(loadedCommonConfig);
            loadedCommonConfig.save();
        }
    }

    private static void loadCommon() {
        synchronized (COMMON_LOCK) {
            loadedCommonConfig = loadCommonFile();
        }
    }

    private static CommentedFileConfig loadCommonFile() {
        CommentedFileConfig commonConfig = CommentedFileConfig.builder(getConfigFile(COMMON_PATH), new HeaderTomlFormat("Common"))
                .autosave()
                .preserveInsertionOrder()
                .sync()
                .build();

        commonConfig.load();

        CommonConfig.load(commonConfig);
        setSection(commonConfig, DiscordGuildsConfig.CATEGORY_KEY, DiscordGuildsConfig.load(commonConfig), GUILDS_SECTION_COMMENT);
        setSection(commonConfig, AccountLinkingConfig.CATEGORY_KEY, AccountLinkingConfig.load(commonConfig), ACCOUNT_LINKING_SECTION_COMMENT);
        setSection(commonConfig, LogsConfig.CATEGORY_KEY, LogsConfig.load(commonConfig), LOGS_SECTION_COMMENT);
        setSection(commonConfig, WebhookModeConfig.CATEGORY_KEY, WebhookModeConfig.load(commonConfig), WEBHOOK_MODE_SECTION_COMMENT);
        setSection(commonConfig, DiscordProxyConfig.CATEGORY_KEY, DiscordProxyConfig.load(commonConfig), DISCORD_PROXY_SECTION_COMMENT);
        setSection(commonConfig, WebMapConfig.CATEGORY_KEY, WebMapConfig.load(commonConfig), WEB_MAP_SECTION_COMMENT);
        setSection(commonConfig, MinecraftChatStyleConfig.CATEGORY_KEY, MinecraftChatStyleConfig.load(commonConfig), MINECRAFT_CHAT_STYLE_SECTION_COMMENT);
        setSection(commonConfig, DiscordChatStyleConfig.CATEGORY_KEY, DiscordChatStyleConfig.load(commonConfig), DISCORD_CHAT_STYLE_SECTION_COMMENT);
        setSection(commonConfig, ApiConfig.CATEGORY_KEY, ApiConfig.load(commonConfig), API_SECTION_COMMENT);
        removeDeprecatedParameters(commonConfig);

        commonConfig.save();
        return commonConfig;
    }

    private static void setSection(CommentedConfig parent, String key, Object section, String comment) {
        parent.set(key, section);
        parent.setComment(key, comment);
    }

    private static void loadClient() {
        CommentedFileConfig clientConfig = CommentedFileConfig.builder(getConfigFile(CLIENT_PATH), new HeaderTomlFormat("Client"))
                .autosave()
                .preserveInsertionOrder()
                .sync()
                .build();

        clientConfig.load();
        ClientConfig.load(clientConfig);
        clientConfig.save();

        EmojiLayoutCache.onClientConfigChanged();
    }
}
