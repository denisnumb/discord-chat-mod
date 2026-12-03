package com.denisnumb.discord_chat_mod.mixin;

import com.denisnumb.discord_chat_mod.linking.features.JoinGate;
import com.mojang.authlib.GameProfile;
import net.minecraft.network.chat.Component;
import net.minecraft.server.players.PlayerList;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.net.SocketAddress;

@Mixin(PlayerList.class)
public abstract class PlayerListLoginMixin {
    @Inject(method = "canPlayerLogin", at = @At("RETURN"), cancellable = true)
    private void discordChatMod$checkAccountLink(SocketAddress address, GameProfile profile, CallbackInfoReturnable<Component> cir) {
        JoinGate.checkLogin(profile.getId(), profile.getName(), cir.getReturnValue())
                .ifPresent(cir::setReturnValue);
    }
}
