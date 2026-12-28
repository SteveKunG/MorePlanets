package com.stevekung.moreplanets.items;

import com.stevekung.lib.utils.JsonUtils;
import com.stevekung.lib.utils.LangUtils;
import com.stevekung.moreplanets.utils.items.ItemBaseMP;
import micdoodle8.mods.galacticraft.api.world.IGalacticraftWorldProvider;
import micdoodle8.mods.galacticraft.core.util.GCCoreUtil;
import micdoodle8.mods.galacticraft.core.util.WorldUtil;
import net.minecraft.client.util.ITooltipFlag;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.ActionResult;
import net.minecraft.util.EnumActionResult;
import net.minecraft.util.EnumHand;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.text.TextComponentTranslation;
import net.minecraft.world.World;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;

import javax.annotation.Nullable;
import java.util.List;

public class ItemSpaceWarperCore extends ItemBaseMP
{
    public ItemSpaceWarperCore(String name)
    {
        super(name);
        this.setMaxStackSize(1);
    }

    @Override
    public ActionResult<ItemStack> onItemRightClick(World world, EntityPlayer player, EnumHand hand)
    {
        ItemStack itemStack = player.getHeldItem(hand);

        if (!player.world.isRemote)
        {
            if (player.isSneaking())
            {
                if (GCCoreUtil.getDimensionID(world) == 0 || world.provider instanceof IGalacticraftWorldProvider)
                {
                    if (!ItemSpaceWarperCore.isLinked(itemStack))
                    {
                        if (!itemStack.hasTagCompound())
                        {
                            itemStack.setTagCompound(new NBTTagCompound());
                        }
                        itemStack.getTagCompound().setInteger("DimensionID", GCCoreUtil.getDimensionID(world));
                        itemStack.getTagCompound().setString("DimensionName", WorldUtil.getProviderForDimensionServer(GCCoreUtil.getDimensionID(world)).getDimensionType().getName());
                        itemStack.getTagCompound().setInteger("X", MathHelper.floor(player.posX));
                        itemStack.getTagCompound().setInteger("Y", MathHelper.floor(player.posY));
                        itemStack.getTagCompound().setInteger("Z", MathHelper.floor(player.posZ));
                        itemStack.getTagCompound().setFloat("Pitch", player.rotationPitch);
                        itemStack.getTagCompound().setFloat("Yaw", player.rotationYaw);
                        player.sendMessage(new TextComponentTranslation("gui.warp_core_data_add.message"));
                        return new ActionResult<>(EnumActionResult.SUCCESS, itemStack);
                    }
                    else
                    {
                        player.sendMessage(new TextComponentTranslation("gui.warp_core_data_add_fail.message"));
                    }
                }
                else
                {
                    player.sendMessage(new TextComponentTranslation("gui.space_dimension_only.message").setStyle(JsonUtils.red()));
                }
            }
        }
        return new ActionResult<>(EnumActionResult.PASS, itemStack);
    }

    @Override
    @SideOnly(Side.CLIENT)
    public void addInformation(ItemStack itemStack, @Nullable World world, List<String> list, ITooltipFlag flag)
    {
        if (!ItemSpaceWarperCore.isLinked(itemStack))
        {
            list.add(LangUtils.translate("desc.space_warper_core"));
            return;
        }
        list.add("Destination: " + itemStack.getTagCompound().getInteger("X") + " " + itemStack.getTagCompound().getInteger("Y") + " " + itemStack.getTagCompound().getInteger("Z"));
        list.add("Dimension ID: " + itemStack.getTagCompound().getInteger("DimensionID"));
        list.add("Dimension Name: " + itemStack.getTagCompound().getString("DimensionName"));
    }

    /**
     * An item can have a tag without a destination, for example after it was renamed in an anvil
     */
    public static boolean isLinked(ItemStack itemStack)
    {
        return itemStack.hasTagCompound() && itemStack.getTagCompound().hasKey("DimensionID");
    }
}