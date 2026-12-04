package com.stevekung.moreplanets.planets.chalos.world.gen;

import com.stevekung.moreplanets.init.MPBiomes;
import com.stevekung.moreplanets.planets.chalos.world.gen.structure.ComponentCheeseSporeHutPieces;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import net.minecraft.world.biome.Biome;
import net.minecraft.world.gen.structure.MapGenStructure;
import net.minecraft.world.gen.structure.MapGenStructureIO;
import net.minecraft.world.gen.structure.StructureStart;

import java.util.Random;

public class MapGenCheeseSporeHutFeature extends MapGenStructure
{
    private static final int MAX_DISTANCE = 32;

    static
    {
        MapGenStructureIO.registerStructure(MapGenCheeseSporeHutFeature.Start.class, "CheeseSporeHut");
        MapGenStructureIO.registerStructureComponent(ComponentCheeseSporeHutPieces.CheeseSporeHut.class, "ChalosHut");
    }

    @Override
    public String getStructureName()
    {
        return "CheeseSporeHut";
    }

    @Override
    protected boolean canSpawnStructureAtCoords(int chunkX, int chunkZ)
    {
        int i = chunkX;
        int j = chunkZ;

        if (chunkX < 0)
        {
            chunkX -= MAX_DISTANCE - 1;
        }

        if (chunkZ < 0)
        {
            chunkZ -= MAX_DISTANCE - 1;
        }

        int k = chunkX / MAX_DISTANCE;
        int l = chunkZ / MAX_DISTANCE;
        Random random = this.world.setRandomSeed(k, l, 14357617);
        k = k * MAX_DISTANCE;
        l = l * MAX_DISTANCE;
        k = k + random.nextInt(MAX_DISTANCE - 8);
        l = l + random.nextInt(MAX_DISTANCE - 8);

        if (i == k && j == l)
        {
            Biome biome = this.world.getBiomeProvider().getBiome(new BlockPos(i * 16 + 8, 0, j * 16 + 8));

            //noinspection ConstantValue
            if (biome == null)
            {
                return false;
            }
            return biome == MPBiomes.CHALOS_PLAINS;
        }
        return false;
    }

    @Override
    public BlockPos getNearestStructurePos(World world, BlockPos pos, boolean findUnexplored)
    {
        this.world = world;
        return findNearestStructurePosBySpacing(world, this, pos, MAX_DISTANCE, 8, 14357617, false, 100, findUnexplored);
    }

    @Override
    protected StructureStart getStructureStart(int chunkX, int chunkZ)
    {
        return new MapGenCheeseSporeHutFeature.Start(this.rand, chunkX, chunkZ);
    }

    public static class Start extends StructureStart
    {
        public Start() {}

        public Start(Random rand, int chunkX, int chunkZ)
        {
            super(chunkX, chunkZ);
            ComponentCheeseSporeHutPieces.CheeseSporeHut component = new ComponentCheeseSporeHutPieces.CheeseSporeHut(rand, chunkX * 16, chunkZ * 16);
            this.components.add(component);
            this.updateBoundingBox();
        }
    }
}