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
        CommentedFileConfig commonConfig = CommentedFileConfig.builder(getConfigFile(COMMON_PATH))
                .autosave()
                .preserveInsertionOrder()
                .sync()
                .build();

        commonConfig.load();

        CommonConfig.load(commonConfig);
        commonConfig.set(DiscordGuildsConfig.CATEGORY_KEY, DiscordGuildsConfig.load(commonConfig));
        commonConfig.set(AccountLinkingConfig.CATEGORY_KEY, AccountLinkingConfig.load(commonConfig));
        commonConfig.set(LogsConfig.CATEGORY_KEY, LogsConfig.load(commonConfig));
        commonConfig.set(WebhookModeConfig.CATEGORY_KEY, WebhookModeConfig.load(commonConfig));
        commonConfig.set(DiscordProxyConfig.CATEGORY_KEY, DiscordProxyConfig.load(commonConfig));
        commonConfig.set(WebMapConfig.CATEGORY_KEY, WebMapConfig.load(commonConfig));
        commonConfig.set(MinecraftChatStyleConfig.CATEGORY_KEY, MinecraftChatStyleConfig.load(commonConfig));
        commonConfig.set(DiscordChatStyleConfig.CATEGORY_KEY, DiscordChatStyleConfig.load(commonConfig));
        commonConfig.set(ApiConfig.CATEGORY_KEY, ApiConfig.load(commonConfig));
        commonConfig.setComment(ApiConfig.CATEGORY_KEY, ConfigComments.API_SECTION_COMMENT);
        removeDeprecatedParameters(commonConfig);

        commonConfig.save();
        return commonConfig;
    }

    private static void loadClient() {
        CommentedFileConfig clientConfig = CommentedFileConfig.builder(getConfigFile(CLIENT_PATH))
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
