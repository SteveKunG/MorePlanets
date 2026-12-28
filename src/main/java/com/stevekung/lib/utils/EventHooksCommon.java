package com.stevekung.lib.utils;

import com.stevekung.lib.utils.event.WeatherTickEvent;
import net.minecraft.world.WorldServer;
import net.minecraft.world.chunk.Chunk;
import net.minecraftforge.common.MinecraftForge;

public class EventHooksCommon
{
    public static void onWeatherTick(WorldServer worldServer, Chunk chunk, int chunkX, int chunkZ)
    {
        MinecraftForge.EVENT_BUS.post(new WeatherTickEvent(worldServer, chunk, chunkX, chunkZ));
    }
}