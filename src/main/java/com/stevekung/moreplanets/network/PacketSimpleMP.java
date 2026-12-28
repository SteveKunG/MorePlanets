package com.stevekung.moreplanets.network;

import com.stevekung.lib.utils.ColorUtils;
import com.stevekung.lib.utils.JsonUtils;
import com.stevekung.lib.utils.LangUtils;
import com.stevekung.moreplanets.client.gui.GuiCelestialSelection;
import com.stevekung.moreplanets.client.gui.GuiShieldGenerator;
import com.stevekung.moreplanets.client.gui.GuiShieldGeneratorConfig;
import com.stevekung.moreplanets.core.event.ClientEventHandler;
import com.stevekung.moreplanets.core.event.WorldTickEventHandler;
import com.stevekung.moreplanets.init.MPSounds;
import com.stevekung.moreplanets.inventory.ContainerShieldGeneratorConfig;
import com.stevekung.moreplanets.tileentity.TileEntityBlackHoleStorage;
import com.stevekung.moreplanets.tileentity.TileEntityShieldGenerator;
import com.stevekung.moreplanets.utils.LoggerMP;
import com.stevekung.moreplanets.utils.SurvivalPlanetUtils;
import com.stevekung.moreplanets.utils.TeleportUtils;
import com.stevekung.moreplanets.utils.itemblocks.ItemRarity;
import io.netty.buffer.ByteBuf;
import micdoodle8.mods.galacticraft.core.GalacticraftCore;
import micdoodle8.mods.galacticraft.core.entities.player.GCPlayerStats;
import micdoodle8.mods.galacticraft.core.network.NetworkUtil;
import micdoodle8.mods.galacticraft.core.network.PacketBase;
import micdoodle8.mods.galacticraft.core.util.GCCoreUtil;
import micdoodle8.mods.galacticraft.core.util.PlayerUtil;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.text.TextComponentString;
import net.minecraft.util.text.TextComponentTranslation;
import net.minecraft.util.text.TextFormatting;
import net.minecraft.world.World;
import net.minecraft.world.WorldProvider;
import net.minecraftforge.fml.client.FMLClientHandler;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;

import javax.annotation.Nullable;
import java.io.IOException;
import java.util.Arrays;
import java.util.List;

public class PacketSimpleMP extends PacketBase
{
    private EnumSimplePacketMP type;
    private List<Object> data;

    public PacketSimpleMP() {}

    public PacketSimpleMP(EnumSimplePacketMP packetType, int dimID, Object... dataList)
    {
        super(dimID);
        List<Object> data = Arrays.asList(dataList);

        if (packetType.getDecodeClasses().length != data.size())
        {
            LoggerMP.warning("More Planets Simple Packet found data length different than packet type: {}", packetType.name());
        }
        this.type = packetType;
        this.data = data;
    }

    @Override
    public void encodeInto(ByteBuf buffer)
    {
        super.encodeInto(buffer);
        buffer.writeInt(this.type.ordinal());

        try
        {
            NetworkUtil.encodeData(buffer, this.data);
        }
        catch (IOException e)
        {
            e.printStackTrace();
        }
    }

    @Override
    public void decodeInto(ByteBuf buffer)
    {
        super.decodeInto(buffer);
        int id = buffer.readInt();

        if (id < 0 || id >= EnumSimplePacketMP.values.length)
        {
            LoggerMP.warning("Received More Planets packet with invalid id: {}", id);
            return;
        }

        EnumSimplePacketMP packetType = EnumSimplePacketMP.values[id];

        if (packetType.getDecodeClasses().length > 0)
        {
            try
            {
                this.data = NetworkUtil.decodeData(packetType.getDecodeClasses(), buffer);
            }
            catch (RuntimeException e)
            {
                LoggerMP.warning("Received malformed More Planets packet: {}", packetType.name());
                return;
            }
        }
        // The type is only set for a complete packet, handlers ignore the others
        this.type = packetType;
    }

    @Override
    @SideOnly(Side.CLIENT)
    public void handleClientSide(EntityPlayer player)
    {
        if (this.type == null)
        {
            return;
        }

        BlockPos pos;

        switch (this.type)
        {
            case C_REMOVE_GUIDE_POS:
                pos = (BlockPos) this.data.get(0);
                ClientEventHandler.RECEIVER_RENDER_POS.remove(pos);
                break;
            case C_RELOAD_RENDERER:
                FMLClientHandler.instance().getClient().renderGlobal.loadRenderers();
                break;
            case C_SWITCH_SHIELD_GENERATOR_GUI:
                pos = (BlockPos) this.data.get(0);
                boolean isConfig = (boolean) this.data.get(2);

                if (pos != null)
                {
                    TileEntity tile = player.world.getTileEntity(pos);

                    if (tile instanceof TileEntityShieldGenerator)
                    {
                        FMLClientHandler.instance().getClient().displayGuiScreen(isConfig ? new GuiShieldGeneratorConfig(player.inventory, (TileEntityShieldGenerator) tile) : new GuiShieldGenerator(player.inventory, (TileEntityShieldGenerator) tile));
                        player.openContainer.windowId = (Integer) this.data.get(1);
                    }
                }
                break;
            case C_REMOVE_GENERATOR_GUIDE_POS:
                pos = (BlockPos) this.data.get(0);
                ClientEventHandler.WASTE_RENDER_POS.remove(pos);
                break;
            case C_OPEN_SURVIVAL_PLANET_GUI:
                GuiCelestialSelection gui = new GuiCelestialSelection();
                FMLClientHandler.instance().getClient().displayGuiScreen(gui);
                break;
            case C_MESSAGE_SURVIVAL_PLANET:
                String name = (String) this.data.get(0);
                player.sendMessage(new TextComponentString(ColorUtils.stringToRGB(ItemRarity.ALIEN).toColoredFont() + "[More Planets] ").appendSibling(JsonUtils.create(LangUtils.translate("message.survival_planet_selected.1") + " " + TextFormatting.AQUA + LangUtils.translate(name) + TextFormatting.RESET + " " + LangUtils.translate("message.survival_planet_selected.2"))));
                break;
            case C_PLAY_CREATED_BLACK_HOLE_SOUND:
                player.playSound(MPSounds.BLACK_HOLE_CREATED, 5.0F, 0.8F);
                player.playSound(MPSounds.BLACK_HOLE_AMBIENT, 5.0F, 1.0F);
                break;
            default:
                break;
        }
    }

    @Override
    public void handleServerSide(EntityPlayer player)
    {
        if (this.type == null)
        {
            return;
        }

        EntityPlayerMP playerMP = PlayerUtil.getPlayerBaseServerFromPlayer(player, false);

        if (playerMP == null)
        {
            return;
        }

        try
        {
            this.processServerPacket(playerMP);
        }
        catch (RuntimeException e)
        {
            // This runs inside the world tick, an exception would stop the whole server
            LoggerMP.error("Failed to handle packet " + this.type.name() + " from " + playerMP.getName(), e);
        }
    }

    private void processServerPacket(EntityPlayerMP player)
    {
        TileEntity tile;
        String type;

        switch (this.type)
        {
            case S_BLACK_HOLE_STORAGE_OPTION:
                tile = PacketSimpleMP.getReachableTile(player, (BlockPos) this.data.get(0));
                type = (String) this.data.get(1);

                if (tile instanceof TileEntityBlackHoleStorage && player.getGameProfile().getId().toString().equals(((TileEntityBlackHoleStorage) tile).ownerUUID))
                {
                    TileEntityBlackHoleStorage storage = (TileEntityBlackHoleStorage) tile;

                    switch (type)
                    {
                        case "disable":
                            storage.disableBlackHole = !storage.disableBlackHole;
                            break;
                        case "collect_mode":
                            storage.modeInt++;
                            storage.modeInt %= 3;

                            switch (storage.modeInt)
                            {
                                case 0:
                                    storage.collectMode = "item";
                                    break;
                                case 1:
                                    storage.collectMode = "xp";
                                    break;
                                case 2:
                                    storage.collectMode = "item_and_xp";
                                    break;
                            }
                            break;
                        case "use_hopper":
                            storage.useHopper = !storage.useHopper;
                            break;
                    }
                }
                break;
            case S_SHIELD_VISIBLE:
                tile = PacketSimpleMP.getReachableTile(player, (BlockPos) this.data.get(0));

                if (tile instanceof TileEntityShieldGenerator)
                {
                    TileEntityShieldGenerator shield = (TileEntityShieldGenerator) tile;
                    shield.setBubbleVisible((boolean) this.data.get(1));
                }
                break;
            case S_ENABLE_SHIELD:
                tile = PacketSimpleMP.getReachableTile(player, (BlockPos) this.data.get(0));

                if (tile instanceof TileEntityShieldGenerator)
                {
                    TileEntityShieldGenerator shield = (TileEntityShieldGenerator) tile;
                    shield.enableShield = !shield.enableShield;
                }
                break;
            case S_ENABLE_SHIELD_DAMAGE:
                tile = PacketSimpleMP.getReachableTile(player, (BlockPos) this.data.get(0));

                if (tile instanceof TileEntityShieldGenerator)
                {
                    TileEntityShieldGenerator shield = (TileEntityShieldGenerator) tile;
                    shield.enableDamage = !shield.enableDamage;
                }
                break;
            case S_SHIELD_GENERATOR_OPTION:
                tile = PacketSimpleMP.getReachableTile(player, (BlockPos) this.data.get(0));
                int value = (int) this.data.get(1);
                type = (String) this.data.get(2);

                if (tile instanceof TileEntityShieldGenerator)
                {
                    TileEntityShieldGenerator shield = (TileEntityShieldGenerator) tile;

                    switch (type)
                    {
                        case "damage":
                            shield.shieldDamage = MathHelper.clamp(value, 0, Math.max(shield.maxShieldDamage, 0));
                            break;
                        case "size":
                            shield.maxShieldSize = MathHelper.clamp(value, 1, Math.max(shield.maxShieldSizeUpgrade, 1));
                            break;
                    }
                }
                break;
            case S_SWITCH_SHIELD_GENERATOR_GUI:
                tile = PacketSimpleMP.getReachableTile(player, (BlockPos) this.data.get(0));
                boolean isConfig = (boolean) this.data.get(1);

                if (tile instanceof TileEntityShieldGenerator)
                {
                    TileEntityShieldGenerator shield = (TileEntityShieldGenerator) tile;
                    PacketSimpleMP.openShieldGeneratorConfig(player, shield, isConfig);
                }
                break;
            case S_FAILED_UNLOCK_CHEST:
                GCPlayerStats stats = GCPlayerStats.get(player);

                if (stats.getChatCooldown() == 0)
                {
                    player.sendMessage(new TextComponentTranslation("gui.valid_key.message", this.data.get(0)));
                    stats.setChatCooldown(100);
                }
                break;
            case S_START_SURVIVAL_PLANET:
                if (WorldTickEventHandler.survivalPlanetData != null && !WorldTickEventHandler.survivalPlanetData.hasSurvivalPlanetData && PacketSimpleMP.canChangeSurvivalPlanet(player))
                {
                    String celestialName = (String) this.data.get(0);
                    WorldProvider provider = SurvivalPlanetUtils.getSurvivalPlanetProvider(celestialName);

                    if (provider == null || !SurvivalPlanetUtils.isSelectable(provider.getDimension()))
                    {
                        LoggerMP.warning("{} tried to start on invalid survival planet: {}", player.getName(), celestialName);
                        return;
                    }

                    LoggerMP.info("Start survival planet at: {}, Dimension: {}", celestialName, provider.getDimension());
                    WorldTickEventHandler.survivalPlanetData.hasSurvivalPlanetData = true;
                    WorldTickEventHandler.survivalPlanetData.survivalPlanetName = celestialName;
                    WorldTickEventHandler.survivalPlanetData.setDirty(true);
                    TeleportUtils.teleportPlayerToPlanet(player, player.getServer(), player.dimension, provider.getDimension());
                }
                break;
            case S_SAVE_DISABLE_MESSAGE:
                if (WorldTickEventHandler.survivalPlanetData != null && !WorldTickEventHandler.survivalPlanetData.disableMessage && PacketSimpleMP.canChangeSurvivalPlanet(player))
                {
                    WorldTickEventHandler.survivalPlanetData.disableMessage = true;
                    WorldTickEventHandler.survivalPlanetData.setDirty(true);
                }
                break;
            default:
                break;
        }
    }

    public enum EnumSimplePacketMP
    {
        // SERVER
        S_BLACK_HOLE_STORAGE_OPTION(BlockPos.class, String.class),
        S_SHIELD_VISIBLE(BlockPos.class, Boolean.class),
        S_ENABLE_SHIELD(BlockPos.class),
        S_ENABLE_SHIELD_DAMAGE(BlockPos.class),
        S_SHIELD_GENERATOR_OPTION(BlockPos.class, Integer.class, String.class),
        S_SWITCH_SHIELD_GENERATOR_GUI(BlockPos.class, Boolean.class),
        S_FAILED_UNLOCK_CHEST(String.class),
        S_START_SURVIVAL_PLANET(String.class),
        S_SAVE_DISABLE_MESSAGE(),

        // CLIENT
        C_REMOVE_GUIDE_POS(BlockPos.class),
        C_RELOAD_RENDERER(),
        C_SWITCH_SHIELD_GENERATOR_GUI(BlockPos.class, Integer.class, Boolean.class),
        C_REMOVE_GENERATOR_GUIDE_POS(BlockPos.class),
        C_OPEN_SURVIVAL_PLANET_GUI(),
        C_MESSAGE_SURVIVAL_PLANET(String.class),
        C_PLAY_CREATED_BLACK_HOLE_SOUND(),
        ;

        private final Class<?>[] decodeAs;
        public static final EnumSimplePacketMP[] values = EnumSimplePacketMP.values();

        EnumSimplePacketMP(Class<?>... decodeAs)
        {
            this.decodeAs = decodeAs;
        }

        public Class<?>[] getDecodeClasses()
        {
            return this.decodeAs;
        }
    }

    public static void sendToAllAround(PacketSimpleMP packet, World world, int dimID, BlockPos pos, double radius)
    {
        double x = pos.getX() + 0.5D;
        double y = pos.getY() + 0.5D;
        double z = pos.getZ() + 0.5D;
        double r2 = radius * radius;

        for (EntityPlayer player : world.playerEntities)
        {
            if (player instanceof EntityPlayerMP)
            {
                EntityPlayerMP playerMP = (EntityPlayerMP) player;

                if (playerMP.dimension == dimID)
                {
                    double dx = x - playerMP.posX;
                    double dy = y - playerMP.posY;
                    double dz = z - playerMP.posZ;

                    if (dx * dx + dy * dy + dz * dz < r2)
                    {
                        GalacticraftCore.packetPipeline.sendTo(packet, playerMP);
                    }
                }
            }
        }
    }

    /**
     * The position is sent by the client, never load chunks for it or allow blocks the player can't reach
     */
    @Nullable
    private static TileEntity getReachableTile(EntityPlayerMP player, BlockPos pos)
    {
        if (player.isSpectator() || player.getDistanceSqToCenter(pos) > 64.0D || !player.world.isBlockLoaded(pos))
        {
            return null;
        }
        return player.world.getTileEntity(pos);
    }

    /**
     * The survival planet is shared by the whole world, only the world owner or an operator can change it
     */
    private static boolean canChangeSurvivalPlanet(EntityPlayerMP player)
    {
        return player.getName().equals(player.server.getServerOwner()) || player.canUseCommand(2, "mpcelestial");
    }

    private static void openShieldGeneratorConfig(EntityPlayerMP player, TileEntityShieldGenerator tile, boolean isConfig)
    {
        player.getNextWindowId();
        player.closeContainer();
        int windowId = player.currentWindowId;
        GalacticraftCore.packetPipeline.sendTo(new PacketSimpleMP(EnumSimplePacketMP.C_SWITCH_SHIELD_GENERATOR_GUI, GCCoreUtil.getDimensionID(player.world), tile.getPos(), windowId, isConfig), player);
        player.openContainer = new ContainerShieldGeneratorConfig(player.inventory, tile);
        player.openContainer.windowId = windowId;
        player.openContainer.addListener(player);
    }
}