package com.stevekung.moreplanets.utils;

import com.stevekung.moreplanets.core.config.ConfigManagerServerMP;
import com.stevekung.moreplanets.core.event.WorldTickEventHandler;

import javax.annotation.Nullable;

import net.minecraft.util.StringUtils;
import net.minecraft.world.WorldProvider;
import net.minecraftforge.fml.common.FMLCommonHandler;

import micdoodle8.mods.galacticraft.api.galaxies.CelestialBody;
import micdoodle8.mods.galacticraft.api.galaxies.GalaxyRegistry;
import micdoodle8.mods.galacticraft.core.util.WorldUtil;

public class SurvivalPlanetUtils
{
    public static boolean hasSurvivalPlanetData()
    {
        return WorldTickEventHandler.survivalPlanetData != null && WorldTickEventHandler.survivalPlanetData.hasSurvivalPlanetData;
    }

    public static boolean hasSurvivalPlanetDataForServer()
    {
        return FMLCommonHandler.instance().getSide().isServer() && !StringUtils.isNullOrEmpty(getFormattedDimensionName());
    }

    /**
     * @return null if there is no dimension with this name
     */
    @Nullable
    public static WorldProvider getSurvivalPlanetProvider(String dimensionName)
    {
        return WorldUtil.getProviderForNameServer(dimensionName);
    }

    public static int getSurvivalPlanetDimension(int defaultDim)
    {
        if (SurvivalPlanetUtils.hasSurvivalPlanetData())
        {
            return SurvivalPlanetUtils.getDimensionByName(WorldTickEventHandler.survivalPlanetData.survivalPlanetName, defaultDim);
        }
        else if (SurvivalPlanetUtils.hasSurvivalPlanetDataForServer())
        {
            return SurvivalPlanetUtils.getDimensionByName(getFormattedDimensionName(), defaultDim);
        }
        return defaultDim;
    }

    /**
     * Same bodies as in the celestial selection screen
     */
    public static boolean isSelectable(int dimension)
    {
        return dimension != 0 && (GalaxyRegistry.getPlanets().stream().anyMatch(planet -> isSelectable(planet, dimension)) || GalaxyRegistry.getMoons().stream().anyMatch(moon -> isSelectable(moon, dimension)));
    }

    private static boolean isSelectable(CelestialBody body, int dimension)
    {
        return body.isReachable() && body.getTierRequirement() > 0 && body.getDimensionID() == dimension;
    }

    private static int getDimensionByName(String dimensionName, int defaultDim)
    {
        WorldProvider provider = SurvivalPlanetUtils.getSurvivalPlanetProvider(dimensionName);

        if (provider == null)
        {
            LoggerMP.error("Survival planet '{}' doesn't exist, using dimension {} instead", dimensionName, defaultDim);
            return defaultDim;
        }
        return provider.getDimension();
    }

    public static String getFormattedDimensionName()
    {
        return ConfigManagerServerMP.survivalPlanetDimensionName.replace("\"", "");
    }
}