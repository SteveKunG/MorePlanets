package com.stevekung.moreplanets.planets.nibiru.tileentity;

import com.stevekung.moreplanets.init.MPBlocks;
import com.stevekung.moreplanets.utils.tileentity.TileEntityRenderTickable;
import micdoodle8.mods.galacticraft.planets.venus.entities.EntityJuicer;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.projectile.EntityArrow;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.math.AxisAlignedBB;

public class TileEntityJuicerEgg extends TileEntityRenderTickable
{
    private boolean needPlayerNearby;

    @Override
    public void readFromNBT(NBTTagCompound nbt)
    {
        super.readFromNBT(nbt);
        this.needPlayerNearby = nbt.getBoolean("NeedPlayerNearby");
    }

    @Override
    public NBTTagCompound writeToNBT(NBTTagCompound nbt)
    {
        super.writeToNBT(nbt);
        nbt.setBoolean("NeedPlayerNearby", this.needPlayerNearby);
        return nbt;
    }

    @Override
    public void update()
    {
        super.update();

        if (!this.world.isRemote)
        {
            double radius = 1.05D;

            for (EntityArrow arrow : this.world.getEntitiesWithinAABB(EntityArrow.class, new AxisAlignedBB(this.pos.getX() - radius, this.pos.getY() - radius, this.pos.getZ() - radius, this.pos.getX() + radius, this.pos.getY() + radius, this.pos.getZ() + radius)))
            {
                if (arrow.inTile == MPBlocks.JUICER_EGG)
                {
                    arrow.setDead();
                    this.hatch(this.world.rand.nextInt(5) == 0);
                    return;
                }
            }

            if (this.needPlayerNearby && this.world.rand.nextInt(20) == 0)
            {
                double radiusPlayer = 5.0D;

                for (EntityPlayer player : this.world.getEntitiesWithinAABB(EntityPlayer.class, new AxisAlignedBB(this.pos.getX() - radiusPlayer, this.pos.getY() - radiusPlayer, this.pos.getZ() - radiusPlayer, this.pos.getX() + radiusPlayer, this.pos.getY() + radiusPlayer, this.pos.getZ() + radiusPlayer)))
                {
                    if (!player.isCreative() && !player.isSpectator())
                    {
                        this.hatch(true);
                        return;
                    }
                }
            }
        }
    }

    public void setNeedPlayerNearby()
    {
        this.needPlayerNearby = true;
    }

    private void hatch(boolean spawnJuicer)
    {
        this.world.destroyBlock(this.pos, false);

        if (spawnJuicer)
        {
            EntityJuicer juicer = new EntityJuicer(this.world);
            juicer.setLocationAndAngles(this.pos.getX() + 0.5D, this.pos.getY() + 1.0D, this.pos.getZ() + 0.5D, 0.0F, 0.0F);
            this.world.spawnEntity(juicer);
        }
    }
}