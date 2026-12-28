package com.stevekung.moreplanets.moons.koentus.world.gen;

import com.stevekung.moreplanets.init.MPBiomes;
import micdoodle8.mods.galacticraft.api.prefab.world.gen.BiomeProviderSpace;
import net.minecraft.world.biome.Biome;

public class BiomeProviderKoentus extends BiomeProviderSpace
{
    @Override
    public Biome getBiome()
    {
        return MPBiomes.KOENTUS;
    }
}