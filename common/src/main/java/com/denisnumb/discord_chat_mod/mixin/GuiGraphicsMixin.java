package com.denisnumb.discord_chat_mod.mixin;

import com.denisnumb.discord_chat_mod.emoji.EmojiLayout;
import com.denisnumb.discord_chat_mod.emoji.EmojiLayoutCache;
import com.denisnumb.discord_chat_mod.utils.ColorUtils;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.FormattedCharSequence;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(GuiGraphics.class)
public abstract class GuiGraphicsMixin {
    @Shadow public abstract void blit(ResourceLocation atlasLocation, int x, int y, float uOffset, float vOffset, int width, int height, int textureWidth, int textureHeight);

    @Shadow public abstract int drawString(Font font, FormattedCharSequence text, int x, int y, int color, boolean dropShadow);

    @Inject(method = "fill(IIIII)V", at = @At("HEAD"), cancellable = true)
    private void skipTransparentImageTag(int x1, int y1, int x2, int y2, int color, CallbackInfo ci) {
        if ((color & 0xFFFFFF) == (ColorUtils.Color.TRANSPARENT_IMAGE_TAG_COLOR & 0xFFFFFF))
            ci.cancel();
    }

    @Inject(method = "drawString(Lnet/minecraft/client/gui/Font;Ljava/lang/String;IIIZ)I",
            at = @At("HEAD"), cancellable = true)
    private void drawStringWithEmojis(Font font, String text, int x, int y, int color, boolean shadow,
                                     CallbackInfoReturnable<Integer> cir) {
        if (text == null || EmojiLayoutCache.replaceForWidth(text).equals(text))
            return;

        cir.setReturnValue(drawString(font, Component.literal(text).getVisualOrderText(), x, y, color, shadow));
    }

    @ModifyVariable(
            method = "drawString(Lnet/minecraft/client/gui/Font;Lnet/minecraft/util/FormattedCharSequence;IIIZ)I",
            at = @At("HEAD"),
            argsOnly = true
    )
    private FormattedCharSequence handleCustomDiscordEmojis(FormattedCharSequence text, Font font,
                                                           FormattedCharSequence originalText, int x, int y) {
        EmojiLayout layout = EmojiLayoutCache.get(font, text);
        if (layout.isEmpty())
            return text;

        for (EmojiLayout.Slot slot : layout.slots()) {
            blit(slot.image().getRenderFrame(),
                    x + slot.xOffset(), y - 1, 0, 0, 9, 9, 9, 9);
        }

        return layout.replaced();
    }
}
