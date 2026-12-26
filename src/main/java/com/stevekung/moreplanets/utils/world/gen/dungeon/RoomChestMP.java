package com.stevekung.moreplanets.utils.world.gen.dungeon;

import com.stevekung.lib.utils.BlockStateProperty;
import com.stevekung.moreplanets.init.MPLootTables;
import com.stevekung.moreplanets.utils.tileentity.TileEntityChestMP;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import net.minecraft.world.gen.structure.StructureBoundingBox;

import java.util.Random;

public class RoomChestMP extends RoomEmptyMP
{
    public RoomChestMP() {}

    // Looked up by reflection in CorridorMP#getRoom, the "unused" Random must stay in the signature
    @SuppressWarnings("unused")
    public RoomChestMP(DungeonConfigurationMP configuration, Random rand, int blockPosX, int blockPosZ, int sizeX, int sizeY, int sizeZ, EnumFacing entranceDir)
    {
        super(configuration, blockPosX, blockPosZ, sizeX, sizeY, sizeZ, entranceDir);
    }

    public RoomChestMP(DungeonConfigurationMP configuration, Random rand, int blockPosX, int blockPosZ, EnumFacing entranceDir)
    {
        super(configuration, blockPosX, blockPosZ, rand.nextInt(4) + 6, configuration.getRoomHeight(), rand.nextInt(4) + 6, entranceDir);
    }

    @Override
    public boolean addComponentParts(World world, Random rand, StructureBoundingBox boundingBox)
    {
        if (super.addComponentParts(world, rand, boundingBox))
        {
            int chestX = this.sizeX / 2;
            int chestY = 1;
            int chestZ = this.sizeZ / 2;
            this.setBlockState(world, this.configuration.getAncientChestBlock().withProperty(BlockStateProperty.FACING_HORIZON, this.getDirection().getOpposite()), chestX, chestY, chestZ, boundingBox);
            BlockPos blockpos = new BlockPos(this.getXWithOffset(chestX, chestZ), this.getYWithOffset(chestY), this.getZWithOffset(chestX, chestZ));

            if (boundingBox.isVecInside(blockpos))
            {
                TileEntity tile = world.getTileEntity(blockpos);

                if (tile instanceof TileEntityChestMP)
                {
                    ((TileEntityChestMP) tile).setLootTable(MPLootTables.COMMON_SPACE_DUNGEON, rand.nextLong());
                }
            }
            return true;
        }
        return false;
    }
}