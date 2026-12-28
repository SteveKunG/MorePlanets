package com.stevekung.moreplanets.planets.diona.world.gen.feature;

import com.stevekung.moreplanets.init.MPBlocks;
import com.stevekung.moreplanets.init.MPLootTables;
import com.stevekung.moreplanets.planets.diona.blocks.BlockCrashedAlienProbe;
import com.stevekung.moreplanets.planets.diona.entity.EntityAlienMiner;
import com.stevekung.moreplanets.planets.diona.tileentity.TileEntityCrashedAlienProbe;
import net.minecraft.block.Block;
import net.minecraft.init.Blocks;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import net.minecraft.world.gen.feature.WorldGenerator;

import java.util.Random;

public class WorldGenCrashedAlienProbe extends WorldGenerator
{
    @Override
    public boolean generate(World world, Random rand, BlockPos pos)
    {
        for (pos = pos.add(-8, 0, -8); pos.getY() > 3 && world.isAirBlock(pos); pos = pos.down())
        {
        }

        if (pos.getY() <= 2)
        {
            return false;
        }

        int radius = 1 + rand.nextInt(4);
        int radiusSq = radius * radius;

        for (int poolX = -radius - 1; poolX <= radius + 1; poolX++)
        {
            for (int poolY = -radius - 1; poolY <= 256 - pos.getY(); poolY++)
            {
                for (int poolZ = -radius - 1; poolZ <= radius + 1; poolZ++)
                {
                    int distance = poolX * poolX + Math.min(0, poolY) * Math.min(0, poolY) + poolZ * poolZ;
                    BlockPos posnew = new BlockPos(poolX + pos.getX(), poolY + pos.getY(), poolZ + pos.getZ());
                    Block block = world.getBlockState(posnew).getBlock();

                    if (distance <= radiusSq)
                    {
                        world.setBlockState(posnew, Blocks.AIR.getDefaultState(), 2);
                    }
                    else if ((block == MPBlocks.DIONA_SURFACE_ROCK || block == MPBlocks.DIONA_SUB_SURFACE_ROCK || block == MPBlocks.DIONA_ROCK) && poolY < 0 && rand.nextInt(4) == 0)
                    {
                        world.setBlockState(posnew, MPBlocks.GLOWING_IRON_BLOCK.getDefaultState(), 2);
                    }
                }
            }
        }

        BlockPos blockpos = pos.add(0, -radius + 1, 0);

        if (rand.nextInt(5) == 0)
        {
            EntityAlienMiner miner = new EntityAlienMiner(world);
            miner.setLocationAndAngles(blockpos.getX() + 0.5D + rand.nextDouble(), blockpos.getY() + 0.5D, blockpos.getZ() + 0.5D, rand.nextFloat() * 360.0F, 0.0F);
            miner.setHealth(5.0F + rand.nextInt(5));
            miner.enablePersistence();
            world.spawnEntity(miner);
        }
        if (rand.nextInt(5) == 0)
        {
            EntityAlienMiner miner = new EntityAlienMiner(world);
            miner.setLocationAndAngles(blockpos.getX() + 0.5D, blockpos.getY() + 0.5D, blockpos.getZ() + 0.5D + rand.nextDouble(), rand.nextFloat() * 360.0F, 0.0F);
            miner.setHealth(5.0F + rand.nextInt(5));
            miner.enablePersistence();
            world.spawnEntity(miner);
        }

        boolean alien = rand.nextInt(5) == 0;
        BlockPos tilepos = blockpos.down();
        world.setBlockState(tilepos, MPBlocks.CRASHED_ALIEN_PROBE.getDefaultState().withProperty(BlockCrashedAlienProbe.HAS_ALIEN, alien), 3);
        TileEntityCrashedAlienProbe probe = (TileEntityCrashedAlienProbe) world.getTileEntity(tilepos);

        if (probe != null)
        {
            probe.setLootTable(MPLootTables.CRASHED_ALIEN_PROBE, rand.nextLong());
        }
        return true;
    }
}