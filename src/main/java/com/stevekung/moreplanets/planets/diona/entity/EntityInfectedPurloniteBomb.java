package com.stevekung.moreplanets.planets.diona.entity;

import com.stevekung.moreplanets.init.MPPotions;
import com.stevekung.moreplanets.init.MPSounds;

import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.projectile.EntityThrowable;
import net.minecraft.potion.PotionEffect;
import net.minecraft.util.DamageSource;
import net.minecraft.util.SoundCategory;
import net.minecraft.util.math.RayTraceResult;
import net.minecraft.world.World;

public class EntityInfectedPurloniteBomb extends EntityThrowable
{
    public EntityInfectedPurloniteBomb(World world)
    {
        super(world);
    }

    public EntityInfectedPurloniteBomb(World world, EntityLivingBase thrower)
    {
        super(world, thrower);
    }

    public EntityInfectedPurloniteBomb(World world, double x, double y, double z)
    {
        super(world, x, y, z);
    }

    @Override
    protected void onImpact(RayTraceResult result)
    {
        if (result.entityHit != null)
        {
            result.entityHit.attackEntityFrom(DamageSource.causeThrownDamage(this, this.getThrower()), 5.0F);
        }

        if (!this.world.isRemote)
        {
            this.setDead();
            this.world.getEntitiesWithinAABB(EntityLivingBase.class, this.getEntityBoundingBox().grow(2.5D)).forEach(entity -> entity.addPotionEffect(new PotionEffect(MPPotions.INFECTED_PURLONITE, 128, 1)));
            this.world.createExplosion(this, this.posX, this.posY, this.posZ, 1.0F + this.rand.nextFloat(), this.getThrower() instanceof EntityPlayer || this.world.getGameRules().getBoolean("mobGriefing"));
            this.world.playSound(null, this.getPosition(), MPSounds.ALIEN_EGG_DESTROYED, SoundCategory.BLOCKS, 1.5F, 1.0F);
        }
    }
}