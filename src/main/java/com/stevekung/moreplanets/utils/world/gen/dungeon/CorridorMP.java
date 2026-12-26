package com.stevekung.moreplanets.utils.world.gen.dungeon;

import net.minecraft.block.BlockTorch;
import net.minecraft.block.state.IBlockState;
import net.minecraft.init.Blocks;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import net.minecraft.world.gen.structure.StructureBoundingBox;
import net.minecraft.world.gen.structure.StructureComponent;

import java.lang.reflect.Constructor;
import java.util.Random;

public class CorridorMP extends SizedPieceMP
{
    public CorridorMP() {}

    public CorridorMP(DungeonConfigurationMP configuration, Random rand, int blockPosX, int blockPosZ, int sizeX, int sizeY, int sizeZ, EnumFacing direction)
    {
        super(configuration, sizeX, sizeY, sizeZ, direction);
        this.setCoordBaseMode(EnumFacing.SOUTH);
        this.boundingBox = new StructureBoundingBox(blockPosX, configuration.getYPosition(), blockPosZ, blockPosX + sizeX, configuration.getYPosition() + sizeY, blockPosZ + sizeZ);
    }

    @Override
    public boolean addComponentParts(World world, Random rand, StructureBoundingBox structureBoundingBox)
    {
        for (int i = 0; i < this.boundingBox.getXSize(); i++)
        {
            for (int j = 0; j < this.boundingBox.getYSize(); j++)
            {
                for (int k = 0; k < this.boundingBox.getZSize(); k++)
                {
                    if (this.getDirection().getAxis() == EnumFacing.Axis.Z && (i == 0 || i == this.boundingBox.getXSize() - 1) || j == 0 || j == this.boundingBox.getYSize() - 1 || this.getDirection().getAxis() == EnumFacing.Axis.X && (k == 0 || k == this.boundingBox.getZSize() - 1))
                    {
                        this.setBlockState(world, this.configuration.getBrickBlock(), i, j, k, structureBoundingBox);
                    }
                    else
                    {
                        if (j == this.boundingBox.getYSize() - 2)
                        {
                            if (this.getDirection().getAxis() == EnumFacing.Axis.Z && (k + 1) % 4 == 0 && (i == 1 || i == this.boundingBox.getXSize() - 2))
                            {
                                this.placeTorch(world, i, j, k, i == 1 ? EnumFacing.WEST : EnumFacing.EAST, structureBoundingBox);
                                continue;
                            }
                            else if (this.getDirection().getAxis() == EnumFacing.Axis.X && (i + 1) % 4 == 0 && (k == 1 || k == this.boundingBox.getZSize() - 2))
                            {
                                this.placeTorch(world, i, j, k, k == 1 ? EnumFacing.NORTH : EnumFacing.SOUTH, structureBoundingBox);
                                continue;
                            }
                        }
                        this.setBlockState(world, Blocks.AIR.getDefaultState(), i, j, k, structureBoundingBox);
                    }
                }
            }
        }
        return true;
    }

    /**
     * Torches drop as an item when the wall behind them is missing, but the wall can be placed after the torch or together
     * with the next chunk. Neighbor blocks of the box are always loaded, so the wall can be placed here first.
     */
    private void placeTorch(World world, int x, int y, int z, EnumFacing wallSide, StructureBoundingBox structureBoundingBox)
    {
        BlockPos torchPos = new BlockPos(this.getXWithOffset(x, z), this.getYWithOffset(y), this.getZWithOffset(x, z));

        if (!structureBoundingBox.isVecInside(torchPos))
        {
            return;
        }

        BlockPos wallPos = torchPos.offset(wallSide);
        IBlockState brick = this.configuration.getBrickBlock();

        if (world.getBlockState(wallPos).getBlock() != brick.getBlock())
        {
            world.setBlockState(wallPos, brick, 2);
        }
        // Placed directly because Galacticraft torches ignore the mirror of structure components and would face the wrong side
        world.setBlockState(torchPos, this.configuration.getTorchBlock().withProperty(BlockTorch.FACING, wallSide.getOpposite()), 2);
    }

    @SuppressWarnings("unchecked")
    private <T extends SizedPieceMP> T getRoom(Class<? extends StructureComponent> clazz, DungeonStartMP startPiece, Random rand)
    {
        try
        {
            Constructor<? extends T> c0 = (Constructor<? extends T>) clazz.getConstructor(DungeonConfigurationMP.class, Random.class, Integer.TYPE, Integer.TYPE, EnumFacing.class);
            T dummy = c0.newInstance(this.configuration, rand, 0, 0, this.getDirection().getOpposite());
            StructureBoundingBox extension = this.getExtension(this.getDirection(), this.getDirection().getAxis() == EnumFacing.Axis.X ? dummy.getSizeX() : dummy.getSizeZ(), this.getDirection().getAxis() == EnumFacing.Axis.X ? dummy.getSizeZ() : dummy.getSizeX());

            if (startPiece.checkIntersection(extension))
            {
                return null;
            }
            int sizeX = extension.maxX - extension.minX;
            int sizeZ = extension.maxZ - extension.minZ;
            int sizeY = dummy.sizeY;
            int blockX = extension.minX;
            int blockZ = extension.minZ;
            Constructor<? extends T> c1 = (Constructor<? extends T>) clazz.getConstructor(DungeonConfigurationMP.class, Random.class, Integer.TYPE, Integer.TYPE, Integer.TYPE, Integer.TYPE, Integer.TYPE, EnumFacing.class);
            return c1.newInstance(this.configuration, rand, blockX, blockZ, sizeX, sizeY, sizeZ, this.getDirection().getOpposite());
        }
        catch (Exception e)
        {
            e.printStackTrace();
        }
        return null;
    }

    @Override
    public PieceMP getNextPiece(DungeonStartMP startPiece, Random rand)
    {
        int pieceCount = startPiece.attachedComponents.size();

        if (pieceCount > 10 && startPiece.attachedComponents.get(pieceCount - 2) instanceof RoomBossMP)
        {
            try
            {
                return this.getRoom(this.configuration.getTreasureRoom(), startPiece, rand);
            }
            catch (Exception e)
            {
                e.printStackTrace();
            }
        }
        else
        {
            int bossRoomChance = Math.max((int) (20.0 / (pieceCount - 10)), 1);
            boolean bossRoom = pieceCount > 25 || pieceCount > 10 && rand.nextInt(bossRoomChance) == 0;

            if (bossRoom)
            {
                try
                {
                    return this.getRoom(this.configuration.getBossRoom(), startPiece, rand);
                }
                catch (Exception e)
                {
                    e.printStackTrace();
                    return null;
                }
            }
            else
            {
                StructureBoundingBox extension = this.getExtension(this.getDirection(), rand.nextInt(4) + 6, rand.nextInt(4) + 6);

                if (startPiece.checkIntersection(extension))
                {
                    return null;
                }

                int sizeX = extension.maxX - extension.minX;
                int sizeZ = extension.maxZ - extension.minZ;
                int sizeY = this.configuration.getRoomHeight();
                int blockX = extension.minX;
                int blockZ = extension.minZ;

                if (Math.abs(startPiece.getBoundingBox().maxZ - this.boundingBox.minZ) > 200)
                {
                    return null;
                }
                if (Math.abs(startPiece.getBoundingBox().maxX - this.boundingBox.minX) > 200)
                {
                    return null;
                }

                switch (rand.nextInt(3))
                {
                    case 0:
                        return this.getRoom(this.configuration.getSpawnerRoom(), startPiece, rand);
                    case 1:
                        return this.getRoom(this.configuration.getChestRoom(), startPiece, rand);
                    default:
                        return new RoomEmptyMP(this.configuration, blockX, blockZ, sizeX, sizeY, sizeZ, this.getDirection().getOpposite());
                }
            }
        }
        return null;
    }
}