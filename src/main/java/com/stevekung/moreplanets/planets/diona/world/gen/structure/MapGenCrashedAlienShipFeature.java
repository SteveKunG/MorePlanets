package com.stevekung.moreplanets.planets.diona.world.gen.structure;

import com.stevekung.moreplanets.utils.LoggerMP;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import net.minecraft.world.gen.structure.MapGenStructure;
import net.minecraft.world.gen.structure.MapGenStructureIO;
import net.minecraft.world.gen.structure.StructureStart;

import java.util.Random;

public class MapGenCrashedAlienShipFeature extends MapGenStructure
{
    private static final int MAX_DISTANCE = 24;

    static
    {
        MapGenStructureIO.registerStructure(MapGenCrashedAlienShipFeature.Start.class, "CrashedAlienShip");
        MapGenStructureIO.registerStructureComponent(ComponentCrashedAlienShipPieces.class, "CrashedAlienShip");
    }

    @Override
    public String getStructureName()
    {
        return "CrashedAlienShip";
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
        return i == k && j == l;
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
        return new MapGenCrashedAlienShipFeature.Start(this.world, this.rand, chunkX, chunkZ);
    }

    public static class Start extends StructureStart
    {
        public Start() {}

        public Start(World world, Random rand, int chunkX, int chunkZ)
        {
            super(chunkX, chunkZ);
            LoggerMP.debug("Generate Crashed Alien Ship at {} {}", chunkX * 16, chunkZ * 16);
            ComponentCrashedAlienShipPieces component = new ComponentCrashedAlienShipPieces(world, rand, chunkX * 16, chunkZ * 16);
            this.components.add(component);
            this.updateBoundingBox();
        }
    }
}