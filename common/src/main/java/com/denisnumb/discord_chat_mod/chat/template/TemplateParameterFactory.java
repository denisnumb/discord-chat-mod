package com.denisnumb.discord_chat_mod.chat.template;

import com.denisnumb.discord_chat_mod.compat.permissions.IPermissionsCompat;
import com.denisnumb.discord_chat_mod.compat.permissions.PermissionsCompatProvider;
import com.denisnumb.discord_chat_mod.config.configs.CommonConfig;
import com.denisnumb.discord_chat_mod.config.configs.WebhookModeConfig;
import com.denisnumb.discord_chat_mod.linking.features.LinkedPlayerDisplayName;
import com.denisnumb.discord_chat_mod.utils.PlayerAvatarProvider;
import com.denisnumb.discord_chat_mod.utils.JavaUtils;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.time.OffsetDateTime;
import java.util.Arrays;
import java.util.HashMap;
import java.util.Map;
import java.util.stream.Collectors;

import static com.denisnumb.discord_chat_mod.chat.template.TemplateParameter.*;
import static com.denisnumb.discord_chat_mod.utils.JavaUtils.mergeMaps;

public final class TemplateParameterFactory {
    private TemplateParameterFactory() {}

    public static Map<TemplatePlaceholder, String> buildPlayerParameters(Entity entity){
        return buildPlayerParameters(entity.getDisplayName().getString(), entity);
    }

    public static Map<TemplatePlaceholder, String> buildPlayerParameters(String displayName, @Nullable Entity entity){
        Map<TemplatePlaceholder, String> result = new HashMap<>();
        result.put(PLAYER, entity instanceof ServerPlayer player
                ? LinkedPlayerDisplayName.escapeForDiscord(player, displayName)
                : displayName);
        if (entity instanceof Player player)
            result.put(PLAYER_AVATAR_URL, PlayerAvatarProvider.getPlayerAvatarUrl(player));
        else
            result.put(PLAYER_AVATAR_URL, WebhookModeConfig.WEBHOOK_SERVER_AVATAR_URL.get());

        return mergeMaps(result, buildPositionParameters(entity), buildPermissionParameters(entity));
    }

    public static Map<TemplatePlaceholder, Component> buildTimestampParameters(){
        Map<TemplatePlaceholder, Component> result = new HashMap<>();
        OffsetDateTime now = JavaUtils.getDateTimeWithUtcOffset(CommonConfig.UTC_OFFSET_HOURS.get());
        result.put(HH, Component.literal(String.format("%02d", now.getHour())));
        result.put(MM, Component.literal(String.format("%02d", now.getMinute())));
        result.put(SS, Component.literal(String.format("%02d", now.getSecond())));

        return result;
    }

    public static Map<TemplatePlaceholder, Component> buildEntityComponentParameters(@Nullable Entity entity){
        return mergeMaps(buildPositionComponentParameters(entity), buildPermissionComponentParameters(entity));
    }

    private static Map<TemplatePlaceholder, Component> buildPermissionComponentParameters(@Nullable Entity entity){
        Map<TemplatePlaceholder, Component> result = new HashMap<>();
        if (entity instanceof Player player) {
            IPermissionsCompat permissions = PermissionsCompatProvider.get();
            result.put(PREFIX, permissions.getPrefix(player).orElse(Component.empty()));
            result.put(SUFFIX, permissions.getSuffix(player).orElse(Component.empty()));
        } else {
            result.put(PREFIX, Component.empty());
            result.put(SUFFIX, Component.empty());
        }
        return result;
    }

    private static Map<TemplatePlaceholder, String> buildPermissionParameters(@Nullable Entity entity){
        return buildPermissionComponentParameters(entity).entrySet().stream()
                .collect(Collectors.toMap(Map.Entry::getKey, e -> e.getValue().getString()));
    }

    private static Map<TemplatePlaceholder, Component> buildPositionComponentParameters(@Nullable Entity entity){
        return buildPositionParameters(entity).entrySet().stream()
                .collect(Collectors.toMap(Map.Entry::getKey, e -> Component.literal(e.getValue())));
    }

    private static Map<TemplatePlaceholder, String> buildPositionParameters(@Nullable Entity entity){
        HashMap<TemplatePlaceholder, String> result = new HashMap<>();

        if (entity == null){
            result.put(X, "");
            result.put(Y, "");
            result.put(Z, "");
            result.put(DIMENSION, "");
            return result;
        }

        BlockPos pos = entity.blockPosition();
        result.put(X, String.valueOf(pos.getX()));
        result.put(Y, String.valueOf(pos.getY()));
        result.put(Z, String.valueOf(pos.getZ()));
        result.put(DIMENSION, getDimensionName(entity.level().dimension()));

        return result;
    }

    public static String getDimensionName(ResourceKey<@NotNull Level> dimension){
        if (dimension == Level.OVERWORLD)
            return "Overworld";
        if (dimension == Level.NETHER)
            return "Nether";
        if (dimension == Level.END)
            return "End";
        return prettifyDimensionPath(dimension.identifier().getPath());
    }

    public static String getDimensionName(String dimensionId){
        return switch (dimensionId) {
            case "minecraft:overworld" -> "Overworld";
            case "minecraft:the_nether" -> "Nether";
            case "minecraft:the_end" -> "End";
            default -> prettifyDimensionPath(dimensionId.substring(dimensionId.indexOf(':') + 1));
        };
    }

    private static String prettifyDimensionPath(String path){
        return Arrays.stream(path.split("_"))
                .filter(word -> !word.isEmpty())
                .map(word -> Character.toUpperCase(word.charAt(0)) + word.substring(1))
                .collect(Collectors.joining(" "));
    }
}
