package com.stevekung.moreplanets.blocks;

import com.stevekung.lib.utils.JsonUtils;
import com.stevekung.moreplanets.core.MorePlanetsMod;
import com.stevekung.moreplanets.init.MPBlocks;
import com.stevekung.moreplanets.init.MPItems;
import com.stevekung.moreplanets.items.ItemSpaceWarperCore;
import com.stevekung.moreplanets.tileentity.TileEntitySpaceWarpPadFull;
import com.stevekung.moreplanets.utils.LoggerMP;
import com.stevekung.moreplanets.utils.TeleportUtils;
import com.stevekung.moreplanets.utils.blocks.BlockAdvancedTileMP;
import micdoodle8.mods.galacticraft.api.block.IPartialSealableBlock;
import micdoodle8.mods.galacticraft.core.tile.IMultiBlock;
import net.minecraft.block.Block;
import net.minecraft.block.SoundType;
import net.minecraft.block.material.Material;
import net.minecraft.block.state.BlockFaceShape;
import net.minecraft.block.state.IBlockState;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.SoundEvents;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.EnumHand;
import net.minecraft.util.SoundCategory;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.RayTraceResult;
import net.minecraft.util.text.TextComponentTranslation;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;

import java.util.Random;

public class BlockSpaceWarpPadFull extends BlockAdvancedTileMP implements IPartialSealableBlock
{
    // The height has to be a multiple of 1/16, otherwise items fall through the block on the client
    private static final AxisAlignedBB AABB = new AxisAlignedBB(0.0D, 0.0D, 0.0D, 1.0D, 0.375D, 1.0D);

    public BlockSpaceWarpPadFull(String name)
    {
        super(name, Material.ROCK);
        this.setHardness(3.0F);
        this.setResistance(10.0F);
        this.setSoundType(SoundType.METAL);
    }

    @Override
    public int quantityDropped(Random rand)
    {
        return 9;
    }

    @Override
    public void breakBlock(World world, BlockPos pos, IBlockState state)
    {
        TileEntity tile = world.getTileEntity(pos);

        if (tile instanceof IMultiBlock)
        {
            ((IMultiBlock) tile).onDestroy(tile);
        }
        super.breakBlock(world, pos, state);
    }

    @Override
    public Item getItemDropped(IBlockState state, Random rand, int fortune)
    {
        return Item.getItemFromBlock(MPBlocks.SPACE_WARP_PAD);
    }

    @Override
    public AxisAlignedBB getBoundingBox(IBlockState state, IBlockAccess world, BlockPos pos)
    {
        return BlockSpaceWarpPadFull.AABB;
    }

    @Override
    public boolean canPlaceBlockAt(World world, BlockPos pos)
    {
        for (int x2 = -1; x2 < 2; ++x2)
        {
            for (int z2 = -1; z2 < 2; ++z2)
            {
                if (!super.canPlaceBlockAt(world, pos.add(x2, 0, z2)))
                {
                    return false;
                }
            }
        }
        return true;
    }

    @Override
    public void neighborChanged(IBlockState state, World world, BlockPos pos, Block block, BlockPos fromPos)
    {
        world.notifyBlockUpdate(pos, state, state, 3);
    }

    @Override
    public boolean isOpaqueCube(IBlockState state)
    {
        return false;
    }

    @Override
    public boolean isFullCube(IBlockState state)
    {
        return false;
    }

    @Override
    @SideOnly(Side.CLIENT)
    public boolean shouldSideBeRendered(IBlockState state, IBlockAccess world, BlockPos pos, EnumFacing side)
    {
        return true;
    }

    @Override
    public boolean isSealed(World world, BlockPos pos, EnumFacing facing)
    {
        return facing == EnumFacing.UP;
    }

    @Override
    public BlockFaceShape getBlockFaceShape(IBlockAccess world, IBlockState state, BlockPos pos, EnumFacing facing)
    {
        return BlockFaceShape.UNDEFINED;
    }

    @Override
    public ItemStack getPickBlock(IBlockState state, RayTraceResult target, World world, BlockPos pos, EntityPlayer player)
    {
        return new ItemStack(MPBlocks.SPACE_WARP_PAD);
    }

    @Override
    public TileEntity createNewTileEntity(World world, int meta)
    {
        return new TileEntitySpaceWarpPadFull();
    }

    @Override
    public boolean onBlockActivated(World world, BlockPos pos, IBlockState state, EntityPlayer player, EnumHand hand, EnumFacing facing, float hitX, float hitY, float hitZ)
    {
        if (!world.isRemote)
        {
            ItemStack itemStack = player.getHeldItem(hand);
            TileEntity tile = world.getTileEntity(pos);

            if (!itemStack.isEmpty() && itemStack.getItem() == MPItems.SPACE_WARPER_CORE && ItemSpaceWarperCore.isLinked(itemStack))
            {
                // Don't replace a core that is already inside
                if (tile instanceof TileEntitySpaceWarpPadFull && ((TileEntitySpaceWarpPadFull) tile).getStackInSlot(1).isEmpty())
                {
                    TileEntitySpaceWarpPadFull warpPad = (TileEntitySpaceWarpPadFull) tile;
                    ItemStack core = itemStack.copy();
                    core.setCount(1);
                    warpPad.setInventorySlotContents(1, core);

                    if (!player.capabilities.isCreativeMode)
                    {
                        itemStack.shrink(1);
                    }
                    return true;
                }
            }

            if (player.isSneaking())
            {
                if (tile instanceof TileEntitySpaceWarpPadFull)
                {
                    TileEntitySpaceWarpPadFull warpPad = (TileEntitySpaceWarpPadFull) tile;

                    if (!warpPad.disabled)
                    {
                        if (warpPad.hasWarpCore())
                        {
                            if (warpPad.getDestinationPos() == null)
                            {
                                player.sendMessage(new TextComponentTranslation("gui.no_warp_destination.message").setStyle(JsonUtils.red()));
                            }
                            else
                            {
                                if (warpPad.getEnergyStoredGC() >= 5000.0F)
                                {
                                    warpPad.storage.setEnergyStored(warpPad.storage.getEnergyStoredGC() - 5000.0F);
                                    TeleportUtils.teleportEntity(player, warpPad.getDimensionId(), warpPad.getDestinationPos().getX(), warpPad.getDestinationPos().getY(), warpPad.getDestinationPos().getZ(), warpPad.getRotationYaw(), warpPad.getRotationPitch());
                                    world.playSound(null, pos, SoundEvents.ENTITY_ENDERMEN_TELEPORT, SoundCategory.PLAYERS, 0.75F, 1.0F);
                                    LoggerMP.debug("Teleport player to {} {} {} {} {}", warpPad.getDestinationPos().getX(), warpPad.getDestinationPos().getY(), warpPad.getDestinationPos().getZ(), warpPad.getDimensionId(), warpPad.getDimensionName());
                                }
                                else
                                {
                                    player.sendMessage(new TextComponentTranslation("gui.status.missingpower.name").setStyle(JsonUtils.red()));
                                }
                            }
                        }
                        else
                        {
                            player.sendMessage(new TextComponentTranslation("gui.status.warp_core_required.name").setStyle(JsonUtils.red()));
                        }
                    }
                    else
                    {
                        player.sendMessage(new TextComponentTranslation("gui.dark_energy_disabled.message").setStyle(JsonUtils.red()));
                    }
                    return true;
                }
            }

            player.openGui(MorePlanetsMod.INSTANCE, -1, world, pos.getX(), pos.getY(), pos.getZ());
        }
        return true;
    }
}