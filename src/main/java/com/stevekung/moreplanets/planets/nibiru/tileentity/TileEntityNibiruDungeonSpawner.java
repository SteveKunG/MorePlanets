package com.stevekung.moreplanets.planets.nibiru.tileentity;

import com.stevekung.moreplanets.planets.nibiru.entity.EntityMiniVeinFloater;

import micdoodle8.mods.galacticraft.core.tile.TileEntityDungeonSpawner;
import net.minecraft.nbt.NBTTagCompound;

public class TileEntityNibiruDungeonSpawner extends TileEntityDungeonSpawner<EntityMiniVeinFloater>
{
    public TileEntityNibiruDungeonSpawner()
    {
        super(EntityMiniVeinFloater.class);
    }

    @Override
    public void readFromNBT(NBTTagCompound nbt)
    {
        // The boss is fixed per spawner. Don't trust the saved class name, an old/renamed one makes the parent
        // access a null world and the whole spawner gets lost
        nbt.setString("bossClass", EntityMiniVeinFloater.class.getName());
        super.readFromNBT(nbt);
    }
}