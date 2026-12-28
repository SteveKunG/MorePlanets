package com.stevekung.moreplanets.core.mixin.client;

import com.llamalad7.mixinextras.injector.v2.WrapWithCondition;
import com.stevekung.moreplanets.core.event.ClientEventHandler;
import com.stevekung.moreplanets.utils.IMorePlanetsBoss;
import net.minecraft.client.multiplayer.WorldClient;
import net.minecraft.client.renderer.RenderGlobal;
import net.minecraft.client.renderer.culling.ICamera;
import net.minecraft.client.renderer.entity.RenderManager;
import net.minecraft.entity.Entity;
import net.minecraftforge.client.MinecraftForgeClient;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.HashSet;
import java.util.Set;

@Mixin(RenderGlobal.class)
public class MixinRenderGlobal
{
    @Shadow
    @Final
    RenderManager renderManager;

    @Shadow
    WorldClient world;

    @Unique
    private final Set<Entity> moreplanets$renderedBosses = new HashSet<>();

    @Inject(method = "renderEntities", at = @At("HEAD"))
    private void moreplanets$clearRenderedBosses(Entity renderViewEntity, ICamera camera, float partialTicks, CallbackInfo info)
    {
        this.moreplanets$renderedBosses.clear();
    }

    // Optional, other render mods can replace the whole method
    @WrapWithCondition(method = "renderEntities", at = @At(value = "INVOKE", target = "net/minecraft/client/renderer/entity/RenderManager.renderEntityStatic(Lnet/minecraft/entity/Entity;FZ)V"), require = 0)
    private boolean moreplanets$markRenderedBoss(RenderManager manager, Entity entity, float partialTicks, boolean hideDebugBox)
    {
        if (entity instanceof IMorePlanetsBoss)
        {
            this.moreplanets$renderedBosses.add(entity);
        }
        return true;
    }

    /**
     * Entities are only rendered with the 16x16x16 chunk section of their feet, a tall boss disappears if this section is out of the view
     */
    @Inject(method = "renderEntities", at = @At(value = "INVOKE", target = "net/minecraft/util/math/BlockPos$PooledMutableBlockPos.release()V"), require = 0)
    private void moreplanets$renderMissingBosses(Entity renderViewEntity, ICamera camera, float partialTicks, CallbackInfo info)
    {
        double x = renderViewEntity.prevPosX + (renderViewEntity.posX - renderViewEntity.prevPosX) * partialTicks;
        double y = renderViewEntity.prevPosY + (renderViewEntity.posY - renderViewEntity.prevPosY) * partialTicks;
        double z = renderViewEntity.prevPosZ + (renderViewEntity.posZ - renderViewEntity.prevPosZ) * partialTicks;

        for (IMorePlanetsBoss boss : ClientEventHandler.BOSSES)
        {
            Entity entity = (Entity) boss;

            if (entity.world == this.world && !entity.isDead && entity.addedToChunk && !this.moreplanets$renderedBosses.contains(entity) && entity.shouldRenderInPass(MinecraftForgeClient.getRenderPass()) && this.renderManager.shouldRender(entity, camera, x, y, z))
            {
                this.renderManager.renderEntityStatic(entity, partialTicks, false);
            }
        }
    }
}