package com.stevekung.lib.mixin.client;

import com.llamalad7.mixinextras.injector.v2.WrapWithCondition;
import com.stevekung.lib.utils.client.EventHooksClient;
import net.minecraft.client.multiplayer.WorldClient;
import net.minecraft.client.renderer.EntityRenderer;
import net.minecraft.util.EnumParticleTypes;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(EntityRenderer.class)
class EntityRendererMixin
{
    @Shadow
    int rendererUpdateCount;

    @Inject(method = "orientCamera", at = @At("HEAD"))
    private void stevekung_lib$injectCameraEvent(float partialTicks, CallbackInfo info)
    {
        EventHooksClient.onCameraTransform(this.rendererUpdateCount, partialTicks);
    }

    @WrapWithCondition(
            method = "addRainParticles",
            at = @At(
                    value = "INVOKE",
                    target = "net/minecraft/client/multiplayer/WorldClient.spawnParticle(Lnet/minecraft/util/EnumParticleTypes;DDDDDD[I)V",
                    ordinal = 0))
    private boolean stevekung_lib$replaceRainParticles(WorldClient world, EnumParticleTypes particleType, double xCoord, double yCoord, double zCoord, double xSpeed, double ySpeed, double zSpeed, int... parameters)
    {
        return !EventHooksClient.onAddRainParticle(world, xCoord, yCoord, zCoord);
    }
}