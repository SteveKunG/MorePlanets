package com.stevekung.moreplanets.planets.diona.world.gen.structure;

import com.stevekung.lib.utils.enums.CachedEnum;
import com.stevekung.moreplanets.init.MPBlocks;
import com.stevekung.moreplanets.init.MPLootTables;
import com.stevekung.moreplanets.planets.diona.tileentity.TileEntityCrashedAlienProbe;
import com.stevekung.moreplanets.tileentity.TileEntityAlienChest;
import com.stevekung.moreplanets.tileentity.TileEntityAlienDefenderBeacon;
import com.stevekung.moreplanets.utils.tileentity.TileEntityChestMP;
import com.stevekung.moreplanets.utils.world.gen.feature.ElectricFireBlockProcessor;
import micdoodle8.mods.galacticraft.core.GCBlocks;
import micdoodle8.mods.galacticraft.core.blocks.BlockBrightLamp;
import micdoodle8.mods.galacticraft.core.blocks.BlockMachineBase;
import micdoodle8.mods.galacticraft.core.blocks.BlockMachineTiered;
import micdoodle8.mods.galacticraft.core.blocks.BlockScreen;
import micdoodle8.mods.galacticraft.core.tile.TileEntityAirLockController;
import micdoodle8.mods.galacticraft.core.tile.TileEntityEnergyStorageModule;
import micdoodle8.mods.galacticraft.core.tile.TileEntityFallenMeteor;
import micdoodle8.mods.galacticraft.core.tile.TileEntityScreen;
import net.minecraft.init.Blocks;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.server.MinecraftServer;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.Rotation;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import net.minecraft.world.gen.structure.StructureBoundingBox;
import net.minecraft.world.gen.structure.StructureComponent;
import net.minecraft.world.gen.structure.template.PlacementSettings;
import net.minecraft.world.gen.structure.template.Template;
import net.minecraft.world.gen.structure.template.TemplateManager;

import javax.annotation.Nullable;
import java.util.HashSet;
import java.util.Map;
import java.util.Random;
import java.util.Set;

public class ComponentCrashedAlienShipPieces extends StructureComponent
{
    private static final ResourceLocation ALIEN_SHIP_BRIGDE = new ResourceLocation("moreplanets:crashed_alien_ship/bridge");
    private static final ResourceLocation ALIEN_SHIP_STORAGE = new ResourceLocation("moreplanets:crashed_alien_ship/storage");
    private static final ResourceLocation ALIEN_SHIP_BOOSTER = new ResourceLocation("moreplanets:crashed_alien_ship/booster");
    // Position of the storage and booster next to the bridge, before the rotation
    private static final BlockPos STORAGE_OFFSET = new BlockPos(11, 0, -2);
    private static final BlockPos BOOSTER_OFFSET = new BlockPos(27, 0, -2);
    private int horizontalPos = -1;
    private int originX;
    private int originZ;
    // Null for a ship that was planned by an older version, its bounding box doesn't cover the whole ship
    @Nullable
    private Rotation rotation;

    public ComponentCrashedAlienShipPieces() {}

    public ComponentCrashedAlienShipPieces(World world, Random rand, int x, int z)
    {
        super(0);
        this.originX = x;
        this.originZ = z;
        this.rotation = CachedEnum.rotationValues[rand.nextInt(CachedEnum.rotationValues.length)];

        TemplateManager manager = world.getSaveHandler().getStructureTemplateManager();
        PlacementSettings settings = new PlacementSettings().setRotation(this.rotation);
        BlockPos pos = new BlockPos(x, 64, z);
        this.boundingBox = StructureBoundingBox.getNewBoundingBox();
        this.addPartToBox(manager.getTemplate(world.getMinecraftServer(), ALIEN_SHIP_BRIGDE), pos, settings);
        this.addPartToBox(manager.getTemplate(world.getMinecraftServer(), ALIEN_SHIP_STORAGE), pos.add(Template.transformedBlockPos(settings, STORAGE_OFFSET)), settings);
        this.addPartToBox(manager.getTemplate(world.getMinecraftServer(), ALIEN_SHIP_BOOSTER), pos.add(Template.transformedBlockPos(settings, BOOSTER_OFFSET)), settings);
    }

    @Override
    protected void writeStructureToNBT(NBTTagCompound nbt)
    {
        nbt.setInteger("HPos", this.horizontalPos);
        nbt.setInteger("OriginX", this.originX);
        nbt.setInteger("OriginZ", this.originZ);

        if (this.rotation != null)
        {
            nbt.setString("Rotation", this.rotation.name());
        }
    }

    @Override
    protected void readStructureFromNBT(NBTTagCompound nbt, TemplateManager manager)
    {
        this.horizontalPos = nbt.getInteger("HPos");

        if (nbt.hasKey("Rotation"))
        {
            this.originX = nbt.getInteger("OriginX");
            this.originZ = nbt.getInteger("OriginZ");
            this.rotation = Rotation.valueOf(nbt.getString("Rotation"));
        }
        else
        {
            this.originX = this.boundingBox.minX;
            this.originZ = this.boundingBox.minZ;
        }
    }

    /**
     * Called once for every chunk that the ship touches, only places the blocks inside the given box
     */
    @Override
    public boolean addComponentParts(World world, Random rand, StructureBoundingBox structureBoundingBox)
    {
        if (!this.offsetToAverageGroundLevel(world, structureBoundingBox, -4))
        {
            return false;
        }
        else
        {
            boolean wholeShip = this.rotation == null;
            Rotation rotation = wholeShip ? CachedEnum.rotationValues[rand.nextInt(CachedEnum.rotationValues.length)] : this.rotation;
            BlockPos pos = new BlockPos(this.originX, this.boundingBox.minY, this.originZ);
            MinecraftServer server = world.getMinecraftServer();
            TemplateManager manager = world.getSaveHandler().getStructureTemplateManager();
            PlacementSettings settings = new PlacementSettings().setRotation(rotation).setReplacedBlock(Blocks.STRUCTURE_VOID).setBoundingBox(wholeShip ? null : structureBoundingBox);
            settings.setIntegrity(0.8F);
            Template template = manager.getTemplate(server, ALIEN_SHIP_BRIGDE);
            Template template1 = manager.getTemplate(server, ALIEN_SHIP_STORAGE);
            Template template2 = manager.getTemplate(server, ALIEN_SHIP_BOOSTER);
            BlockPos storagePos = pos.add(Template.transformedBlockPos(settings, STORAGE_OFFSET));
            BlockPos boosterPos = pos.add(Template.transformedBlockPos(settings, BOOSTER_OFFSET));

            // A lamp and its wall can be placed with different chunks, a burned wall would drop the lamp as an item
            Set<BlockPos> lampWalls = new HashSet<>();
            this.addLampWalls(lampWalls, template1, storagePos, rotation);
            this.addLampWalls(lampWalls, template2, boosterPos, rotation);

            this.addBlocksToWorld(template, world, pos, settings, lampWalls);
            this.addBlocksToWorld(template1, world, storagePos, settings, lampWalls);
            this.addBlocksToWorld(template2, world, boosterPos, settings, lampWalls);

            ComponentCrashedAlienShipPieces.replaceDataBlocks1(world, rand, template, pos, settings);
            ComponentCrashedAlienShipPieces.replaceDataBlocks2(world, rand, rotation, template1, storagePos, settings);
            ComponentCrashedAlienShipPieces.replaceDataBlocks3(world, rand, rotation, template2, boosterPos, settings);
            return true;
        }
    }

    private static void replaceDataBlocks1(World world, Random rand, Template template, BlockPos pos, PlacementSettings settings)
    {
        Map<BlockPos, String> map = template.getDataBlocks(pos, settings);

        for (Map.Entry<BlockPos, String> entry : map.entrySet())
        {
            String dataName = entry.getValue();
            BlockPos dataPos = entry.getKey();

            if ("crashed_alien_probe".equals(dataName))
            {
                world.setBlockState(dataPos, MPBlocks.ALIEN_DEFENDER_BEACON.getDefaultState(), 3);
                TileEntity tile = world.getTileEntity(dataPos);
                TileEntity tileDown = world.getTileEntity(dataPos.down());

                if (tile instanceof TileEntityAlienDefenderBeacon)
                {
                    ((TileEntityAlienDefenderBeacon) tile).creativeSpawn = true;
                }
                if (tileDown instanceof TileEntityCrashedAlienProbe)
                {
                    ((TileEntityCrashedAlienProbe) tileDown).setLootTable(MPLootTables.CRASHED_ALIEN_PROBE, rand.nextLong());
                }
            }
            else if ("alien_chest".equals(dataName))
            {
                world.setBlockState(dataPos, Blocks.AIR.getDefaultState(), 3);
                TileEntity tileDown = world.getTileEntity(dataPos.down());

                if (tileDown instanceof TileEntityAlienChest)
                {
                    ((TileEntityAlienChest) tileDown).setLootTable(MPLootTables.CRASHED_ALIEN_SHIP, rand.nextLong());
                }
            }
        }
    }

    @SuppressWarnings("deprecation")
    private static void replaceDataBlocks2(World world, Random rand, Rotation rotation, Template template, BlockPos pos, PlacementSettings settings)
    {
        Map<BlockPos, String> map = template.getDataBlocks(pos, settings);

        for (Map.Entry<BlockPos, String> entry : map.entrySet())
        {
            String dataName = entry.getValue();
            BlockPos dataPos = entry.getKey();

            if ("airlock".equals(dataName))
            {
                world.setBlockState(dataPos, GCBlocks.airLockFrame.getStateFromMeta(1), 3);
                TileEntity tile = world.getTileEntity(dataPos);

                if (tile instanceof TileEntityAirLockController)
                {
                    ((TileEntityAirLockController) tile).playerDistanceSelection = 1;
                }
            }
            else if ("chest_or_crystals".equals(dataName))
            {
                if (rand.nextFloat() > 0.95F)
                {
                    world.setBlockState(dataPos, MPBlocks.ALIEN_CHEST.getDefaultState().withRotation(rotation), 3);
                    TileEntity tile = world.getTileEntity(dataPos);

                    if (tile instanceof TileEntityChestMP)
                    {
                        ((TileEntityChestMP) tile).setLootTable(MPLootTables.CRASHED_ALIEN_SHIP, rand.nextLong());
                    }
                }
                else if (rand.nextFloat() > 0.75F)
                {
                    world.setBlockState(dataPos, GCBlocks.fallenMeteor.getDefaultState(), 3);
                    TileEntity tile = world.getTileEntity(dataPos);

                    if (tile instanceof TileEntityFallenMeteor)
                    {
                        ((TileEntityFallenMeteor) tile).heatLevel = 0;
                    }
                }
                else
                {
                    world.setBlockState(dataPos, MPBlocks.INFECTED_PURLONITE_CRYSTAL.getDefaultState(), 3);
                }
            }
            else if ("arclamp_west".equals(dataName))
            {
                world.setBlockState(dataPos, GCBlocks.brightLamp.getDefaultState().withProperty(BlockBrightLamp.FACING, rotation.rotate(EnumFacing.WEST)), 3);
            }
            else if ("arclamp_east".equals(dataName))
            {
                world.setBlockState(dataPos, GCBlocks.brightLamp.getDefaultState().withProperty(BlockBrightLamp.FACING, rotation.rotate(EnumFacing.EAST)), 3);
            }
        }
    }

    private static void replaceDataBlocks3(World world, Random rand, Rotation rotation, Template template, BlockPos pos, PlacementSettings settings)
    {
        Map<BlockPos, String> map = template.getDataBlocks(pos, settings);

        for (Map.Entry<BlockPos, String> entry : map.entrySet())
        {
            String dataName = entry.getValue();
            BlockPos dataPos = entry.getKey();

            if ("screen_west".equals(dataName))
            {
                world.setBlockState(dataPos, GCBlocks.screen.getDefaultState().withProperty(BlockScreen.FACING, rotation.rotate(EnumFacing.WEST)), 3);
                TileEntity tile = world.getTileEntity(dataPos);

                if (tile instanceof TileEntityScreen)
                {
                    ((TileEntityScreen) tile).imageType = 2;
                }
            }
            else if ("energy_storage_west".equals(dataName))
            {
                world.setBlockState(dataPos, GCBlocks.machineTiered.getDefaultState().withProperty(BlockMachineTiered.TYPE, BlockMachineTiered.EnumTieredMachineType.STORAGE_CLUSTER).withProperty(BlockMachineBase.FACING, rotation.rotate(EnumFacing.WEST)), 3);
                TileEntity tile = world.getTileEntity(dataPos);

                if (tile instanceof TileEntityEnergyStorageModule)
                {
                    ((TileEntityEnergyStorageModule) tile).storage.setEnergyStored(100000f + rand.nextInt(500000));
                }
            }
            else if ("arclamp_west".equals(dataName))
            {
                world.setBlockState(dataPos, GCBlocks.brightLamp.getDefaultState().withProperty(BlockBrightLamp.FACING, rotation.rotate(EnumFacing.WEST)), 3);
            }
        }
    }

    private boolean offsetToAverageGroundLevel(World world, StructureBoundingBox bb, int yOffset)
    {
        if (this.horizontalPos >= 0)
        {
            return true;
        }
        else
        {
            int i = 0;
            int j = 0;
            BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos();

            for (int k = this.boundingBox.minZ; k <= this.boundingBox.maxZ; ++k)
            {
                for (int l = this.boundingBox.minX; l <= this.boundingBox.maxX; ++l)
                {
                    pos.setPos(l, 64, k);

                    if (bb.isVecInside(pos))
                    {
                        i += Math.max(world.getTopSolidOrLiquidBlock(pos).getY(), world.provider.getAverageGroundLevel());
                        ++j;
                    }
                }
            }

            if (j == 0)
            {
                return false;
            }
            else
            {
                this.horizontalPos = i / j;
                this.boundingBox.offset(0, this.horizontalPos - this.boundingBox.minY + yOffset, 0);
                return true;
            }
        }
    }

    private void addPartToBox(Template template, BlockPos pos, PlacementSettings settings)
    {
        BlockPos end = pos.add(Template.transformedBlockPos(settings, template.getSize().add(-1, -1, -1)));
        this.boundingBox.expandTo(new StructureBoundingBox(pos, end));
    }

    private void addLampWalls(Set<BlockPos> lampWalls, Template template, BlockPos pos, Rotation rotation)
    {
        for (Map.Entry<BlockPos, String> entry : template.getDataBlocks(pos, new PlacementSettings().setRotation(rotation)).entrySet())
        {
            if ("arclamp_west".equals(entry.getValue()))
            {
                lampWalls.add(entry.getKey().offset(rotation.rotate(EnumFacing.WEST)));
            }
            else if ("arclamp_east".equals(entry.getValue()))
            {
                lampWalls.add(entry.getKey().offset(rotation.rotate(EnumFacing.EAST)));
            }
        }
    }

    private void addBlocksToWorld(Template template, World world, BlockPos pos, PlacementSettings placement, Set<BlockPos> lampWalls)
    {
        template.addBlocksToWorld(world, pos, new ElectricFireBlockProcessor(pos, placement, lampWalls), placement, 2);
    }
}