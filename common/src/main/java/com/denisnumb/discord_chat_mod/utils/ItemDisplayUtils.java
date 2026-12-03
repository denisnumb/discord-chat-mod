package com.denisnumb.discord_chat_mod.utils;

import net.minecraft.core.RegistryAccess;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.enchantment.ItemEnchantments;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;

public final class ItemDisplayUtils {
    private ItemDisplayUtils() {}

    public static ItemStack getDisplayedItem(@Nullable Entity entity) {
        if (!(entity instanceof LivingEntity livingEntity))
            return ItemStack.EMPTY;

        ItemStack stack = livingEntity.getMainHandItem().isEmpty()
                ? livingEntity.getOffhandItem()
                : livingEntity.getMainHandItem();

        return stack.copy();
    }

    public static Component getHoverableName(ItemStack stack) {
        return stack.getDisplayName();
    }

    public static List<Component> getEnchantmentNames(ItemStack stack, RegistryAccess registryAccess) {
        if (stack.has(DataComponents.HIDE_TOOLTIP))
            return List.of();

        Item.TooltipContext context = Item.TooltipContext.of(registryAccess);
        List<Component> result = new ArrayList<>();
        if (!stack.has(DataComponents.HIDE_ADDITIONAL_TOOLTIP))
            stack.getOrDefault(DataComponents.STORED_ENCHANTMENTS, ItemEnchantments.EMPTY)
                    .addToTooltip(context, result::add, TooltipFlag.NORMAL);
        stack.getOrDefault(DataComponents.ENCHANTMENTS, ItemEnchantments.EMPTY)
                .addToTooltip(context, result::add, TooltipFlag.NORMAL);
        return result;
    }
}
