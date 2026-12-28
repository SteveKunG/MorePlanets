package com.stevekung.moreplanets.planets.nibiru.entity;

import com.stevekung.lib.utils.ColorUtils;
import com.stevekung.lib.utils.JsonUtils;
import com.stevekung.moreplanets.core.MorePlanetsMod;
import com.stevekung.moreplanets.init.MPItems;
import com.stevekung.moreplanets.planets.nibiru.dimension.WorldProviderNibiru;
import com.stevekung.moreplanets.planets.nibiru.entity.projectile.EntityVeinBall;
import com.stevekung.moreplanets.planets.nibiru.entity.weather.EntityNibiruLightningBolt;
import com.stevekung.moreplanets.utils.BossType;
import com.stevekung.moreplanets.utils.IMorePlanetsBoss;
import com.stevekung.moreplanets.utils.entity.ISpaceMob;
import io.netty.buffer.ByteBuf;
import micdoodle8.mods.galacticraft.api.entity.IEntityBreathable;
import micdoodle8.mods.galacticraft.core.GalacticraftCore;
import micdoodle8.mods.galacticraft.core.network.PacketSimple;
import micdoodle8.mods.galacticraft.core.network.PacketSimple.EnumSimplePacket;
import micdoodle8.mods.galacticraft.core.tile.TileEntityDungeonSpawner;
import micdoodle8.mods.galacticraft.core.util.ConfigManagerCore;
import micdoodle8.mods.galacticraft.core.util.GCCoreUtil;
import net.minecraft.entity.*;
import net.minecraft.entity.item.EntityXPOrb;
import net.minecraft.entity.monster.EntityMob;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.network.datasync.DataParameter;
import net.minecraft.network.datasync.DataSerializers;
import net.minecraft.network.datasync.EntityDataManager;
import net.minecraft.potion.PotionEffect;
import net.minecraft.util.DamageSource;
import net.minecraft.util.EnumParticleTypes;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.util.text.TextComponentTranslation;
import net.minecraft.world.BossInfo;
import net.minecraft.world.BossInfoServer;
import net.minecraft.world.World;
import net.minecraftforge.fml.common.network.NetworkRegistry.TargetPoint;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;

import java.util.List;
import java.util.UUID;

public class EntityVeinFloater extends EntityMob implements IMorePlanetsBoss, IEntityBreathable, ISpaceMob, IEntityMultiPart
{
    private static final int STORM_TIME = 100;
    private TileEntityDungeonSpawner<?> spawner;
    public int deathTicks;
    private int entitiesWithinLast;
    private static final DataParameter<Boolean> VINE_PULL = EntityDataManager.createKey(EntityVeinFloater.class, DataSerializers.BOOLEAN);
    private final MultiPartEntityPart[] partArray;
    private final MultiPartEntityPart partHead;
    private final MultiPartEntityPart partTentacle0;
    private final MultiPartEntityPart partTentacle1;
    private final MultiPartEntityPart partTentacle2;
    private final MultiPartEntityPart partHoodN;
    private final MultiPartEntityPart partHoodE;
    private final MultiPartEntityPart partHoodW;
    private final MultiPartEntityPart partHoodS;
    private final BossInfoServer bossInfo = new BossInfoServer(this.getDisplayName(), BossInfo.Color.BLUE, BossInfo.Overlay.PROGRESS);
    private UUID bossInfoUUID = this.bossInfo.getUniqueId();

    public EntityVeinFloater(World world)
    {
        super(world);
        this.ignoreFrustumCheck = true;
        this.partArray = new MultiPartEntityPart[] {
                this.partHead = new MultiPartEntityPart(this, "head", 7.0F, 5.0F),
                this.partHoodN = new MultiPartEntityPart(this, "hood_n", 6.0F, 2.0F),
                this.partHoodE = new MultiPartEntityPart(this, "hood_e", 6.0F, 2.0F),
                this.partHoodW = new MultiPartEntityPart(this, "hood_w", 6.0F, 2.0F),
                this.partHoodS = new MultiPartEntityPart(this, "hood_s", 6.0F, 2.0F),
                this.partTentacle2 = new MultiPartEntityPart(this, "tentacle_2", 7.0F, 5.0F),
                this.partTentacle1 = new MultiPartEntityPart(this, "tentacle_1", 7.0F, 5.0F),
                this.partTentacle0 = new MultiPartEntityPart(this, "tentacle_0", 7.0F, 5.0F)
        };
        this.isImmuneToFire = true;
        this.setSize(16.0F, 16.0F);

        if (world.isRemote)
        {
            MorePlanetsMod.PROXY.addBoss(this);
        }
    }

    @Override
    public float getEyeHeight()
    {
        return 16.0F;
    }

    @Override
    protected void entityInit()
    {
        super.entityInit();
        this.dataManager.register(VINE_PULL, false);
    }

    @Override
    public void writeEntityToNBT(NBTTagCompound nbt)
    {
        super.writeEntityToNBT(nbt);

        if (this.dataManager.get(VINE_PULL))
        {
            nbt.setBoolean("VinePull", true);
        }
    }

    @Override
    public void readEntityFromNBT(NBTTagCompound nbt)
    {
        super.readEntityFromNBT(nbt);
        this.dataManager.set(VINE_PULL, nbt.getBoolean("VinePull"));
    }

    @Override
    public void onUpdate()
    {
        super.onUpdate();
        this.motionY *= 0.5D;

        if (this.getHealth() <= 0.0F)
        {
            this.dataManager.set(VINE_PULL, false);
            return;
        }

        int tick = this.ticksExisted;
        tick %= 600;

        if (this.getHealth() <= this.getMaxHealth() / 3)
        {
            this.updateStorm();

            if (this.rand.nextFloat() > 0.975F && !this.isDead)
            {
                EntityPlayer player = this.world.getClosestPlayer(this.posX, this.posY, this.posZ, 32, false);

                if (player != null && !player.capabilities.isCreativeMode && !player.isDead)
                {
                    EntityNibiruLightningBolt bolt = new EntityNibiruLightningBolt(this.world);
                    bolt.setLocationAndAngles(player.posX, player.posY, player.posZ, 0.0F, 0.0F);
                    this.world.spawnEntity(bolt);
                }
            }
        }
        else if (this.getHealth() <= this.getMaxHealth() / 2)
        {
            if (!this.isDead)
            {
                if (tick > 300)
                {
                    this.dataManager.set(VINE_PULL, true);
                }
                else
                {
                    this.dataManager.set(VINE_PULL, false);
                }
            }
        }
        else
        {
            this.dataManager.set(VINE_PULL, false);

            if (!this.world.isRemote && this.ticksExisted % 200 == 0)
            {
                List<EntityVeinFloaterMinion> minionList = this.world.getEntitiesWithinAABB(EntityVeinFloaterMinion.class, new AxisAlignedBB(this.posX - 32, this.posY - 32, this.posZ - 32, this.posX + 32, this.posY + 32, this.posZ + 32));

                if (minionList.size() <= 32)
                {
                    EntityVeinFloaterMinion tentacle1 = new EntityVeinFloaterMinion(this.world);
                    tentacle1.setLocationAndAngles(this.posX + 2.0F, this.posY + 12.0F, this.posZ + 2.0F, 0.0F, 0.0F);
                    tentacle1.setAbsorptionAmount(20.0F);
                    this.world.spawnEntity(tentacle1);

                    EntityVeinFloaterMinion tentacle2 = new EntityVeinFloaterMinion(this.world);
                    tentacle2.setLocationAndAngles(this.posX - 2.0F, this.posY + 12.0F, this.posZ - 2.0F, 0.0F, 0.0F);
                    tentacle2.setAbsorptionAmount(20.0F);
                    this.world.spawnEntity(tentacle2);

                    EntityVeinFloaterMinion tentacle3 = new EntityVeinFloaterMinion(this.world);
                    tentacle3.setLocationAndAngles(this.posX + 2.0F, this.posY + 12.0F, this.posZ - 2.0F, 0.0F, 0.0F);
                    tentacle3.setAbsorptionAmount(20.0F);
                    this.world.spawnEntity(tentacle3);

                    EntityVeinFloaterMinion tentacle4 = new EntityVeinFloaterMinion(this.world);
                    tentacle4.setLocationAndAngles(this.posX - 2.0F, this.posY + 12.0F, this.posZ + 2.0F, 0.0F, 0.0F);
                    tentacle4.setAbsorptionAmount(20.0F);
                    this.world.spawnEntity(tentacle4);
                }
            }
        }

        if (this.getVinePull())
        {
            int range = 16;
            List<EntityPlayer> entitiesAroundBH = this.world.getEntitiesWithinAABB(EntityPlayer.class, new AxisAlignedBB(this.posX - range, this.posY - range, this.posZ - range, this.posX + range, this.posY + range, this.posZ + range));

            for (EntityPlayer entity : entitiesAroundBH)
            {
                if (!entity.capabilities.isCreativeMode)
                {
                    double motionX = this.posX - entity.posX;
                    double motionY = this.posY - entity.posY + 12.0D;
                    double motionZ = this.posZ - entity.posZ;
                    entity.motionX = motionX * 0.025F;
                    entity.motionY = motionY * 0.025F;
                    entity.motionZ = motionZ * 0.025F;
                    this.world.getEntitiesWithinAABB(EntityPlayer.class, new AxisAlignedBB(this.posX - 1.0D, this.posY - 1.0D, this.posZ - 1.0D, this.posX + 5.0D, this.posY + 12.5D, this.posZ + 5.0D)).forEach(near -> near.attackEntityFrom(DamageSource.causeMobDamage(this), 8.0F));
                }
            }
        }
    }

    private void updateStorm()
    {
        if (!this.world.isRemote && this.world.provider instanceof WorldProviderNibiru)
        {
            ((WorldProviderNibiru) this.world.provider).setBossStorm(STORM_TIME);
        }
    }

    @Override
    public boolean attackEntityFrom(DamageSource damageSource, float damage)
    {
        if (!(damageSource.getImmediateSource() instanceof EntityVeinBall) && damageSource != DamageSource.LIGHTNING_BOLT)
        {
            if (this.isEntityInvulnerable(damageSource))
            {
                return false;
            }
            else if (super.attackEntityFrom(damageSource, damage))
            {
                Entity entity = damageSource.getTrueSource();

                if (this.getPassengers().contains(entity) && this.getRidingEntity() != entity)
                {
                    if (entity != this)
                    {
                        this.setRevengeTarget((EntityLivingBase) entity);
                    }
                }
                return true;
            }
            else
            {
                return false;
            }
        }
        return false;
    }

    @Override
    public boolean canBeCollidedWith()
    {
        return true;
    }

    @Override
    @SideOnly(Side.CLIENT)
    public AxisAlignedBB getRenderBoundingBox()
    {
        return this.getEntityBoundingBox().grow(3.0D, 2.5D, 3.0D);
    }

    @Override
    protected void collideWithEntity(Entity entity) {}

    // Nothing pushes the boss, without this its own minions and parts would hurt it by entity cramming
    @Override
    protected void collideWithNearbyEntities() {}

    @Override
    public void onKillCommand()
    {
        this.setHealth(0.0F);
    }

    @Override
    public void fall(float distance, float damageMultiplier) {}

    @Override
    public void addPotionEffect(PotionEffect effect) {}

    @Override
    public boolean isInWater()
    {
        return false;
    }

    @Override
    public boolean handleWaterMovement()
    {
        return false;
    }

    @Override
    public void knockBack(Entity entity, float strength, double xRatio, double zRatio) {}

    @Override
    protected void applyEntityAttributes()
    {
        super.applyEntityAttributes();
        this.getEntityAttribute(SharedMonsterAttributes.MAX_HEALTH).setBaseValue(1000.0F * ConfigManagerCore.dungeonBossHealthMod);
        this.getEntityAttribute(SharedMonsterAttributes.MOVEMENT_SPEED).setBaseValue(0.0D);
    }

    @Override
    protected void updateAITasks()
    {
        if (this.ticksExisted % 40 == 0)
        {
            this.heal(10.0F);
        }
    }

    @Override
    public boolean canBePushed()
    {
        return false;
    }

    @Override
    protected void onDeathUpdate()
    {
        ++this.deathTicks;

        if (this.deathTicks >= 180 && this.deathTicks <= 200)
        {
            float f = (this.rand.nextFloat() - 0.5F) * 5.5F;
            float f1 = (this.rand.nextFloat() - 0.5F) * 28.0F;
            float f2 = (this.rand.nextFloat() - 0.5F) * 5.5F;
            this.world.spawnParticle(EnumParticleTypes.EXPLOSION_HUGE, this.posX + f, this.posY + 2.0D + f1, this.posZ + f2, 0.0D, 0.0D, 0.0D);
        }

        int i;
        int j;

        if (!this.world.isRemote)
        {
            if (this.deathTicks >= 180 && this.deathTicks % 5 == 0)
            {
                GalacticraftCore.packetPipeline.sendToAllAround(new PacketSimple(EnumSimplePacket.C_PLAY_SOUND_EXPLODE, GCCoreUtil.getDimensionID(this.world), new Object[] {}), new TargetPoint(GCCoreUtil.getDimensionID(this.world), this.posX, this.posY, this.posZ, 40.0D));
            }
            if (this.deathTicks > 150 && this.deathTicks % 5 == 0)
            {
                i = 200;

                while (i > 0)
                {
                    j = EntityXPOrb.getXPSplit(i);
                    i -= j;
                    this.world.spawnEntity(new EntityXPOrb(this.world, this.posX, this.posY, this.posZ, j));
                }
            }

            if (this.deathTicks == 40)
            {
                GalacticraftCore.packetPipeline.sendToAllAround(new PacketSimple(EnumSimplePacket.C_PLAY_SOUND_BOSS_DEATH, GCCoreUtil.getDimensionID(this.world), new Object[] { this.getSoundPitch() - 0.1F }), new TargetPoint(GCCoreUtil.getDimensionID(this.world), this.posX, this.posY, this.posZ, 40.0D));
            }
        }

        if (this.deathTicks == 200 && !this.world.isRemote)
        {
            i = 200;

            while (i > 0)
            {
                j = EntityXPOrb.getXPSplit(i);
                i -= j;
                this.world.spawnEntity(new EntityXPOrb(this.world, this.posX, this.posY, this.posZ, j));
            }

            this.entityDropItem(new ItemStack(MPItems.NIBIRU_DUNGEON_KEY_BLADE), 0.5F);
            this.setDead();

            if (this.spawner != null)
            {
                this.spawner.isBossDefeated = true;
                this.spawner.boss = null;
                this.spawner.spawned = false;
            }
        }
    }

    @Override
    public void onLivingUpdate()
    {
        if (this.spawner != null)
        {
            List<EntityPlayer> playersWithin = this.world.getEntitiesWithinAABB(EntityPlayer.class, this.spawner.getRangeBounds());
            int entitiesWithin = playersWithin.size();

            if (entitiesWithin == 0 && this.entitiesWithinLast != 0)
            {
                this.world.getEntitiesWithinAABB(EntityPlayer.class, this.spawner.getRangeBoundsPlus11()).forEach(player -> player.sendMessage(new TextComponentTranslation("gui.skeleton_boss.message").setStyle(JsonUtils.red())));
                this.setDead();
                return;
            }
            this.entitiesWithinLast = entitiesWithin;
        }

        this.partTentacle0.onUpdate();
        this.partTentacle0.setLocationAndAngles(this.posX, this.posY, this.posZ, 0.0F, 0.0F);

        this.partTentacle1.onUpdate();
        this.partTentacle1.setLocationAndAngles(this.posX, this.posY + 5.0D, this.posZ, 0.0F, 0.0F);

        this.partTentacle2.onUpdate();
        this.partTentacle2.setLocationAndAngles(this.posX, this.posY + 10.0D, this.posZ, 0.0F, 0.0F);

        this.partHead.onUpdate();
        this.partHead.setLocationAndAngles(this.posX, this.posY + 13.0D, this.posZ, 0.0F, 0.0F);

        this.partHoodN.onUpdate();
        this.partHoodN.setLocationAndAngles(this.posX, this.posY + 13.0D, this.posZ - 6.0D, 0.0F, 0.0F);

        this.partHoodE.onUpdate();
        this.partHoodE.setLocationAndAngles(this.posX + 6.0D, this.posY + 13.0D, this.posZ, 0.0F, 0.0F);

        this.partHoodW.onUpdate();
        this.partHoodW.setLocationAndAngles(this.posX - 6.0D, this.posY + 13.0D, this.posZ, 0.0F, 0.0F);

        this.partHoodS.onUpdate();
        this.partHoodS.setLocationAndAngles(this.posX, this.posY + 13.0D, this.posZ + 6.0D, 0.0F, 0.0F);

        this.bossInfo.setPercent(this.getHealth() / this.getMaxHealth());
        super.onLivingUpdate();
    }

    @Override
    public void setDead()
    {
        if (this.spawner != null)
        {
            this.spawner.isBossDefeated = false;
            this.spawner.boss = null;
            this.spawner.spawned = false;
        }

        if (this.world.isRemote)
        {
            MorePlanetsMod.PROXY.removeBoss(this);
        }
        super.setDead();
    }

    @Override
    public void onBossSpawned(TileEntityDungeonSpawner spawner)
    {
        this.spawner = spawner;
    }

    @Override
    public EnumMobType getMobType()
    {
        return EnumMobType.NIBIRU;
    }

    @Override
    public boolean canBreath()
    {
        return true;
    }

    @Override
    public void addTrackingPlayer(EntityPlayerMP player)
    {
        this.bossInfo.addPlayer(player);
    }

    @Override
    public void removeTrackingPlayer(EntityPlayerMP player)
    {
        this.bossInfo.removePlayer(player);
    }

    @Override
    protected boolean canDespawn()
    {
        return false;
    }

    @Override
    public World getWorld()
    {
        return this.world;
    }

    @Override
    public boolean attackEntityFromPart(MultiPartEntityPart part, DamageSource source, float damage)
    {
        if (source == DamageSource.IN_FIRE || source == DamageSource.ON_FIRE || source == DamageSource.LAVA)
        {
            return false;
        }
        return this.attackEntityFrom(source, damage);
    }

    @Override
    public Entity[] getParts()
    {
        return this.partArray;
    }

    @Override
    public boolean isNonBoss()
    {
        return false;
    }

    @Override
    public UUID getBossUUID()
    {
        return this.bossInfoUUID;
    }

    @Override
    public String getBossName()
    {
        return this.getName();
    }

    @Override
    public BossType getBossType()
    {
        return BossType.NIBIRU;
    }

    @Override
    public int getBossTextColor()
    {
        return ColorUtils.rgbToDecimal(189, 95, 17);
    }

    @Override
    public void writeSpawnData(ByteBuf buffer)
    {
        buffer.writeLong(this.bossInfoUUID.getMostSignificantBits());
        buffer.writeLong(this.bossInfoUUID.getLeastSignificantBits());
    }

    @Override
    @SideOnly(Side.CLIENT)
    public void readSpawnData(ByteBuf buffer)
    {
        long msb = buffer.readLong();
        long lsb = buffer.readLong();
        this.bossInfoUUID = new UUID(msb, lsb);
    }

    public boolean getVinePull()
    {
        return this.dataManager.get(VINE_PULL);
    }
}