package com.denisnumb.discord_chat_mod.utils;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.EnchantedBookItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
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

    public static List<Component> getEnchantmentNames(ItemStack stack) {
        CompoundTag tag = stack.getTag();
        int hideFlags = tag == null ? 0 : tag.getInt("HideFlags");
        boolean stored = stack.is(Items.ENCHANTED_BOOK);
        ItemStack.TooltipPart tooltipPart = stored
                ? ItemStack.TooltipPart.ADDITIONAL
                : ItemStack.TooltipPart.ENCHANTMENTS;
        if ((hideFlags & tooltipPart.getMask()) != 0)
            return List.of();

        ListTag enchantments = stored ? EnchantedBookItem.getEnchantments(stack) : stack.getEnchantmentTags();
        List<Component> result = new ArrayList<>();
        ItemStack.appendEnchantmentNames(result, enchantments);
        return result;
    }
}
