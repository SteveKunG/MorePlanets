package com.stevekung.moreplanets.planets.nibiru.tileentity;

import com.stevekung.lib.utils.LangUtils;
import com.stevekung.moreplanets.core.event.ClientEventHandler;
import com.stevekung.moreplanets.init.MPBlocks;
import com.stevekung.moreplanets.init.MPSounds;
import micdoodle8.mods.galacticraft.api.tile.IDisableableMachine;
import micdoodle8.mods.galacticraft.api.transmission.NetworkType;
import micdoodle8.mods.galacticraft.api.transmission.tile.IConnector;
import micdoodle8.mods.galacticraft.core.energy.item.ItemElectricBase;
import micdoodle8.mods.galacticraft.core.energy.tile.TileBaseUniversalElectricalSource;
import micdoodle8.mods.miccore.Annotations.NetworkedField;
import net.minecraft.block.state.IBlockState;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Blocks;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.NonNullList;
import net.minecraft.util.SoundCategory;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.text.TextFormatting;
import net.minecraftforge.fml.relauncher.Side;

import java.util.*;

public class TileEntityNuclearWasteGenerator extends TileBaseUniversalElectricalSource implements IConnector, IDisableableMachine
{
    public static final int MAX_GENERATE = 50000;
    @NetworkedField(targetSide = Side.CLIENT)
    public float generateTick;
    @NetworkedField(targetSide = Side.CLIENT)
    public boolean disabled;
    @NetworkedField(targetSide = Side.CLIENT)
    public int disableCooldown;
    @NetworkedField(targetSide = Side.CLIENT)
    public boolean missingTank;
    @NetworkedField(targetSide = Side.CLIENT)
    public boolean missingWaste;
    @NetworkedField(targetSide = Side.CLIENT)
    public int sourceCount;
    private int alertTick;
    private static final int CHECK_INTERVAL = 10;
    private static final int DEPLETE_CHANCE = 5000000;
    private static final BlockPos[] TANKS = { new BlockPos(3, 0, 0), new BlockPos(-3, 0, 0), new BlockPos(0, 0, 3), new BlockPos(0, 0, -3), new BlockPos(2, 0, 2), new BlockPos(-2, 0, 2), new BlockPos(2, 0, -2), new BlockPos(-2, 0, -2) };
    private static final BlockPos[] WASTES = { new BlockPos(1, -1, 0), new BlockPos(-1, -1, 0), new BlockPos(0, -1, 1), new BlockPos(0, -1, -1), new BlockPos(1, -1, 1), new BlockPos(-1, -1, 1), new BlockPos(-1, -1, -1), new BlockPos(1, -1, -1) };
    private static final Map<BlockPos, IBlockState> MULTI_BLOCK_LISTS = new HashMap<>();
    public final List<BlockPos> multiTileClientLists = new ArrayList<>();
    public final Map<BlockPos, IBlockState> multiBlockClientLists = new HashMap<>();
    public boolean initMultiBlock;

    static
    {
        MULTI_BLOCK_LISTS.put(new BlockPos(1, -1, 0), MPBlocks.NUCLEAR_WASTE_FLUID_BLOCK.getDefaultState());
        MULTI_BLOCK_LISTS.put(new BlockPos(1, -1, 1), MPBlocks.NUCLEAR_WASTE_FLUID_BLOCK.getDefaultState());
        MULTI_BLOCK_LISTS.put(new BlockPos(1, -1, -1), MPBlocks.NUCLEAR_WASTE_FLUID_BLOCK.getDefaultState());
        MULTI_BLOCK_LISTS.put(new BlockPos(-1, -1, -1), MPBlocks.NUCLEAR_WASTE_FLUID_BLOCK.getDefaultState());
        MULTI_BLOCK_LISTS.put(new BlockPos(-1, -1, 1), MPBlocks.NUCLEAR_WASTE_FLUID_BLOCK.getDefaultState());
        MULTI_BLOCK_LISTS.put(new BlockPos(-1, -1, 0), MPBlocks.NUCLEAR_WASTE_FLUID_BLOCK.getDefaultState());
        MULTI_BLOCK_LISTS.put(new BlockPos(0, -1, 1), MPBlocks.NUCLEAR_WASTE_FLUID_BLOCK.getDefaultState());
        MULTI_BLOCK_LISTS.put(new BlockPos(0, -1, -1), MPBlocks.NUCLEAR_WASTE_FLUID_BLOCK.getDefaultState());

        MULTI_BLOCK_LISTS.put(new BlockPos(3, 0, 0), MPBlocks.NUCLEAR_WASTE_TANK.getDefaultState());
        MULTI_BLOCK_LISTS.put(new BlockPos(2, 0, 2), MPBlocks.NUCLEAR_WASTE_TANK.getDefaultState());
        MULTI_BLOCK_LISTS.put(new BlockPos(2, 0, -2), MPBlocks.NUCLEAR_WASTE_TANK.getDefaultState());

        MULTI_BLOCK_LISTS.put(new BlockPos(-3, 0, 0), MPBlocks.NUCLEAR_WASTE_TANK.getDefaultState());
        MULTI_BLOCK_LISTS.put(new BlockPos(-2, 0, -2), MPBlocks.NUCLEAR_WASTE_TANK.getDefaultState());
        MULTI_BLOCK_LISTS.put(new BlockPos(-2, 0, 2), MPBlocks.NUCLEAR_WASTE_TANK.getDefaultState());

        MULTI_BLOCK_LISTS.put(new BlockPos(0, 0, 3), MPBlocks.NUCLEAR_WASTE_TANK.getDefaultState());
        MULTI_BLOCK_LISTS.put(new BlockPos(0, 0, -3), MPBlocks.NUCLEAR_WASTE_TANK.getDefaultState());
    }

    public TileEntityNuclearWasteGenerator()
    {
        super("container.nuclear_waste_generator.name");
        this.inventory = NonNullList.withSize(1, ItemStack.EMPTY);
        this.initMultiBlock = true;
        this.setTierGC(4);
        this.storage.setCapacity(100000000.0F);
        this.storage.setMaxExtract(MAX_GENERATE);
    }

    @Override
    public int getPacketCooldown()
    {
        return 1;
    }

    @Override
    public void update()
    {
        super.update();
        this.alertTick++;

        if (this.initMultiBlock)
        {
            this.multiTileClientLists.add(new BlockPos(3, 0, 0));
            this.multiTileClientLists.add(new BlockPos(2, 0, 2));
            this.multiTileClientLists.add(new BlockPos(2, 0, -2));
            this.multiTileClientLists.add(new BlockPos(-3, 0, 0));
            this.multiTileClientLists.add(new BlockPos(-2, 0, -2));
            this.multiTileClientLists.add(new BlockPos(-2, 0, 2));
            this.multiTileClientLists.add(new BlockPos(0, 0, 3));
            this.multiTileClientLists.add(new BlockPos(0, 0, -3));
            this.multiBlockClientLists.putAll(MULTI_BLOCK_LISTS);
            this.initMultiBlock = false;
        }

        if (!this.world.isRemote)
        {
            if (!this.disabled)
            {
                if (this.generateTick > 0)
                {
                    this.receiveEnergyGC(null, this.generateTick, false);

                    // Roll the chance first, looking up all blocks every tick is expensive
                    for (BlockPos offset : WASTES)
                    {
                        if (this.world.rand.nextInt(DEPLETE_CHANCE) == 0 && this.getWaste(this.getPos().add(offset)))
                        {
                            this.world.setBlockState(this.getPos().add(offset), Blocks.OBSIDIAN.getDefaultState());
                        }
                    }
                    for (BlockPos offset : TANKS)
                    {
                        if (this.world.rand.nextInt(DEPLETE_CHANCE) == 0 && this.getTank(this.getPos().add(offset)))
                        {
                            TileEntity tank = this.world.getTileEntity(this.getPos().add(offset));
                            ((TileEntityNuclearWasteTank) tank).hasRod = false;
                            tank.markDirty();
                        }
                    }

                    this.ticks = this.ticks + this.world.rand.nextInt(2);

                    if (this.ticks % 33 == 0)
                    {
                        this.world.playSound(null, this.getPos(), MPSounds.MACHINE_GENERATOR_AMBIENT, SoundCategory.BLOCKS, 0.05F, 1.0F);
                    }
                    if (this.alertTick % 100 == 0)
                    {
                        if (this.missingWaste || this.missingTank)
                        {
                            this.world.playSound(null, this.getPos(), MPSounds.MACHINE_ALERT, SoundCategory.BLOCKS, 5.0F, 1.0F);
                        }
                    }
                }

                // The first check has to be right after loading, the saved values can be outdated
                if (this.alertTick % CHECK_INTERVAL == 1)
                {
                    this.missingWaste = !this.hasValidWaste();
                    this.missingTank = !this.hasValidTank();
                    this.sourceCount = this.countSources();
                }

                if (!this.missingWaste && !this.missingTank)
                {
                    this.generateTick = Math.min(this.generateTick + Math.max(this.generateTick * 0.005F, 1.0F), MAX_GENERATE);
                }
                else
                {
                    this.generateTick = Math.max(this.generateTick - 10.0F, 0);
                }
                this.generateTick = Math.min(Math.max(this.generateTick, 0.0F), this.getMaxEnergyStoredGC());
            }
            this.produce();
            this.recharge(this.getInventory().get(0));
        }
        else
        {
            for (BlockPos renderPos : ClientEventHandler.WASTE_RENDER_POS)
            {
                this.multiBlockClientLists.entrySet().removeIf(entry -> this.pos.equals(renderPos) && this.world.getBlockState(this.pos.add(entry.getKey())) == entry.getValue());
                this.multiTileClientLists.removeIf(pos -> this.pos.equals(renderPos) && this.world.getTileEntity(this.pos.add(pos)) instanceof TileEntityNuclearWasteTank);
            }
        }
    }

    @Override
    public void readFromNBT(NBTTagCompound nbt)
    {
        super.readFromNBT(nbt);
        this.generateTick = nbt.getFloat("GenerateTick");
        this.setDisabled(0, nbt.getBoolean("Disabled"));
        this.disableCooldown = nbt.getInteger("DisabledCooldown");
        this.missingTank = nbt.getBoolean("MissingTank");
        this.missingWaste = nbt.getBoolean("MissingWaste");
        this.sourceCount = nbt.getInteger("SourceCount");
    }

    @Override
    public NBTTagCompound writeToNBT(NBTTagCompound nbt)
    {
        super.writeToNBT(nbt);
        nbt.setFloat("GenerateTick", this.generateTick);
        nbt.setInteger("DisabledCooldown", this.disableCooldown);
        nbt.setBoolean("Disabled", this.getDisabled(0));
        nbt.setBoolean("MissingTank", this.missingTank);
        nbt.setBoolean("MissingWaste", this.missingWaste);
        nbt.setInteger("SourceCount", this.sourceCount);
        return nbt;
    }

    @Override
    public float receiveElectricity(EnumFacing from, float energy, int tier, boolean doReceive)
    {
        return 0;
    }

    @Override
    public EnumSet<EnumFacing> getElectricalInputDirections()
    {
        return EnumSet.noneOf(EnumFacing.class);
    }

    @Override
    public EnumSet<EnumFacing> getElectricalOutputDirections()
    {
        return EnumSet.of(this.getElectricOutputDirection());
    }

    @Override
    public EnumFacing getElectricOutputDirection()
    {
        return EnumFacing.DOWN;
    }

    @Override
    public boolean canConnect(EnumFacing direction, NetworkType type)
    {
        if (direction == null || type != NetworkType.POWER)
        {
            return false;
        }
        return direction == this.getElectricOutputDirection();
    }

    @Override
    public void setDisabled(int index, boolean disabled)
    {
        if (this.disableCooldown == 0)
        {
            this.disabled = disabled;
            this.disableCooldown = 0;
        }
    }

    @Override
    public boolean getDisabled(int index)
    {
        return this.disabled;
    }

    @Override
    public int getInventoryStackLimit()
    {
        return 1;
    }

    @Override
    public boolean isUsableByPlayer(EntityPlayer player)
    {
        if (this.world.getTileEntity(this.pos) != this)
        {
            return false;
        }
        else
        {
            return player.getDistanceSq(this.pos.getX() + 0.5D, this.pos.getY() + 0.5D, this.pos.getZ() + 0.5D) <= 64.0D;
        }
    }

    @Override
    public int[] getSlotsForFace(EnumFacing side)
    {
        return new int[] { 0 };
    }

    @Override
    public boolean canExtractItem(int slot, ItemStack itemStack, EnumFacing side)
    {
        return slot == 0;
    }

    @Override
    public boolean isItemValidForSlot(int slot, ItemStack itemStack)
    {
        return slot == 0 && ItemElectricBase.isElectricItem(itemStack.getItem());
    }

    public int getScaledElecticalLevel(int i)
    {
        return (int) Math.floor(this.getEnergyStoredGC() * i / this.getMaxEnergyStoredGC());
    }

    public String getStatus()
    {
        if (this.getDisabled(0))
        {
            return TextFormatting.GOLD + LangUtils.translate("gui.status.disabled.name");
        }
        if (this.sourceCount == 0)
        {
            return TextFormatting.RED + LangUtils.translate("gui.status.power_source_not_detected.name");
        }
        if (this.sourceCount < WASTES.length + TANKS.length)
        {
            return TextFormatting.RED + LangUtils.translate("gui.status.power_source_incomplete.name");
        }
        if (this.missingTank && this.missingWaste)
        {
            return TextFormatting.RED + LangUtils.translate("gui.status.waste_and_tank_depleted.name");
        }
        if (this.missingTank)
        {
            return TextFormatting.RED + LangUtils.translate("gui.status.waste_tank_depleted.name");
        }
        if (this.missingWaste)
        {
            return TextFormatting.RED + LangUtils.translate("gui.status.waste_depleted.name");
        }
        if (this.generateTick > 0)
        {
            return TextFormatting.DARK_GREEN + LangUtils.translate("gui.status.collectingenergy.name");
        }
        return TextFormatting.DARK_RED + LangUtils.translate("gui.status.no_waste_sources.name");
    }

    /**
     * Sides between two guide blocks of the same kind are hidden
     */
    public boolean isGuideSideVisible(BlockPos offset, IBlockState state, EnumFacing side)
    {
        IBlockState neighbour = this.multiBlockClientLists.get(offset.offset(side));
        return neighbour == null || neighbour != state;
    }

    /**
     * Depleted waste (obsidian) and tanks without a rod are still sources, they only have to be refilled
     */
    private int countSources()
    {
        int count = 0;

        for (BlockPos offset : WASTES)
        {
            IBlockState blockState = this.world.getBlockState(this.getPos().add(offset));

            if (blockState == MPBlocks.NUCLEAR_WASTE_FLUID_BLOCK.getDefaultState() || blockState == Blocks.OBSIDIAN.getDefaultState())
            {
                count++;
            }
        }
        for (BlockPos offset : TANKS)
        {
            if (this.world.getBlockState(this.getPos().add(offset)) == MPBlocks.NUCLEAR_WASTE_TANK.getDefaultState())
            {
                count++;
            }
        }
        return count;
    }

    private boolean hasValidTank()
    {
        for (BlockPos offset : TANKS)
        {
            if (!this.getTank(this.getPos().add(offset)))
            {
                return false;
            }
        }
        return true;
    }

    private boolean hasValidWaste()
    {
        for (BlockPos offset : WASTES)
        {
            if (!this.getWaste(this.getPos().add(offset)))
            {
                return false;
            }
        }
        return true;
    }

    private boolean getWaste(BlockPos pos)
    {
        return this.world.getBlockState(pos) == MPBlocks.NUCLEAR_WASTE_FLUID_BLOCK.getDefaultState();
    }

    private boolean getTank(BlockPos pos)
    {
        if (this.world.getBlockState(pos) == MPBlocks.NUCLEAR_WASTE_TANK.getDefaultState())
        {
            return this.world.getTileEntity(pos) instanceof TileEntityNuclearWasteTank && ((TileEntityNuclearWasteTank) this.world.getTileEntity(pos)).hasRod;
        }
        return false;
    }
}