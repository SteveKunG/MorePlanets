package com.stevekung.moreplanets.core.handler;

import com.google.common.collect.ImmutableMap;
import com.stevekung.moreplanets.core.MorePlanetsMod;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.datafix.FixTypes;
import net.minecraft.util.datafix.IFixableData;
import net.minecraftforge.common.util.ModFixs;
import net.minecraftforge.fml.common.FMLCommonHandler;

import java.util.Map;

public class DataFixersMP
{
    private static final int DATA_FIXER_VERSION = 2;

    public static void init()
    {
        ModFixs fix = FMLCommonHandler.instance().getDataFixer().init(MorePlanetsMod.MOD_ID, DataFixersMP.DATA_FIXER_VERSION);
        fix.registerFix(FixTypes.BLOCK_ENTITY, new TileEntityIDFixer());
    }

    private static class TileEntityIDFixer implements IFixableData
    {
        private final Map<String, String> tileEntityNames = ImmutableMap.of(
                "moreplanets:large_infected_crystallized", "moreplanets:infected_crystallized_crystal",
                "moreplanets:infected_crystallized_crystal", "moreplanets:infected_purlonite_crystal",
                "moreplanets:infected_crystallized_ender_core", "moreplanets:infected_purlonite_ender_core"
        );

        @Override
        public int getFixVersion()
        {
            return 2;
        }

        @Override
        public NBTTagCompound fixTagCompound(NBTTagCompound nbt)
        {
            String tileId = nbt.getString("id");
            nbt.setString("id", this.tileEntityNames.getOrDefault(tileId, tileId));
            return nbt;
        }
    }
}