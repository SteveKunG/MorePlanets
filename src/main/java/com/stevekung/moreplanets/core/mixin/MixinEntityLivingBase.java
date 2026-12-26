package com.stevekung.moreplanets.core.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import com.stevekung.moreplanets.init.MPPotions;

import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.network.play.server.SPacketEntityEffect;
import net.minecraft.network.play.server.SPacketRemoveEntityEffect;
import net.minecraft.potion.PotionEffect;
import net.minecraft.world.WorldServer;

/**
 * Vanilla only sends the effects of other entities when a player starts tracking them.
 * This also sends Infected Purlonite when it starts or ends later, so clients can render the overlay
 * without a data parameter, which could use the same id as another mod.
 */
@Mixin(EntityLivingBase.class)
public abstract class MixinEntityLivingBase extends Entity
{
    @Unique
    private boolean moreplanets$infectedPurlonite;

    MixinEntityLivingBase()
    {
        super(null);
    }

    @Inject(method = "updatePotionMetadata", at = @At("TAIL"))
    private void moreplanets$syncInfectedPurlonite(CallbackInfo info)
    {
        PotionEffect effect = EntityLivingBase.class.cast(this).getActivePotionEffect(MPPotions.INFECTED_PURLONITE);
        boolean infected = effect != null;

        if (this.moreplanets$infectedPurlonite != infected && this.world instanceof WorldServer)
        {
            this.moreplanets$infectedPurlonite = infected;
            ((WorldServer) this.world).getEntityTracker().sendToTracking(this, infected ? new SPacketEntityEffect(this.getEntityId(), effect) : new SPacketRemoveEntityEffect(this.getEntityId(), MPPotions.INFECTED_PURLONITE));
        }
    }
}