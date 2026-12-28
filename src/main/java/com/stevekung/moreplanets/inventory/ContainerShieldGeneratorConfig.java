package com.stevekung.moreplanets.inventory;

import com.stevekung.moreplanets.tileentity.TileEntityShieldGenerator;
import net.minecraft.entity.player.InventoryPlayer;

/**
 * Same slots as the main screen of the shield generator, only at another position
 */
public class ContainerShieldGeneratorConfig extends ContainerShieldGenerator
{
    public ContainerShieldGeneratorConfig(InventoryPlayer inventory, TileEntityShieldGenerator tile)
    {
        super(inventory, tile, 152, 152, 8);
    }
}