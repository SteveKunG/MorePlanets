package com.stevekung.moreplanets.utils.items.tools;

import com.google.common.collect.HashMultimap;
import com.google.common.collect.Multimap;
import com.stevekung.moreplanets.core.MorePlanetsMod;
import com.stevekung.moreplanets.utils.BlocksItemsRegistry;
import com.stevekung.moreplanets.utils.items.MPItemCategory;
import micdoodle8.mods.galacticraft.api.item.ElectricItemHelper;
import net.minecraft.block.Block;
import net.minecraft.block.BlockDirt;
import net.minecraft.block.state.IBlockState;
import net.minecraft.client.util.ITooltipFlag;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.ai.attributes.AttributeModifier;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Blocks;
import net.minecraft.init.SoundEvents;
import net.minecraft.inventory.EntityEquipmentSlot;
import net.minecraft.item.ItemHoe;
import net.minecraft.item.ItemStack;
import net.minecraft.util.*;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import net.minecraftforge.event.ForgeEventFactory;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;

import javax.annotation.Nullable;
import java.util.List;

public class ItemElectricHoeMP extends ItemHoe implements IElectricToolMP
{
    private final String name;
    private final float maxPower;

    public ItemElectricHoeMP(String name, ToolMaterial material, float maxPower)
    {
        super(material);
        this.setMaxDamage(100);
        this.setNoRepair();
        this.setTranslationKey(name);
        this.name = name;
        this.maxPower = maxPower;
    }

    @Override
    public float getMaxElectricityStored(ItemStack itemStack)
    {
        return this.maxPower;
    }

    @Override
    public boolean hitEntity(ItemStack itemStack, EntityLivingBase living, EntityLivingBase holder)
    {
        if (this.hasEnergy(itemStack))
        {
            this.useEnergy(itemStack);
            return true;
        }
        return false;
    }

    @Override
    public EnumActionResult onItemUse(EntityPlayer player, World world, BlockPos pos, EnumHand hand, EnumFacing facing, float hitX, float hitY, float hitZ)
    {
        ItemStack itemStack = player.getHeldItem(hand);

        if (this.hasEnergy(itemStack))
        {
            if (!player.canPlayerEdit(pos.offset(facing), facing, itemStack))
            {
                return EnumActionResult.FAIL;
            }
            else
            {
                int hook = ForgeEventFactory.onHoeUse(itemStack, player, world, pos);
                IBlockState iblockstate = world.getBlockState(pos);
                Block block = iblockstate.getBlock();

                if (hook != 0)
                {
                    return hook > 0 ? EnumActionResult.SUCCESS : EnumActionResult.FAIL;
                }
                if (facing != EnumFacing.DOWN && world.isAirBlock(pos.up()))
                {
                    if (block == Blocks.GRASS || block == Blocks.GRASS_PATH)
                    {
                        this.setBlock(itemStack, player, world, pos, Blocks.FARMLAND.getDefaultState());
                        return EnumActionResult.SUCCESS;
                    }
                    if (block == Blocks.DIRT)
                    {
                        if (iblockstate.getValue(BlockDirt.VARIANT) == BlockDirt.DirtType.COARSE_DIRT)
                        {
                            this.setBlock(itemStack, player, world, pos, Blocks.DIRT.getDefaultState().withProperty(BlockDirt.VARIANT, BlockDirt.DirtType.DIRT));
                            return EnumActionResult.SUCCESS;
                        }
                        this.setBlock(itemStack, player, world, pos, Blocks.FARMLAND.getDefaultState());
                        return EnumActionResult.SUCCESS;
                    }
                }
                return EnumActionResult.PASS;
            }
        }
        return EnumActionResult.PASS;
    }

    @Override
    protected void setBlock(ItemStack itemStack, EntityPlayer player, World world, BlockPos pos, IBlockState state)
    {
        world.playSound(player, pos, SoundEvents.ITEM_HOE_TILL, SoundCategory.BLOCKS, 1.0F, 1.0F);

        if (!world.isRemote)
        {
            world.setBlockState(pos, state, 11);
            this.useEnergy(itemStack);
        }
    }

    @Override
    public Multimap<String, AttributeModifier> getAttributeModifiers(EntityEquipmentSlot slot, ItemStack itemStack)
    {
        return this.hasEnergy(itemStack) ? super.getAttributeModifiers(slot, itemStack) : HashMultimap.create();
    }

    @Override
    @SideOnly(Side.CLIENT)
    public void addInformation(ItemStack itemStack, @Nullable World world, List<String> list, ITooltipFlag flag)
    {
        this.addEnergyInformation(itemStack, list);
    }

    @Override
    public void onCreated(ItemStack itemStack, World world, EntityPlayer player)
    {
        this.setElectricity(itemStack, 0);
    }

    @Override
    public void getSubItems(CreativeTabs creativeTabs, NonNullList<ItemStack> list)
    {
        if (BlocksItemsRegistry.isItemTab(creativeTabs))
        {
            list.add(ElectricItemHelper.getWithCharge(new ItemStack(this), this.getMaxElectricityStored(new ItemStack(this))));
        }
    }

    @Override
    public CreativeTabs getCreativeTab()
    {
        return MorePlanetsMod.ITEM_TAB;
    }

    @Override
    public MPItemCategory getItemCategory()
    {
        return MPItemCategory.HOE;
    }

    @Override
    public String getModelName()
    {
        return this.name;
    }
}