package com.stevekung.moreplanets.utils.items.tools;

import com.google.common.collect.HashMultimap;
import com.google.common.collect.Multimap;
import com.stevekung.moreplanets.core.MorePlanetsMod;
import com.stevekung.moreplanets.utils.BlocksItemsRegistry;
import com.stevekung.moreplanets.utils.items.MPItemCategory;
import micdoodle8.mods.galacticraft.api.item.ElectricItemHelper;
import net.minecraft.block.state.IBlockState;
import net.minecraft.client.util.ITooltipFlag;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.ai.attributes.AttributeModifier;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.inventory.EntityEquipmentSlot;
import net.minecraft.item.EnumAction;
import net.minecraft.item.ItemStack;
import net.minecraft.item.ItemSword;
import net.minecraft.util.ActionResult;
import net.minecraft.util.EnumActionResult;
import net.minecraft.util.EnumHand;
import net.minecraft.util.NonNullList;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;

import javax.annotation.Nullable;
import java.util.List;

public class ItemElectricSwordMP extends ItemSword implements IElectricToolMP
{
    private final String name;
    private final float maxPower;

    public ItemElectricSwordMP(String name, ToolMaterial material, float maxPower)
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
    public float getDestroySpeed(ItemStack itemStack, IBlockState state)
    {
        return this.hasEnergy(itemStack) ? super.getDestroySpeed(itemStack, state) : 0.0F;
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
    public boolean onBlockDestroyed(ItemStack itemStack, World world, IBlockState state, BlockPos pos, EntityLivingBase entityLiving)
    {
        if (state.getBlockHardness(world, pos) > 0.0F && this.hasEnergy(itemStack))
        {
            this.useEnergy(itemStack);
        }
        return true;
    }

    @Override
    public EnumAction getItemUseAction(ItemStack itemStack)
    {
        if (this.hasEnergy(itemStack))
        {
            return EnumAction.BLOCK;
        }
        return EnumAction.NONE;
    }

    @Override
    public int getMaxItemUseDuration(ItemStack itemStack)
    {
        if (this.hasEnergy(itemStack))
        {
            return 72000;
        }
        return 0;
    }

    @Override
    public ActionResult<ItemStack> onItemRightClick(World world, EntityPlayer player, EnumHand hand)
    {
        ItemStack itemStack = player.getHeldItem(hand);

        if (this.hasEnergy(itemStack))
        {
            player.setActiveHand(hand);
            return new ActionResult<>(EnumActionResult.SUCCESS, itemStack);
        }
        else
        {
            return new ActionResult<>(EnumActionResult.PASS, itemStack);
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
    public boolean getIsRepairable(ItemStack toRepair, ItemStack repair)
    {
        return false;
    }

    @Override
    public MPItemCategory getItemCategory()
    {
        return MPItemCategory.SWORD;
    }

    @Override
    public String getModelName()
    {
        return this.name;
    }
}