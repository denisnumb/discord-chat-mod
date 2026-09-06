package com.denisnumb.discord_chat_mod.mixin;

import com.denisnumb.discord_chat_mod.ColorUtils;
import com.denisnumb.discord_chat_mod.config.ConfigProvider;
import com.denisnumb.discord_chat_mod.chat_images.model.AbstractImage;
import com.denisnumb.discord_chat_mod.chat_images.model.AnimatedImage;
import com.denisnumb.discord_chat_mod.chat_images.model.Image;
import com.denisnumb.discord_chat_mod.discord.data_providers.CustomEmojiProvider;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.FormattedCharSequence;
import org.jetbrains.annotations.Nullable;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.regex.Matcher;

import static com.denisnumb.discord_chat_mod.utils.EmojiUtils.EMOJI_PATTERN;
import static com.denisnumb.discord_chat_mod.utils.MinecraftUtils.subFormattedCharSequence;

@Mixin(GuiGraphics.class)
public abstract class GuiGraphicsMixin {
    @Shadow public abstract void blit(ResourceLocation atlasLocation, int x, int y, float uOffset, float vOffset, int width, int height, int textureWidth, int textureHeight);
    @Shadow @Final private PoseStack pose;
    @Shadow @Final private MultiBufferSource.BufferSource bufferSource;
    @Shadow private void flushIfUnmanaged(){}

    @Inject(
            method = "fill(IIIII)V",
            at = @At("HEAD"),
            cancellable = true
    )
    private void discord_minecraft_chat$skipTransparentSentinelFill(int i, int j, int k, int l, int color, CallbackInfo ci) {
        if ((color & 0xFFFFFF) == (ColorUtils.Color.TRANSPARENT_IMAGE_TAG_COLOR & 0xFFFFFF))
            ci.cancel();
    }

    @Unique
    private int discord_chat_mod$drawInBatch(Font font, FormattedCharSequence text, int x, int y, int color, boolean dropShadow) {
        int result = font.drawInBatch(text, x, y, color, dropShadow, pose.last().pose(), bufferSource, Font.DisplayMode.NORMAL, 0, 15728880);
        this.flushIfUnmanaged();

        return result;
    }

    @Unique
    private int discord_chat_mod$drawInBatch(Font font, @Nullable String string, int x, int y, int color, boolean dropShadow) {
        if (string == null) {
            return 0;
        } else {
            int result = font.drawInBatch(string, x, y, color, dropShadow, pose.last().pose(), bufferSource, Font.DisplayMode.NORMAL, 0, 15728880, font.isBidirectional());
            this.flushIfUnmanaged();
            return result;
        }
    }

    @Inject(method = "drawString(Lnet/minecraft/client/gui/Font;Ljava/lang/String;IIIZ)I", at = @At("HEAD"), cancellable = true)
    public void drawString(Font font, String text, int x, int y, int color, boolean dropShadow, CallbackInfoReturnable<Integer> cir){
        Matcher matcher = EMOJI_PATTERN.matcher(text);

        if (ConfigProvider.getConfig().isEmojifulCompatibilityEnabled()
                || !matcher.find()
                || CustomEmojiProvider.CLIENT_EMOJI_CACHE.isEmpty()) {
            cir.setReturnValue(discord_chat_mod$drawInBatch(font, text, x, y, color, dropShadow));
            return;
        }

        int currentX = x;
        int lastEnd = 0;

        do {
            AbstractImage abstractImage = CustomEmojiProvider.CLIENT_EMOJI_CACHE.get(matcher.group(1));

            if (matcher.start() > lastEnd) {
                String before = text.substring(lastEnd, matcher.start());
                currentX = discord_chat_mod$drawInBatch(font, before, currentX, y, color, dropShadow);
            }

            if (abstractImage != null) {
                ResourceLocation emoji = abstractImage instanceof AnimatedImage emojiGif
                        ? emojiGif.getCurrentFrame()
                        : ((Image) abstractImage).resourceLocation;

                Minecraft.getInstance().getTextureManager().bindForSetup(emoji);
                int emojiSize = 9;
                blit(emoji, currentX, y-1, 0, 0, emojiSize, emojiSize, emojiSize, emojiSize);
                currentX += emojiSize;
            } else {
                String notFound = text.substring(matcher.start(), matcher.end());
                currentX = discord_chat_mod$drawInBatch(font, notFound, currentX, y, color, dropShadow);
            }

            lastEnd = matcher.end();
        } while (matcher.find());

        if (lastEnd < text.length()) {
            String rest = text.substring(lastEnd);
            currentX = discord_chat_mod$drawInBatch(font, rest, currentX, y, color, dropShadow);
        }

        cir.setReturnValue(currentX);
    }

    @Inject(method = "drawString(Lnet/minecraft/client/gui/Font;Lnet/minecraft/util/FormattedCharSequence;IIIZ)I", at = @At("HEAD"), cancellable = true)
    public void drawString(Font font, FormattedCharSequence text, int x, int y, int color, boolean dropShadow, CallbackInfoReturnable<Integer> cir) {
        StringBuilder rawTextBuilder = new StringBuilder();
        text.accept((index, style, codePoint) -> {
            rawTextBuilder.appendCodePoint(codePoint);
            return true;
        });

        String rawText = rawTextBuilder.toString();
        Matcher matcher = EMOJI_PATTERN.matcher(rawText);

        if (ConfigProvider.getConfig().isEmojifulCompatibilityEnabled()
                || !matcher.find()
                || CustomEmojiProvider.CLIENT_EMOJI_CACHE.isEmpty()) {
            cir.setReturnValue(discord_chat_mod$drawInBatch(font, text, x, y, color, dropShadow));
            return;
        }

        int currentX = x;
        int lastEnd = 0;

        do {
            AbstractImage abstractImage = CustomEmojiProvider.CLIENT_EMOJI_CACHE.get(matcher.group(1));

            if (matcher.start() > lastEnd) {
                FormattedCharSequence beforeSeq = subFormattedCharSequence(text, lastEnd, matcher.start());
                currentX = discord_chat_mod$drawInBatch(font, beforeSeq, currentX, y, color, dropShadow);
            }

            if (abstractImage != null) {
                ResourceLocation emoji = abstractImage instanceof AnimatedImage emojiGif
                        ? emojiGif.getCurrentFrame()
                        : ((Image) abstractImage).resourceLocation;

                Minecraft.getInstance().getTextureManager().bindForSetup(emoji);
                int emojiSize = 9;
                blit(emoji, currentX, y-1, 0, 0, emojiSize, emojiSize, emojiSize, emojiSize);
                currentX += emojiSize;
            } else {
                FormattedCharSequence notFound = subFormattedCharSequence(text, matcher.start(), matcher.end());
                currentX = discord_chat_mod$drawInBatch(font, notFound, currentX, y, color, dropShadow);
            }

            lastEnd = matcher.end();
        } while (matcher.find());

        if (lastEnd < rawText.length()) {
            FormattedCharSequence restSeq = subFormattedCharSequence(text, lastEnd, Integer.MAX_VALUE);
            currentX = discord_chat_mod$drawInBatch(font, restSeq, currentX, y, color, dropShadow);
        }

        cir.setReturnValue(currentX);
    }
}
