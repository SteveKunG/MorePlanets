package com.stevekung.moreplanets.utils.itemblocks;

import micdoodle8.mods.galacticraft.api.item.GCRarity;
import net.minecraft.block.Block;
import net.minecraft.item.ItemBlock;
import net.minecraft.item.ItemStack;

public class ItemBlockMP extends ItemBlock implements GCRarity
{
    public ItemBlockMP(Block block)
    {
        super(block);
    }

    @Override
    public String getItemStackDisplayName(ItemStack itemStack)
    {
        return this.block instanceof ItemRarity && ((ItemRarity) this.block).getRarityColor() != null ? ((ItemRarity) this.block).getRarityColor().toColoredFont() + super.getItemStackDisplayName(itemStack) : super.getItemStackDisplayName(itemStack);
    }
}