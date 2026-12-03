package com.denisnumb.discord_chat_mod;

import com.denisnumb.discord_chat_mod.chat_images.ImageStorage;
import com.denisnumb.discord_chat_mod.config.configs.ClientConfig;
import com.denisnumb.discord_chat_mod.emoji.UnicodeEmojis;
import com.denisnumb.discord_chat_mod.locale.MinecraftLocaleProvider;
import com.denisnumb.discord_chat_mod.network.emoji.DiscordEmojisTransceiver;

import com.denisnumb.discord_chat_mod.network.mentions.DiscordMentionsTransceiver;
import com.denisnumb.discord_chat_mod.network.sticker.DiscordStickersTransceiver;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.ClickEvent;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.HoverEvent;
import net.minecraft.network.chat.MutableComponent;

import java.io.File;

public final class MinecraftClientEvents {
    private MinecraftClientEvents() {}

    public static Component handleScreenshot(File screenshotFile){
        Component screenshotName = Component.literal(screenshotFile.getName())
                .withStyle(ChatFormatting.UNDERLINE)
                .withStyle(style ->
                        style.withClickEvent(new ClickEvent(ClickEvent.Action.OPEN_FILE, screenshotFile.getAbsolutePath()))
                );

        Component clickToSendComponent = Component.literal(" ").append(MinecraftLocaleProvider.Command.SendScreenshot.clickToSend())
                .withStyle(style -> style
                        .withColor(ChatFormatting.GREEN.getColor())
                        .withClickEvent(new ClickEvent(ClickEvent.Action.RUN_COMMAND, ImageStorage.SEND_SCREENSHOT_COMMAND + screenshotFile.getAbsolutePath()))
                        .withHoverEvent(new HoverEvent(HoverEvent.Action.SHOW_TEXT, MinecraftLocaleProvider.Command.SendScreenshot.clickToSendHint()))
                );

        return Component.translatable("screenshot.success", screenshotName).append(clickToSendComponent);
    }

    public static Component handleChatMessage(Component message){
        if (ClientConfig.EMOJIFUL_COMPATIBILITY.get()){
            String text = message.getString();
            if (!UnicodeEmojis.replaceWithNames(text).equals(text)){
                MutableComponent withReplacedEmojis = Component.empty();
                for (Component comp : message.toFlatList())
                    withReplacedEmojis.append(Component.literal(UnicodeEmojis.replaceWithNames(comp.getString())).withStyle(comp.getStyle()));

                return withReplacedEmojis;
            }
        }

        return message;
    }

    public static void handleJoinServer(){
        DiscordMentionsTransceiver.requestDiscordMemberData();
        DiscordEmojisTransceiver.requestDiscordEmojis();
        DiscordStickersTransceiver.requestDiscordStickers();
    }
}
