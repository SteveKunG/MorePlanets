package com.stevekung.moreplanets.planets.nibiru.world.gen.dungeon;

import com.stevekung.moreplanets.utils.world.gen.dungeon.DungeonConfigurationMP;
import net.minecraft.block.Block;
import net.minecraft.block.state.IBlockState;
import net.minecraft.init.Blocks;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.Mirror;
import net.minecraft.util.Rotation;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import net.minecraft.world.gen.structure.StructureBoundingBox;

import java.util.Random;

public class EntranceCraterNibiru extends SizedPieceNibiru
{
    private static final int RANGE = 16;

    public EntranceCraterNibiru() {}

    public EntranceCraterNibiru(DungeonConfigurationMP configuration, Random rand, int blockPosX, int blockPosZ)
    {
        super(configuration, rand.nextInt(4) + 6, 12, rand.nextInt(4) + 6, EnumFacing.Plane.HORIZONTAL.random(rand));
        this.setCoordBaseMode(EnumFacing.SOUTH);
        this.boundingBox = new StructureBoundingBox(blockPosX - RANGE, configuration.getYPosition() + 11, blockPosZ - RANGE, blockPosX + RANGE, 150, blockPosZ + RANGE);
    }

    @Override
    public boolean addComponentParts(World world, Random rand, StructureBoundingBox box)
    {
        int maxLevel = 0;

        for (int i = -RANGE; i <= RANGE; i++)
        {
            for (int k = -RANGE; k <= RANGE; k++)
            {
                int j = 150;
                int x = this.getXWithOffset(i + RANGE, k + RANGE);
                int z = this.getZWithOffset(i + RANGE, k + RANGE);

                // Stay inside the chunk being populated, otherwise neighbour chunks get generated recursively
                if (!this.isInsideColumn(box, x, z))
                {
                    continue;
                }

                while (j >= 0)
                {
                    j--;

                    int y = this.getYWithOffset(j);
                    BlockPos blockpos = new BlockPos(x, y, z);
                    Block block = world.getBlockState(blockpos).getBlock();

                    if (Blocks.AIR != block)
                    {
                        break;
                    }
                }
                maxLevel = Math.max(maxLevel, j + 3);
            }
        }

        Mirror mirror = Mirror.NONE;
        Rotation rotation = Rotation.NONE;

        if (this.getCoordBaseMode() != null)
        {
            switch (this.getCoordBaseMode())
            {
                case SOUTH:
                    mirror = Mirror.LEFT_RIGHT;
                    break;
                case WEST:
                    mirror = Mirror.LEFT_RIGHT;
                    rotation = Rotation.CLOCKWISE_90;
                    break;
                case EAST:
                    rotation = Rotation.CLOCKWISE_90;
                    break;
                default:
                    break;
            }
        }

        for (int i = -RANGE; i < RANGE; i++)
        {
            for (int k = -RANGE; k < RANGE; k++)
            {
                if (!this.isInsideColumn(box, this.getXWithOffset(i + RANGE, k + RANGE), this.getZWithOffset(i + RANGE, k + RANGE)))
                {
                    continue;
                }

                double xDev = i / 20D;
                double zDev = k / 20D;
                double distance = xDev * xDev + zDev * zDev;
                int depth = (int) Math.abs(0.5 / (distance + .00001D));
                int helper = 0;

                for (int j = maxLevel; j > 1 && helper <= depth; j--)
                {
                    BlockPos blockpos = new BlockPos(this.getXWithOffset(i + RANGE, k + RANGE), this.getYWithOffset(j), this.getZWithOffset(i + RANGE, k + RANGE));
                    IBlockState state = Blocks.AIR.getDefaultState();

                    if (mirror != Mirror.NONE)
                    {
                        state = state.withMirror(mirror);
                    }
                    if (rotation != Rotation.NONE)
                    {
                        state = state.withRotation(rotation);
                    }
                    world.setBlockState(blockpos, state, 2);
                    helper++;
                }
            }
        }
        return true;
    }

    private boolean isInsideColumn(StructureBoundingBox box, int x, int z)
    {
        return x >= box.minX && x <= box.maxX && z >= box.minZ && z <= box.maxZ;
    }

    @Override
    public PieceNibiru getNextPiece(DungeonStartNibiru startPiece, Random rand)
    {
        return new RoomEntranceNibiru(this.configuration, rand, this.boundingBox.minX + this.boundingBox.getXSize() / 2, this.boundingBox.minZ + this.boundingBox.getZSize() / 2);
    }
}