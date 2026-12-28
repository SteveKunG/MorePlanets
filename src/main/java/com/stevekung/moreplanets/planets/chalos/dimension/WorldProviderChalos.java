package com.stevekung.moreplanets.planets.chalos.dimension;

import com.stevekung.moreplanets.core.config.ConfigManagerMP;
import com.stevekung.moreplanets.init.MPBlocks;
import com.stevekung.moreplanets.init.MPDimensions;
import com.stevekung.moreplanets.init.MPPlanets;
import com.stevekung.moreplanets.planets.chalos.client.sky.CloudRendererChalos;
import com.stevekung.moreplanets.planets.chalos.client.sky.SkyProviderChalos;
import com.stevekung.moreplanets.planets.chalos.world.gen.BiomeProviderChalos;
import com.stevekung.moreplanets.planets.chalos.world.gen.ChunkGeneratorChalos;
import com.stevekung.moreplanets.utils.dimension.WorldProviderMP;
import micdoodle8.mods.galacticraft.api.galaxies.CelestialBody;
import micdoodle8.mods.galacticraft.api.vector.Vector3;
import net.minecraft.block.Block;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.DimensionType;
import net.minecraft.world.World;
import net.minecraft.world.gen.IChunkGenerator;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;

import java.util.Arrays;
import java.util.List;

public class WorldProviderChalos extends WorldProviderMP
{
    @Override
    public Vector3 getFogColor()
    {
        float f = 0.65F - this.getStarBrightness(1.0F);
        return new Vector3(f, 193F / 255F * f, 6F / 255F * f);
    }

    @Override
    public Vector3 getSkyColor()
    {
        float f = 0.6F - this.getStarBrightness(1.0F);
        return new Vector3(f, 223 / 255F * f, 128 / 255F * f);
    }

    @Override
    public boolean hasSunset()
    {
        return true;
    }

    @Override
    public long getDayLength()
    {
        return 48000L;
    }

    @Override
    @SideOnly(Side.CLIENT)
    public float getStarBrightness(float partialTicks)
    {
        float angle = this.world.getCelestialAngle(partialTicks);
        float value = 1.0F - (MathHelper.cos(angle * ((float) Math.PI * 2.0F)) * 2.0F + 0.25F);
        value = MathHelper.clamp(value, 0.0F, 1.0F);
        return value * value * 0.4F;
    }

    @Override
    @SideOnly(Side.CLIENT)
    public float getSunBrightness(float partialTicks)
    {
        float angle = this.world.getCelestialAngle(partialTicks);
        float value = 1.0F - (MathHelper.cos(angle * ((float) Math.PI * 2.0F)) * 2.0F + 0.2F);
        value = MathHelper.clamp(value, 0.0F, 1.0F);
        value = 1.0F - value;
        return value;
    }

    @Override
    public double getSolarEnergyMultiplier()
    {
        return 1.5D;
    }

    @Override
    public float getGravity()
    {
        return 0.027F;
    }

    @Override
    public boolean canSpaceshipTierPass(int tier)
    {
        return tier >= ConfigManagerMP.moreplanets_planet_settings.planetChalosTier;
    }

    @Override
    public float getFallDamageModifier()
    {
        return 0.75F;
    }

    @Override
    public CelestialBody getCelestialBody()
    {
        return MPPlanets.CHALOS;
    }

    @Override
    public float getThermalLevelModifier()
    {
        float angle = this.world.getCelestialAngle(this.getDayLength());
        float value = 1.0F - (MathHelper.cos(angle * (float) Math.PI * 2.0F) * 2.0F + 0.2F);
        value = 1.0F - value;
        return value;
    }

    @Override
    public float getArrowGravity()
    {
        return 0.035F;
    }

    @Override
    public int getDarkEnergyMultiplier(World world, BlockPos pos)
    {
        return 50 + pos.getY();
    }

    @Override
    protected void renderSky()
    {
        this.setSkyRenderer(new SkyProviderChalos(this.getSolarSize()));
    }

    @Override
    protected void renderCloud()
    {
        this.setCloudRenderer(new CloudRendererChalos());
    }

    @Override
    public void init()
    {
        super.init();
        this.biomeProvider = new BiomeProviderChalos(this.world.getSeed());
    }

    @Override
    public IChunkGenerator createChunkGenerator()
    {
        return new ChunkGeneratorChalos(this.world, this.world.getSeed());
    }

    @Override
    public DimensionType getDimensionType()
    {
        return MPDimensions.CHALOS;
    }

    @Override
    public List<Block> getSurfaceBlocks()
    {
        return Arrays.asList(MPBlocks.CHEESE_GRASS_BLOCK, MPBlocks.CHEESE_DIRT, MPBlocks.CHEESE_COARSE_DIRT, MPBlocks.CHALOS_ROCK);
    }
}