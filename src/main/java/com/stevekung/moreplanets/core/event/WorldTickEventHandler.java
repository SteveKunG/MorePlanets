package com.stevekung.moreplanets.core.event;

import com.stevekung.lib.utils.event.WeatherTickEvent;
import com.stevekung.moreplanets.core.config.ConfigManagerMP;
import com.stevekung.moreplanets.core.data.WorldDataSurvivalPlanet;
import com.stevekung.moreplanets.init.MPBiomes;
import com.stevekung.moreplanets.init.MPBlocks;
import com.stevekung.moreplanets.planets.diona.dimension.WorldProviderDiona;
import com.stevekung.moreplanets.planets.diona.entity.EntityAlienBeam;
import com.stevekung.moreplanets.planets.nibiru.dimension.WorldProviderNibiru;
import com.stevekung.moreplanets.planets.nibiru.entity.weather.EntityNibiruLightningBolt;
import com.stevekung.moreplanets.planets.nibiru.world.gen.biome.BiomeInfectedBadlands;
import com.stevekung.moreplanets.planets.nibiru.world.gen.biome.BiomeInfectedDesert;
import com.stevekung.moreplanets.planets.nibiru.world.gen.biome.BiomeInfectedMountains;

import com.stevekung.moreplanets.tileentity.TileEntityShieldGenerator;

import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.World;
import net.minecraft.world.WorldServer;
import net.minecraft.world.biome.Biome;
import net.minecraftforge.common.DimensionManager;
import net.minecraftforge.event.world.WorldEvent;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.network.FMLNetworkEvent;

import micdoodle8.mods.galacticraft.core.util.WorldUtil;

public class WorldTickEventHandler
{
    public static WorldDataSurvivalPlanet survivalPlanetData = null;

    @SubscribeEvent
    public void onWorldLoad(WorldEvent.Load event)
    {
        this.loadPlanetData();
    }

    @SubscribeEvent
    public void onWorldUnload(WorldEvent.Unload event)
    {
        if (!event.getWorld().isRemote)
        {
            TileEntityShieldGenerator.clearLoaded(event.getWorld().provider.getDimension());
        }
    }

    @SubscribeEvent
    public void onClientConnectServer(FMLNetworkEvent.ServerConnectionFromClientEvent event)
    {
        this.loadPlanetData();
    }

    @SubscribeEvent
    public void onWeatherTick(WeatherTickEvent event)
    {
        WorldServer world = event.getWorldServer();
        int chunkX = event.getChunkX();
        int chunkZ = event.getChunkZ();

        if (DimensionManager.getWorld(ConfigManagerMP.moreplanets_dimension.idDimensionDiona) != null && world.provider instanceof WorldProviderDiona)
        {
            if (world.rand.nextInt(75000) == 0)
            {
                world.updateLCG = world.updateLCG * 3 + 1013904223;
                int l = world.updateLCG >> 2;
                BlockPos pos = world.adjustPosToNearbyEntity(new BlockPos(chunkX + (l & 15), 0, chunkZ + (l >> 8 & 15)));

                if (world.isBlockLoaded(pos) && this.canBeamStrike(world, pos))
                {
                    EntityAlienBeam beam = new EntityAlienBeam(world, pos.getX(), pos.getY(), pos.getZ());
                    beam.spawnWeather();
                }
            }
        }
        if (DimensionManager.getWorld(ConfigManagerMP.moreplanets_dimension.idDimensionNibiru) != null && world.provider instanceof WorldProviderNibiru)
        {
            boolean raining = world.isRaining();
            boolean thunder = world.isThundering();

            if (world.provider.canDoLightning(event.getChunk()) && raining && thunder && world.rand.nextInt(1000) == 0)
            {
                world.updateLCG = world.updateLCG * 3 + 1013904223;
                int l = world.updateLCG >> 2;
                BlockPos pos = world.adjustPosToNearbyEntity(new BlockPos(chunkX + (l & 15), 0, chunkZ + (l >> 8 & 15)));

                if (world.isBlockLoaded(pos) && world.isRainingAt(pos))
                {
                    EntityNibiruLightningBolt boltFire = new EntityNibiruLightningBolt(world, pos.getX(), pos.getY(), pos.getZ(), true);
                    boltFire.spawnWeather();
                }
            }
            if (world.rand.nextInt(16) == 0)
            {
                world.updateLCG = world.updateLCG * 3 + 1013904223;
                int j2 = world.updateLCG >> 2;
                BlockPos blockpos1 = world.getPrecipitationHeight(new BlockPos(chunkX + (j2 & 15), 0, chunkZ + (j2 >> 8 & 15)));
                BlockPos blockpos2 = blockpos1.down();

                if (world.isAreaLoaded(blockpos2, 1) && world.canBlockFreezeNoWater(blockpos2))
                {
                    world.setBlockState(blockpos2, MPBlocks.INFECTED_ICE.getDefaultState());
                }
                if (raining)
                {
                    if (world.canSnowAt(blockpos1, true))
                    {
                        Biome biome = world.getBiome(blockpos1);
                        world.setBlockState(blockpos1, biome == MPBiomes.COLD_GREEN_VEIN_MOUNTAINS ? MPBlocks.PURIFIED_SNOW_LAYER.getDefaultState() : MPBlocks.INFECTED_SNOW_LAYER.getDefaultState());
                    }
                    if (world.getBiome(blockpos2).canRain())
                    {
                        world.getBlockState(blockpos2).getBlock().fillWithRain(world, blockpos2);
                    }
                }
            }
            if (world.rand.nextInt(250000) == 0)
            {
                world.updateLCG = world.updateLCG * 3 + 1013904223;
                int l = world.updateLCG >> 2;
                BlockPos pos = world.adjustPosToNearbyEntity(new BlockPos(chunkX + (l & 15), 0, chunkZ + (l >> 8 & 15)));
                Biome biome = world.getBiome(pos);

                if (biome instanceof BiomeInfectedDesert || biome instanceof BiomeInfectedMountains || biome instanceof BiomeInfectedBadlands)
                {
                    EntityNibiruLightningBolt bolt = new EntityNibiruLightningBolt(world, pos.getX(), pos.getY(), pos.getZ(), false);
                    bolt.spawnWeather();
                }
            }
        }
    }

    private boolean canBeamStrike(World world, BlockPos strikePosition)
    {
        if (!world.canSeeSky(strikePosition))
        {
            return false;
        }
        else if (world.getPrecipitationHeight(strikePosition).getY() > strikePosition.getY())
        {
            return false;
        }
        else
        {
            return this.getSunBrightness(world) < 0.1F;
        }
    }

    private float getSunBrightness(World world)
    {
        float angle = world.getCelestialAngle(1.0F);
        float value = 1.0F - (MathHelper.cos(angle * ((float)Math.PI * 2.0F)) * 2.0F + 0.1F);
        value = MathHelper.clamp(value, 0.55F, 1.0F);
        value = 1.0F - value;
        return value * 0.9F;
    }

    private void loadPlanetData()
    {
        World world = WorldUtil.getWorldForDimensionServer(0);

        if (world == null)
        {
            return;
        }

        WorldTickEventHandler.survivalPlanetData = (WorldDataSurvivalPlanet)world.loadData(WorldDataSurvivalPlanet.class, WorldDataSurvivalPlanet.SAVE_DATA_ID);

        if (WorldTickEventHandler.survivalPlanetData == null)
        {
            WorldTickEventHandler.survivalPlanetData = new WorldDataSurvivalPlanet(WorldDataSurvivalPlanet.SAVE_DATA_ID);
            world.setData(WorldDataSurvivalPlanet.SAVE_DATA_ID, WorldTickEventHandler.survivalPlanetData);
        }
    }
}