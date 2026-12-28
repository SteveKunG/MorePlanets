package com.stevekung.moreplanets.planets.nibiru.tileentity;

import micdoodle8.mods.galacticraft.api.transmission.grid.IElectricityNetwork;
import micdoodle8.mods.galacticraft.core.energy.grid.EnergyNetwork;
import micdoodle8.mods.galacticraft.core.energy.tile.TileBaseUniversalConductor;
import micdoodle8.mods.galacticraft.core.energy.tile.TileBaseUniversalElectricalSource;
import micdoodle8.mods.galacticraft.core.util.CompatibilityManager;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.ITickable;
import net.minecraft.util.math.BlockPos;

public class TileEntitySealableNuclearWasteRod extends TileBaseUniversalConductor implements ITickable
{
    // Galacticraft removes ITickable and update() from its own wires if IC2 is not installed
    private static final boolean IC2_LOADED = CompatibilityManager.isIc2Loaded();
    // 1.0 = pull the normal output of a power source once more every tick, so twice the speed of a wire
    private static final float EXTRA_TRANSFER = 1.0F;

    @Override
    public void update()
    {
        if (IC2_LOADED)
        {
            super.update();
        }

        if (!this.world.isRemote)
        {
            this.pullExtraEnergy();
        }
    }

    @Override
    public NBTTagCompound getUpdateTag()
    {
        return this.writeToNBT(new NBTTagCompound());
    }

    @Override
    public int getTierGC()
    {
        return 5;
    }

    /**
     * Wires have no speed of their own, only the output of the power source limits them.
     * Take more than this output out of the energy that the source has stored
     */
    private void pullExtraEnergy()
    {
        IElectricityNetwork network = this.getNetwork();

        // The network has the tier of its worst wire, a slower wire in the line removes the bonus
        if (!(network instanceof EnergyNetwork) || ((EnergyNetwork) network).networkTierGC < this.getTierGC())
        {
            return;
        }

        for (EnumFacing side : EnumFacing.VALUES)
        {
            BlockPos sourcePos = this.pos.offset(side);

            if (!this.world.isBlockLoaded(sourcePos))
            {
                continue;
            }

            TileEntity tile = this.world.getTileEntity(sourcePos);

            if (tile instanceof TileBaseUniversalElectricalSource)
            {
                TileBaseUniversalElectricalSource source = (TileBaseUniversalElectricalSource) tile;

                if (source.getElectricalOutputDirections().contains(side.getOpposite()))
                {
                    float energy = Math.min(source.storage.getEnergyStoredGC(), source.storage.getMaxExtract() * EXTRA_TRANSFER);
                    float unused = network.produce(energy, true, source.getTierGC(), source);
                    source.storage.extractEnergyGCnoMax(energy - unused, false);
                }
            }
        }
    }
}