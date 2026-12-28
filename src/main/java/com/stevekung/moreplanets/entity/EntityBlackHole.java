package com.stevekung.moreplanets.entity;

import com.stevekung.moreplanets.core.MorePlanetsMod;
import com.stevekung.moreplanets.core.config.ConfigManagerMP;
import com.stevekung.moreplanets.init.MPSounds;
import com.stevekung.moreplanets.utils.DamageSourceMP;
import com.stevekung.moreplanets.utils.EnumParticleTypesMP;
import net.minecraft.block.Block;
import net.minecraft.block.state.IBlockState;
import net.minecraft.entity.Entity;
import net.minecraft.entity.MoverType;
import net.minecraft.entity.item.EntityFallingBlock;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.network.datasync.DataParameter;
import net.minecraft.network.datasync.DataSerializers;
import net.minecraft.network.datasync.EntityDataManager;
import net.minecraft.util.SoundCategory;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.World;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;

import java.util.Random;

public class EntityBlackHole extends Entity
{
    private static final int DEFAULT_RANGE = 64;
    private static final int DEFAULT_MAX_LIFE = 6000;
    private static final int FALLING_BLOCK_INTERVAL = 4;
    private static final int MAX_FALLING_BLOCKS = 256;
    private int lifeTick;
    private int spawnBlockRadiusTick;
    private static final DataParameter<Integer> RANGE = EntityDataManager.createKey(EntityBlackHole.class, DataSerializers.VARINT);
    private static final DataParameter<Integer> MAX_LIFE = EntityDataManager.createKey(EntityBlackHole.class, DataSerializers.VARINT);

    public EntityBlackHole(World world)
    {
        super(world);
        this.setSize(1.0F, 1.0F);
    }

    @SideOnly(Side.CLIENT)
    public EntityBlackHole(World world, double x, double y, double z)
    {
        this(world);
        this.setPosition(x, y, z);
    }

    @Override
    protected void entityInit()
    {
        this.dataManager.register(RANGE, DEFAULT_RANGE);
        this.dataManager.register(MAX_LIFE, DEFAULT_MAX_LIFE);
    }

    @Override
    public void onUpdate()
    {
        super.onUpdate();
        this.prevPosX = this.posX;
        this.prevPosY = this.posY;
        this.prevPosZ = this.posZ;
        this.move(MoverType.SELF, 0.0D, 0.0D, 0.0D);
        int range = this.getRange();
        double nearestRange = 0.1D;

        for (Entity entity : this.world.getEntitiesWithinAABB(Entity.class, new AxisAlignedBB(this.posX - range, this.posY - range, this.posZ - range, this.posX + range, this.posY + range, this.posZ + range)))
        {
            this.applyGravityToEntities(0.4F, 5000, 2500, 0.3F, range, entity, this.posX - 0.5D, this.posY, this.posZ - 0.5D);
        }

        if (!this.world.isRemote)
        {
            for (Entity nearest : this.world.getEntitiesWithinAABB(Entity.class, new AxisAlignedBB(this.posX - nearestRange, this.posY - nearestRange, this.posZ - nearestRange, this.posX + nearestRange, this.posY + nearestRange, this.posZ + nearestRange)))
            {
                if (nearest instanceof EntityPlayer && ((EntityPlayer) nearest).capabilities.isCreativeMode || nearest instanceof IImmuneBlackHole && ((IImmuneBlackHole) nearest).isImmune())
                {
                    continue;
                }
                if (nearest instanceof EntityPlayer)
                {
                    nearest.attackEntityFrom(DamageSourceMP.BLACK_HOLE, 10.0F);
                }
                if (!(nearest instanceof EntityPlayer) && !(nearest instanceof EntityBlackHole))
                {
                    nearest.setDead();
                }
            }
        }

        int fallingBlockSize = this.world.getEntitiesWithinAABB(EntityFallingBlock.class, new AxisAlignedBB(this.posX - range, this.posY - range, this.posZ - range, this.posX + range, this.posY + range, this.posZ + range)).size();

        if (this.lifeTick == 0)
        {
            this.world.playSound(null, this.getPosition(), MPSounds.BLACK_HOLE_CREATED, SoundCategory.AMBIENT, 2.0F, 1.0F);
        }
        if (this.lifeTick < this.getMaxLife())
        {
            this.lifeTick++;
        }
        if (this.lifeTick % 80 == 0 && this.spawnBlockRadiusTick < 15 && fallingBlockSize <= 32)
        {
            this.spawnBlockRadiusTick++;
        }
        if (this.lifeTick % 20 == 0)
        {
            this.world.playSound(null, this.getPosition(), MPSounds.BLACK_HOLE_AMBIENT, SoundCategory.AMBIENT, 2.0F, 1.0F);
        }

        if (!this.world.isRemote)
        {
            if (this.lifeTick >= this.getMaxLife())
            {
                this.setDead();

                if (ConfigManagerMP.moreplanets_general.enableBlackHoleExplosion)
                {
                    this.world.createExplosion(null, this.posX, this.posY, this.posZ, ConfigManagerMP.moreplanets_general.blackHoleExplosionStrength, true);
                }
                return;
            }
            if (this.ticksExisted % FALLING_BLOCK_INTERVAL == 0)
            {
                this.spawnFallingBlock(MAX_FALLING_BLOCKS - fallingBlockSize);
            }
        }
        else
        {
            for (int i = 0; i < 16; ++i)
            {
                EntityBlackHole.spawnPortalParticle(this, this.rand, 3.0D);
            }
        }
    }

    @Override
    public void setDead()
    {
        this.world.playSound(null, this.getPosition(), MPSounds.BLACK_HOLE_DESTROYED, SoundCategory.AMBIENT, 2.0F, 1.0F);
        super.setDead();
    }

    @Override
    protected void readEntityFromNBT(NBTTagCompound nbt)
    {
        this.lifeTick = nbt.getInteger("LifeTick");
        this.spawnBlockRadiusTick = nbt.getInteger("SpawnBlockRadiusTick");

        // Not available when it was created by the summon command
        if (nbt.hasKey("Range"))
        {
            this.setRange(nbt.getInteger("Range"));
        }
        if (nbt.hasKey("MaxLife"))
        {
            this.setMaxLife(nbt.getInteger("MaxLife"));
        }
    }

    @Override
    protected void writeEntityToNBT(NBTTagCompound nbt)
    {
        nbt.setInteger("LifeTick", this.lifeTick);
        nbt.setInteger("SpawnBlockRadiusTick", this.spawnBlockRadiusTick);
        nbt.setInteger("Range", this.getRange());
        nbt.setInteger("MaxLife", this.getMaxLife());
    }

    public void setRange(int range)
    {
        this.dataManager.set(RANGE, range);
    }

    public void setMaxLife(int maxLife)
    {
        this.dataManager.set(MAX_LIFE, maxLife);
    }

    private int getRange()
    {
        return this.dataManager.get(RANGE);
    }

    private int getMaxLife()
    {
        return this.dataManager.get(MAX_LIFE);
    }

    /**
     * The particle starts at a random point around the black hole and flies towards its center
     */
    public static void spawnPortalParticle(Entity entity, Random rand, double maxDistance)
    {
        // Random direction, evenly spread over a sphere
        double directionY = rand.nextDouble() * 2.0D - 1.0D;
        double horizontal = Math.sqrt(1.0D - directionY * directionY);
        double angle = rand.nextDouble() * Math.PI * 2.0D;
        double distance = 1.0D + rand.nextDouble() * (maxDistance - 1.0D);
        double motionX = Math.cos(angle) * horizontal * distance;
        // The particle also sinks by one block during its life, start lower to keep the sphere centered
        double motionY = directionY * distance - 0.7D;
        double motionZ = Math.sin(angle) * horizontal * distance;
        // Do not let all particles end at the exact same point
        double x = entity.posX + (rand.nextDouble() - 0.5D) * 0.5D;
        double y = entity.posY + 0.5D + (rand.nextDouble() - 0.5D) * 0.5D;
        double z = entity.posZ + (rand.nextDouble() - 0.5D) * 0.5D;
        MorePlanetsMod.PROXY.spawnParticle(EnumParticleTypesMP.DARK_PORTAL, x, y, z, motionX, motionY, motionZ);
    }

    private void spawnFallingBlock(int limit)
    {
        int blockPosX = MathHelper.floor(this.posX);
        int blockPosY = MathHelper.floor(this.posY);
        int blockPosZ = MathHelper.floor(this.posZ);
        int radius = 1 + this.spawnBlockRadiusTick;

        for (int x = -radius; x < radius; x++)
        {
            for (int y = -radius; y < radius; y++)
            {
                for (int z = -radius; z < radius; z++)
                {
                    if (limit <= 0)
                    {
                        return;
                    }

                    double dist = MathHelper.sqrt(x * x + y * y + z * z);

                    if (dist <= radius)
                    {
                        BlockPos pos = new BlockPos(blockPosX + x, blockPosY + y, blockPosZ + z);

                        if (!this.world.isBlockLoaded(pos))
                        {
                            continue;
                        }

                        IBlockState state = this.world.getBlockState(pos);
                        Block block = state.getBlock();

                        // Unbreakable blocks like bedrock have to stay
                        if (!block.isAir(state, this.world, pos) && state.getBlockHardness(this.world, pos) >= 0.0F)
                        {
                            limit--;
                            this.world.setBlockToAir(pos);
                            EntityFallingBlock fallingBlock = new EntityFallingBlock(this.world, blockPosX + x, blockPosY + y, blockPosZ + z, state);
                            fallingBlock.fallTime = 1;
                            fallingBlock.shouldDropItem = false;
                            fallingBlock.motionY += 0.5D;
                            fallingBlock.setLocationAndAngles(blockPosX + x + 0.5D, blockPosY + y, blockPosZ + z + 0.5D, 0.0F, 0.0F);
                            this.world.spawnEntity(fallingBlock);
                        }
                    }
                }
            }
        }
    }

    private void applyGravityToEntities(float gravStrength, float maxGravXZ, float maxGravY, float minGrav, float range, Entity entity, double xCoord, double yCoord, double zCoord)
    {
        if (entity instanceof EntityPlayer && ((EntityPlayer) entity).capabilities.isCreativeMode || entity.getIsInvulnerable() || entity instanceof IImmuneBlackHole && ((IImmuneBlackHole) entity).isImmune())
        {
            return;
        }

        // distance formula
        double dist = Math.sqrt(Math.pow(xCoord + 0.5 - entity.posX, 2) + Math.pow(zCoord + 0.5 - entity.posZ, 2) + Math.pow(yCoord + 0.5 - entity.posY, 2));

        // An entity right in the center would get a NaN motion
        if (dist > range || dist == 0.0D)
        {
            return;
        }

        double xDisplacment = entity.posX - (xCoord + 0.5);
        double yDisplacment = entity.posY - (yCoord + 0.5);
        double zDisplacment = entity.posZ - (zCoord + 0.5);
        // http://en.wikipedia.org/wiki/Spherical_coordinate_system#Coordinate_system_conversions
        double theta = Math.acos(zDisplacment / dist);
        double phi = Math.atan2(yDisplacment, xDisplacment);
        // Gravity decreases linearly
        double gravForce = gravStrength * (1 - dist / range);

        gravForce *= 2.0D;

        double vecX = -gravForce * Math.sin(theta) * Math.cos(phi);
        double vecY = -gravForce * Math.sin(theta) * Math.sin(phi);
        double vecZ = -gravForce * Math.cos(theta);

        // trims gravity above max
        if (Math.abs(vecX) > maxGravXZ)
        {
            vecX *= maxGravXZ / Math.abs(vecX);
        }
        if (Math.abs(vecY) > maxGravY)
        {
            vecY *= maxGravY / Math.abs(vecY);
        }
        if (Math.abs(vecZ) > maxGravXZ)
        {
            vecZ *= maxGravXZ / Math.abs(vecZ);
        }

        // trims gravity below min
        if (Math.abs(vecX) < minGrav)
        {
            vecX = 0;
        }
        if (Math.abs(vecY) < minGrav)
        {
            vecY = 0;
        }
        if (Math.abs(vecZ) < minGrav)
        {
            vecZ = 0;
        }
        entity.addVelocity(vecX, vecY, vecZ);
    }
}