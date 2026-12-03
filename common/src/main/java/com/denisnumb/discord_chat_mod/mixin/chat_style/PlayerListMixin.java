package com.denisnumb.discord_chat_mod.mixin.chat_style;

import com.denisnumb.discord_chat_mod.MinecraftEvents;
import com.denisnumb.discord_chat_mod.chat.CommonMessageFormatter;
import com.denisnumb.discord_chat_mod.chat.placeholder.ChatPlaceholderValues;
import com.denisnumb.discord_chat_mod.chat.model.MinecraftMessageContext;
import com.denisnumb.discord_chat_mod.compat.vanish.VanishCompatProvider;
import com.denisnumb.discord_chat_mod.discord.chat.DiscordMessageFormatter;
import com.denisnumb.discord_chat_mod.chat.CustomChatTypeRegistry;
import com.denisnumb.discord_chat_mod.discord.model.ChannelCategory;
import com.llamalad7.mixinextras.sugar.Local;
import net.minecraft.network.chat.ChatType;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.network.chat.PlayerChatMessage;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.players.PlayerList;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArgs;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import org.spongepowered.asm.mixin.injection.invoke.arg.Args;

import static com.denisnumb.discord_chat_mod.chat.CommonMessageFormatter.formatMessage;
import static com.denisnumb.discord_chat_mod.chat.CustomChatTypeRegistry.buildBound;
import static com.denisnumb.discord_chat_mod.discord.DiscordGuildRegistry.getAllContexts;
import static com.denisnumb.discord_chat_mod.discord.chat.DiscordMessageSender.handleDiscord;
import static com.denisnumb.discord_chat_mod.discord.chat.DiscordMessageSender.sendMessageFromPlayer;


@Mixin(PlayerList.class)
public class PlayerListMixin {
    @ModifyVariable(
            method = "placeNewPlayer",
            at = @At(
                    value = "INVOKE_ASSIGN",
                    target = "Lnet/minecraft/network/chat/Component;translatable(Ljava/lang/String;[Ljava/lang/Object;)Lnet/minecraft/network/chat/MutableComponent;"
            ),
            require = 0
    )
    private MutableComponent modifyJoinMessage(MutableComponent value, @Local(argsOnly = true)ServerPlayer serverPlayer) {
        return MinecraftEvents.handleJoinLeave(serverPlayer, true).orElse(value).copy();
    }

    @ModifyArgs(
            method = "broadcastChatMessage(Lnet/minecraft/network/chat/PlayerChatMessage;Lnet/minecraft/server/level/ServerPlayer;Lnet/minecraft/network/chat/ChatType$Bound;)V",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/server/players/PlayerList;broadcastChatMessage(Lnet/minecraft/network/chat/PlayerChatMessage;Ljava/util/function/Predicate;Lnet/minecraft/server/level/ServerPlayer;Lnet/minecraft/network/chat/ChatType$Bound;)V"
            ),
            require = 0
    )
    private void modifyPlayerChatMessage(
            Args args,
            PlayerChatMessage originalMessage,
            ServerPlayer player,
            ChatType.Bound bound
    ) {
        Component playerComponent = player.getDisplayName();
        Component originalContent = originalMessage.decoratedContent();

        ChatPlaceholderValues placeholderValues = ChatPlaceholderValues.capture(player);
        CommonMessageFormatter.FormattedMessage chatMessage = formatMessage(originalContent.getString(), ChannelCategory.PLAYER_CHAT, placeholderValues);

        if (!VanishCompatProvider.isVanished(player)) {
            handleDiscord(() -> sendMessageFromPlayer(
                    ChannelCategory.PLAYER_CHAT,
                    getAllContexts(),
                    player,
                    DiscordMessageFormatter.formatPlayerChatMessage(player, chatMessage.forDiscord(), placeholderValues)
            ));
        }

        Component withMarkdown = chatMessage.forMinecraft();
        args.set(0, originalMessage.withUnsignedContent(withMarkdown));

        MinecraftEvents.handleBoundChatMessage(
                CustomChatTypeRegistry.CHAT,
                new MinecraftMessageContext(playerComponent, withMarkdown, null, player)
        ).ifPresent(styledContent -> {
            ChatType.Bound styledBound = buildBound(CustomChatTypeRegistry.CHAT, player.level().registryAccess(), playerComponent, withMarkdown);
            args.set(0, originalMessage.withUnsignedContent(styledContent));
            args.set(3, styledBound);
        });
    }
}
