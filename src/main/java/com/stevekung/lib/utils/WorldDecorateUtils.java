package com.stevekung.lib.utils;

import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import net.minecraft.world.gen.feature.WorldGenerator;

import java.util.Random;

public class WorldDecorateUtils
{
    public static void generatePlants(WorldGenerator generator, World world, Random rand, BlockPos pos)
    {
        int x = rand.nextInt(16) + 8;
        int z = rand.nextInt(16) + 8;
        int y = world.getHeight(pos.add(x, 0, z)).getY() * 2;

        if (y > 0)
        {
            int y1 = rand.nextInt(y);
            generator.generate(world, rand, pos.add(x, y1, z));
        }
    }

    public static void generateCustomTrees(WorldGenerator generator, World world, Random rand, BlockPos pos)
    {
        int x = rand.nextInt(16) + 8;
        int z = rand.nextInt(16) + 8;
        BlockPos blockpos = world.getHeight(pos.add(x, 0, z));
        generator.generate(world, rand, blockpos);
    }

    public static BlockPos getSimplePos(World world, BlockPos pos, Random rand)
    {
        int x = rand.nextInt(16) + 8;
        int z = rand.nextInt(16) + 8;
        int y = rand.nextInt(world.getHeight(pos.add(x, 0, z)).getY() + 32);
        return pos.add(x, y, z);
    }
}