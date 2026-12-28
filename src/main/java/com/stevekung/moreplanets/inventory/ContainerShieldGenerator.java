package com.stevekung.moreplanets.inventory;

import com.stevekung.moreplanets.init.MPItems;
import com.stevekung.moreplanets.tileentity.TileEntityShieldGenerator;
import micdoodle8.mods.galacticraft.api.item.IItemElectric;
import micdoodle8.mods.galacticraft.core.energy.EnergyUtil;
import micdoodle8.mods.galacticraft.core.inventory.SlotSpecific;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.InventoryPlayer;
import net.minecraft.inventory.Container;
import net.minecraft.inventory.Slot;
import net.minecraft.item.ItemStack;

public class ContainerShieldGenerator extends Container
{
    private final TileEntityShieldGenerator tile;

    public ContainerShieldGenerator(InventoryPlayer inventory, TileEntityShieldGenerator tile)
    {
        this(inventory, tile, 164, 189, 20);
    }

    protected ContainerShieldGenerator(InventoryPlayer inventory, TileEntityShieldGenerator tile, int batteryX, int upgradeX, int inventoryX)
    {
        this.tile = tile;
        this.addSlotToContainer(new SlotSpecific(tile, 0, batteryX, 78, IItemElectric.class));
        this.addSlotToContainer(new SlotShieldGeneratorUpgrade(tile, 1, upgradeX, 24, "damage"));
        this.addSlotToContainer(new SlotShieldGeneratorUpgrade(tile, 2, upgradeX, 42, "size"));
        this.addSlotToContainer(new SlotShieldGeneratorUpgrade(tile, 3, upgradeX, 60, "capacity"));
        int row;
        int column;

        for (row = 0; row < 3; ++row)
        {
            for (column = 0; column < 9; ++column)
            {
                this.addSlotToContainer(new Slot(inventory, column + row * 9 + 9, inventoryX + column * 18, 136 + row * 18));
            }
        }
        for (row = 0; row < 9; ++row)
        {
            this.addSlotToContainer(new Slot(inventory, row, inventoryX + row * 18, 194));
        }
    }

    @Override
    public boolean canInteractWith(EntityPlayer player)
    {
        return this.tile.isUsableByPlayer(player);
    }

    @Override
    public ItemStack transferStackInSlot(EntityPlayer player, int index)
    {
        ItemStack itemStack = ItemStack.EMPTY;
        Slot slot = this.inventorySlots.get(index);
        int invSize = this.inventorySlots.size();

        if (slot != null && slot.getHasStack())
        {
            ItemStack slotStack = slot.getStack();
            itemStack = slotStack.copy();

            if (index < invSize - 36)
            {
                if (!this.mergeItemStack(slotStack, invSize - 36, invSize, true))
                {
                    return ItemStack.EMPTY;
                }
            }
            else
            {
                if (EnergyUtil.isElectricItem(slotStack.getItem()))
                {
                    if (!this.mergeItemStack(slotStack, 0, 1, false))
                    {
                        return ItemStack.EMPTY;
                    }
                }
                else if (slotStack.getItem() == MPItems.SHIELD_DAMAGE_UPGRADE)
                {
                    if (!this.mergeItemStack(slotStack, 1, 2, false))
                    {
                        return ItemStack.EMPTY;
                    }
                }
                else if (slotStack.getItem() == MPItems.SHIELD_SIZE_UPGRADE)
                {
                    if (!this.mergeItemStack(slotStack, 2, 3, false))
                    {
                        return ItemStack.EMPTY;
                    }
                }
                else if (slotStack.getItem() == MPItems.SHIELD_CAPACITY_UPGRADE)
                {
                    if (!this.mergeItemStack(slotStack, 3, 4, false))
                    {
                        return ItemStack.EMPTY;
                    }
                }
                else if (index < invSize - 9)
                {
                    if (!this.mergeItemStack(slotStack, invSize - 9, invSize, false))
                    {
                        return ItemStack.EMPTY;
                    }
                }
                else if (!this.mergeItemStack(slotStack, invSize - 36, invSize - 9, false))
                {
                    return ItemStack.EMPTY;
                }
            }

            if (slotStack.isEmpty())
            {
                slot.putStack(ItemStack.EMPTY);
            }
            else
            {
                slot.onSlotChanged();
            }

            if (slotStack.getCount() == itemStack.getCount())
            {
                return ItemStack.EMPTY;
            }
            slot.onTake(player, slotStack);
        }
        return itemStack;
    }
}