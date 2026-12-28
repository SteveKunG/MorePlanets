package com.stevekung.moreplanets.utils;

import micdoodle8.mods.galacticraft.core.entities.IBoss;
import net.minecraftforge.fml.common.registry.IEntityAdditionalSpawnData;

import java.util.UUID;

public interface IMorePlanetsBoss extends IBoss, IEntityAdditionalSpawnData
{
    UUID getBossUUID();

    String getBossName();

    BossType getBossType();

    int getBossTextColor();
}