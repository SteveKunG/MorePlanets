package com.stevekung.moreplanets.utils;

import net.minecraft.item.ItemStack;

import java.util.List;

public interface ItemDescription
{
    void addDescription(ItemStack itemStack, List<String> list);
}