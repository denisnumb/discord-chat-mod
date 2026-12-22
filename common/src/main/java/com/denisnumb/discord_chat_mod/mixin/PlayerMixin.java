package com.denisnumb.discord_chat_mod.mixin;

import com.denisnumb.discord_chat_mod.linking.features.LinkedPlayerDisplayName;
import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;

@Mixin(Player.class)
public abstract class PlayerMixin {
    @WrapMethod(method = "getDisplayName")
    private Component discordChatMod$formatLinkedDisplayName(Operation<Component> original) {
        Component displayName = original.call();
        return (Player) (Object) this instanceof ServerPlayer player
                ? LinkedPlayerDisplayName.apply(player, displayName)
                : displayName;
    }
}
