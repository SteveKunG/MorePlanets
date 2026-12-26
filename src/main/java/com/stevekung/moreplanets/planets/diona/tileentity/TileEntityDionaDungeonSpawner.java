package com.stevekung.moreplanets.planets.diona.tileentity;

import com.stevekung.moreplanets.planets.diona.entity.EntityInfectedPurloniteSlimeBoss;
import com.stevekung.moreplanets.utils.tileentity.TileEntityDungeonSpawnerMP;

public class TileEntityDionaDungeonSpawner extends TileEntityDungeonSpawnerMP<EntityInfectedPurloniteSlimeBoss>
{
    public TileEntityDionaDungeonSpawner()
    {
        super(EntityInfectedPurloniteSlimeBoss.class);
    }
}