package com.denisnumb.discord_chat_mod.mixin;

import com.denisnumb.discord_chat_mod.config.configs.ClientConfig;
import com.denisnumb.discord_chat_mod.utils.ColorUtils;
import com.denisnumb.discord_chat_mod.MinecraftClientEvents;
import com.denisnumb.discord_chat_mod.chat_images.model.*;
import com.denisnumb.discord_chat_mod.discord.utils.EmbedToComponentConverter;
import com.denisnumb.discord_chat_mod.locale.MinecraftLocaleProvider;
import net.minecraft.client.GuiMessage;
import net.minecraft.client.GuiMessageTag;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.ChatComponent;
import net.minecraft.network.chat.*;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.FormattedCharSequence;
import net.minecraft.util.Mth;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.*;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicInteger;

import static com.denisnumb.discord_chat_mod.chat_images.ImageStorage.*;


@Mixin(ChatComponent.class)
public abstract class ChatComponentMixin {
    @Shadow @Final private Minecraft minecraft;
    @Shadow @Final private List<GuiMessage.Line> trimmedMessages;
    @Shadow private int chatScrollbarPos;
    @Shadow protected abstract int getLineHeight();
    @Shadow public abstract boolean isChatFocused();
    @Shadow public abstract double getScale();
    @Shadow @Final private List<GuiMessage> allMessages;
    @Shadow public abstract int getLinesPerPage();

    @ModifyArg(
            method = "addMessage(Lnet/minecraft/network/chat/Component;Lnet/minecraft/network/chat/MessageSignature;Lnet/minecraft/client/GuiMessageTag;)V",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/client/gui/components/ChatComponent;addMessage(Lnet/minecraft/network/chat/Component;Lnet/minecraft/network/chat/MessageSignature;ILnet/minecraft/client/GuiMessageTag;Z)V"
            ),
            index = 0,
            require = 0
    )
    private Component handleChatMessageClient(Component component) {
        return MinecraftClientEvents.handleChatMessage(component);
    }

    @Unique
    private List<String> discord_chat_mod$getComponentUrls(Component component){
        return component.toFlatList().stream().filter(comp -> {
            ClickEvent clickEvent = comp.getStyle().getClickEvent();
            return clickEvent != null && clickEvent.getAction() == ClickEvent.Action.OPEN_URL;
        }).map(comp -> comp.getStyle().getClickEvent().getValue())
                .distinct()
                .toList();
    }

    @Unique
    private int discord_chat_mod$getImageLinesCount(int imageHeight){
        return Mth.ceil((float) imageHeight / getLineHeight()) + 1;
    }

    @Unique
    private Set<String> discord_chat_mod$findImageUrlsInLine(FormattedCharSequence line) {
        Set<String> urls = new LinkedHashSet<>();
        line.accept((index, style, codePoint) -> {
            ClickEvent click = style.getClickEvent();
            if (click != null && click.getAction() == ClickEvent.Action.OPEN_URL)
                urls.add(click.getValue());

            return true;
        });

        return urls;
    }

    @Unique
    private Map<String, GuiMessage.Line> discord_chat_mod$buildUrlToLineMap(GuiMessage guimessage) {
        Map<String, GuiMessage.Line> result = new HashMap<>();
        for (GuiMessage.Line line : trimmedMessages) {
            if (line.addedTime() != guimessage.addedTime())
                break;

            for (String url : discord_chat_mod$findImageUrlsInLine(line.content()))
                result.putIfAbsent(url, line);
        }

        return result;
    }

    @Unique
    private Component discord_chat_mod$createImagePlaceholderComponent(AbstractImage image, GuiMessage.Line line, boolean isEmbed) {
        AtomicInteger embedColor = new AtomicInteger(ColorUtils.Color.DISCORD_DEFAULT_COLOR);
        if (isEmbed){
            line.content().accept((index, style, codePoint) -> {
                if (style != null && style.getColor() != null)
                    embedColor.set(style.getColor().getValue());
                return false;
            });
        }

        MutableComponent base = isEmbed
                ? Component.literal(EmbedToComponentConverter.BORDER_SIDE).withStyle(style -> style.withColor(embedColor.get()))
                : Component.empty();

        MutableComponent content = Component.literal(" ".repeat(image.imageSize.width() / minecraft.font.width(" ")));

        return base.append(content)
                .withStyle(style -> style
                .withHoverEvent(new HoverEvent(HoverEvent.Action.SHOW_TEXT, MinecraftLocaleProvider.Command.clickToOpenImage()))
                .withClickEvent(new ClickEvent(ClickEvent.Action.RUN_COMMAND, OPEN_IMAGE_COMMAND + image.url))
        );
    }

    @Unique
    private boolean discord_chat_mod$isEmbedMessage(GuiMessage.Line line) {
        AtomicBoolean isEmbed = new AtomicBoolean(false);
        line.content().accept((index, style, codePoint) -> {
            isEmbed.set(codePoint == EmbedToComponentConverter.BORDER_SIDE_CHAR);
            return false;
        });

        return isEmbed.get();
    }

    @Unique
    private ImagePlaceholder discord_chat_mod$parsePlaceholder(FormattedCharSequence line) {
        ImagePlaceholder[] result = {ImagePlaceholder.NONE};

        line.accept((index, style, codePoint) -> {
            ClickEvent click = style.getClickEvent();
            if (click != null && click.getAction() == ClickEvent.Action.RUN_COMMAND
                    && click.getValue().startsWith(OPEN_IMAGE_COMMAND)) {
                result[0] = new ImagePlaceholder(
                        click.getValue().substring(OPEN_IMAGE_COMMAND.length()),
                        codePoint == EmbedToComponentConverter.BORDER_SIDE_CHAR
                );
                return false;
            }
            return true;
        });

        return result[0];
    }

    @Unique
    private ImagePlaceholder discord_chat_mod$resolvePlaceholder(GuiMessage.Line line) {
        ImageMessageLine accessor = (ImageMessageLine) (Object) line;
        ImagePlaceholder placeholder = accessor.discord_chat_mod$getPlaceholder();
        if (placeholder == null) {
            placeholder = discord_chat_mod$parsePlaceholder(line.content());
            accessor.discord_chat_mod$setPlaceholder(placeholder);
        }
        return placeholder;
    }

    @Unique
    private boolean discord_chat_mod$isImageAnchorLine(int trimmedIndex, GuiMessage.Line line, ImagePlaceholder placeholder) {
        int olderIndex = trimmedIndex + 1;
        if (olderIndex >= trimmedMessages.size())
            return true;

        GuiMessage.Line older = trimmedMessages.get(olderIndex);
        return older.addedTime() != line.addedTime()
                || !placeholder.url().equals(discord_chat_mod$resolvePlaceholder(older).url());
    }

    @Inject(
            method = "addMessage(Lnet/minecraft/network/chat/Component;Lnet/minecraft/network/chat/MessageSignature;Lnet/minecraft/client/GuiMessageTag;)V",
            at = @At("TAIL")
    )
    private void addMessage(Component chatComponent, MessageSignature headerSignature, GuiMessageTag tag, CallbackInfo ci) {
        if (allMessages.isEmpty() || trimmedMessages.isEmpty())
            return;

        GuiMessage guimessage = allMessages.get(0);
        List<String> componentUrls = discord_chat_mod$getComponentUrls(guimessage.content());
        if (componentUrls.isEmpty())
            return;

        GuiMessage.Line bottomLine = trimmedMessages.get(0);
        Map<String, GuiMessage.Line> urlToLineObject = discord_chat_mod$buildUrlToLineMap(guimessage);

        loadImagesParallel(componentUrls).thenAccept(loadedImages -> {
            int allMessagesInsertIndex = allMessages.indexOf(guimessage);
            if (allMessagesInsertIndex == -1)
                return;

            List<Map.Entry<AbstractImage, GuiMessage.Line>> imageLines = new ArrayList<>();
            for (AbstractImage image : loadedImages) {
                if (image == null)
                    continue;
                GuiMessage.Line targetLine = urlToLineObject.getOrDefault(image.url, bottomLine);
                imageLines.add(Map.entry(image, targetLine));
            }

            Map<GuiMessage.Line, Integer> actualLineIndexMap = new HashMap<>();
            for (var entry : imageLines)
                actualLineIndexMap.computeIfAbsent(entry.getValue(), trimmedMessages::indexOf);

            imageLines.sort((a, b) ->
                    Integer.compare(actualLineIndexMap.get(b.getValue()), actualLineIndexMap.get(a.getValue())));

            for (var entry : imageLines) {
                AbstractImage image = entry.getKey();
                GuiMessage.Line targetLine = entry.getValue();
                int insertIndex = actualLineIndexMap.get(targetLine);
                if (insertIndex == -1)
                    continue;

                int linesCount = discord_chat_mod$getImageLinesCount(image.imageSize.height());
                boolean isEmbed = discord_chat_mod$isEmbedMessage(targetLine);
                Component imageComponent = discord_chat_mod$createImagePlaceholderComponent(image, targetLine, isEmbed);
                FormattedCharSequence imageSequence = imageComponent.getVisualOrderText();
                ImagePlaceholder placeholder = new ImagePlaceholder(image.url, isEmbed);

                for (int i = 0; i < linesCount; i++) {
                    GuiMessage.Line imageLine = new GuiMessage.Line(guimessage.addedTime(), imageSequence, tag, true);
                    ((ImageMessageLine) (Object) imageLine).discord_chat_mod$setPlaceholder(placeholder);
                    trimmedMessages.add(insertIndex, imageLine);
                }

                for (int i = 0; i < linesCount; i++)
                    allMessages.add(allMessagesInsertIndex, new GuiMessage(guimessage.addedTime(), imageComponent, headerSignature, tag));
                allMessagesInsertIndex += linesCount;
            }
        });
    }

    @ModifyConstant(method = "addMessage(Lnet/minecraft/network/chat/Component;Lnet/minecraft/network/chat/MessageSignature;ILnet/minecraft/client/GuiMessageTag;Z)V", constant = @Constant(intValue = 100), require = 0)
    private int modifyChatHistoryLimit(int original) {
        return ClientConfig.MAX_CHAT_HISTORY.get();
    }

    @Inject(method = "addMessage(Lnet/minecraft/network/chat/Component;Lnet/minecraft/network/chat/MessageSignature;ILnet/minecraft/client/GuiMessageTag;Z)V",
            at = @At(
                    value = "INVOKE",
                    target = "Ljava/util/List;add(ILjava/lang/Object;)V",
                    ordinal = 1,
                    shift = At.Shift.AFTER
            )
    )
    private void removeOldFromAllMessages(CallbackInfo ci) {
        while(allMessages.size() > ClientConfig.MAX_CHAT_HISTORY.get()) {
            int parentAddedTime = allMessages.get(allMessages.size() - 1).addedTime();

            do allMessages.remove(allMessages.size() - 1);
            while (!allMessages.isEmpty() && allMessages.get(allMessages.size() - 1).addedTime() == parentAddedTime);
        }
    }

    @Inject(method = "addMessage(Lnet/minecraft/network/chat/Component;Lnet/minecraft/network/chat/MessageSignature;ILnet/minecraft/client/GuiMessageTag;Z)V",
            at = @At(
                    value = "INVOKE",
                    target = "Ljava/util/List;add(ILjava/lang/Object;)V",
                    ordinal = 0,
                    shift = At.Shift.BY,
                    by = 2
            )
    )
    private void removeOldFromTrimmedMessages(CallbackInfo ci) {
        while(trimmedMessages.size() > ClientConfig.MAX_CHAT_HISTORY.get()) {
            int parentAddedTime = trimmedMessages.get(trimmedMessages.size() - 1).addedTime();

            do trimmedMessages.remove(trimmedMessages.size() - 1);
            while (!trimmedMessages.isEmpty() && trimmedMessages.get(trimmedMessages.size() - 1).addedTime() == parentAddedTime);
        }
    }

    @Inject(method = "render", at = @At("TAIL"))
    private void render(GuiGraphics graphics, int tickCount, int mouseX, int mouseY, CallbackInfo ci){
        if (IMAGE_CACHE.isEmpty())
            return;

        float chatScale = (float) getScale();
        int chatBottomY = Mth.floor((graphics.guiHeight() - 40) / chatScale);
        int lineHeight = getLineHeight();
        int chatTopY = chatBottomY - lineHeight * getLinesPerPage();
        int chatTopYWithMargin = chatTopY - Mth.ceil(MAX_HEIGHT);
        boolean isChatFocused = isChatFocused();

        graphics.pose().pushPose();
        graphics.pose().translate(4.0F, 0.0F, 50.0F);
        graphics.pose().scale(chatScale, chatScale, 1f);

        for (int i = 0; i + chatScrollbarPos < trimmedMessages.size(); ++i) {
            int messageY = chatBottomY - i * lineHeight;
            if (messageY < chatTopYWithMargin)
                break;

            int trimmedIndex = i + chatScrollbarPos;
            GuiMessage.Line line = trimmedMessages.get(trimmedIndex);
            if (tickCount - line.addedTime() >= 200 && !isChatFocused)
                continue;

            ImagePlaceholder placeholder = discord_chat_mod$resolvePlaceholder(line);
            if (placeholder.isNone())
                continue;
            if (!discord_chat_mod$isImageAnchorLine(trimmedIndex, line, placeholder))
                continue;

            AbstractImage abstractImage = IMAGE_CACHE.get(placeholder.url());
            if (abstractImage == null)
                continue;

            ResourceLocation resourceLocation = abstractImage.isSpoilerAndNotOpened()
                    ? abstractImage.spoilerResourceLocation
                    : abstractImage.getRenderFrame();

            ImageSize imageSize = abstractImage.imageSize;
            int imageWidth = imageSize.width();
            int imageHeight = imageSize.height();
            int visibleHeight = imageHeight;

            int startX = placeholder.embedded()
                    ? minecraft.font.width(EmbedToComponentConverter.BORDER_SIDE_WITH_SPACE)
                    : 0;

            int startY = messageY - lineHeight / 2;
            int startV = 0;
            if (startY < chatTopY){
                startV = Math.abs(chatTopY - startY);
                visibleHeight -= startV;
                startY = chatTopY;
            }

            int endY = startY + imageHeight;
            if (endY > chatBottomY)
                visibleHeight -= Math.abs(endY - chatBottomY);

            graphics.blit(resourceLocation,
                    startX, startY,               // x, y
                    0, startV,                    // u, v
                    imageWidth, visibleHeight,    // size on screen
                    imageWidth, imageHeight       // real image size
            );

            if (abstractImage.isSpoilerAndNotOpened()) {
                Component spoilerText = MinecraftLocaleProvider.spoiler()
                        .setStyle(Style.EMPTY.withBold(true));
                float maxScale = 1.5f;
                float scaleX = (imageWidth / MAX_WIDTH) * maxScale;
                float scaleY = (imageHeight / MAX_HEIGHT) * maxScale;
                float scale = Mth.clamp(Math.min(scaleX, scaleY), 0.5f, maxScale);

                int originalTextWidth = minecraft.font.width(spoilerText);
                int originalTextHeight = minecraft.font.lineHeight;

                int centerX = imageWidth / 2;
                int fullCenterY = messageY - (lineHeight / 2) + imageHeight / 2;

                if (fullCenterY >= chatTopY && fullCenterY <= chatBottomY) {
                    int textX = centerX - (int)(originalTextWidth * scale / 2);
                    int textY = fullCenterY - (int)(originalTextHeight * scale / 2);

                    graphics.pose().pushPose();
                    graphics.pose().translate(textX, textY, 1);
                    graphics.pose().scale(scale, scale, 1f);

                    graphics.drawString(minecraft.font,
                            spoilerText,
                            0, 0,
                            0xFFFFFFFF,
                            true
                    );

                    graphics.pose().popPose();
                }
            }
        }

        graphics.pose().popPose();
    }
}
