package com.stevekung.moreplanets.planets.nibiru.world.gen.dungeon;

import com.stevekung.moreplanets.planets.nibiru.entity.EntityInfectedCreeper;
import com.stevekung.moreplanets.planets.nibiru.entity.EntityInfectedSkeleton;
import com.stevekung.moreplanets.planets.nibiru.entity.EntityInfectedZombie;
import com.stevekung.moreplanets.utils.world.gen.dungeon.DungeonConfigurationMP;
import micdoodle8.mods.galacticraft.core.entities.EntityEvolvedCreeper;
import micdoodle8.mods.galacticraft.core.entities.EntityEvolvedSkeleton;
import micdoodle8.mods.galacticraft.core.entities.EntityEvolvedSpider;
import micdoodle8.mods.galacticraft.core.entities.EntityEvolvedZombie;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityList;
import net.minecraft.init.Blocks;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.tileentity.TileEntityMobSpawner;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import net.minecraft.world.gen.structure.StructureBoundingBox;

import java.util.Random;

public class RoomSpawnerNibiru extends RoomEmptyNibiru
{
    public RoomSpawnerNibiru() {}

    public RoomSpawnerNibiru(DungeonConfigurationMP configuration, int blockPosX, int blockPosZ, int sizeX, int sizeY, int sizeZ, EnumFacing entranceDir)
    {
        super(configuration, blockPosX, blockPosZ, sizeX, sizeY, sizeZ, entranceDir);
    }

    public RoomSpawnerNibiru(DungeonConfigurationMP configuration, Random rand, int blockPosX, int blockPosZ, EnumFacing entranceDir)
    {
        super(configuration, blockPosX, blockPosZ, rand.nextInt(4) + 6, configuration.getRoomHeight(), rand.nextInt(4) + 6, entranceDir);
    }

    @Override
    public boolean addComponentParts(World world, Random rand, StructureBoundingBox boundingBox)
    {
        if (super.addComponentParts(world, rand, boundingBox))
        {
            for (int i = 1; i <= this.sizeX - 1; ++i)
            {
                for (int j = 1; j <= this.sizeY - 1; ++j)
                {
                    for (int k = 1; k <= this.sizeZ - 1; ++k)
                    {
                        if (rand.nextFloat() < 0.025F)
                        {
                            this.setBlockState(world, this.configuration.getWebBlock(), i, j, k, boundingBox);
                        }
                    }
                }
            }

            this.setBlockState(world, Blocks.MOB_SPAWNER.getDefaultState(), 1, 0, 1, boundingBox);
            this.setBlockState(world, Blocks.MOB_SPAWNER.getDefaultState(), this.sizeX - 1, 0, this.sizeZ - 1, boundingBox);
            BlockPos blockpos = new BlockPos(this.getXWithOffset(1, 1), this.getYWithOffset(0), this.getZWithOffset(1, 1));
            this.setSpawnerMob(world, rand, blockpos, boundingBox);

            blockpos = new BlockPos(this.getXWithOffset(this.sizeX - 1, this.sizeZ - 1), this.getYWithOffset(0), this.getZWithOffset(this.sizeX - 1, this.sizeZ - 1));
            this.setSpawnerMob(world, rand, blockpos, boundingBox);
            return true;
        }
        return false;
    }

    private void setSpawnerMob(World world, Random rand, BlockPos pos, StructureBoundingBox boundingBox)
    {
        if (!boundingBox.isVecInside(pos))
        {
            return;
        }

        TileEntity tile = world.getTileEntity(pos);

        if (tile instanceof TileEntityMobSpawner)
        {
            ((TileEntityMobSpawner) tile).getSpawnerBaseLogic().setEntityId(EntityList.getKey(this.getRandomMob(rand)));
        }
    }

    private Class<? extends Entity> getRandomMob(Random rand)
    {
        switch (rand.nextInt(6))
        {
            case 1:
                return EntityInfectedCreeper.class;
            case 2:
                return EntityInfectedSkeleton.class;
            case 3:
                return EntityEvolvedSpider.class;
            case 4:
                return EntityEvolvedCreeper.class;
            case 5:
                return EntityEvolvedSkeleton.class;
            case 6:
                return EntityEvolvedZombie.class;
            default:
                return EntityInfectedZombie.class;
        }
    }
}