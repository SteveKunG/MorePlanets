package com.stevekung.moreplanets.client.renderer.ccl;

import codechicken.lib.render.CCModelState;
import codechicken.lib.util.TransformUtils;
import com.stevekung.moreplanets.planets.nibiru.client.renderer.tileentity.TileEntityNuclearWasteTankRenderer;
import net.minecraft.client.renderer.block.model.ItemCameraTransforms;
import net.minecraft.client.renderer.block.model.ItemCameraTransforms.TransformType;
import net.minecraft.item.ItemStack;
import net.minecraftforge.common.model.TRSRTransformation;

import java.util.HashMap;
import java.util.Map;

public class CCLNuclearWasteTank extends CCLRenderBase
{
    @Override
    public void renderItem(ItemStack itemStack, ItemCameraTransforms.TransformType type)
    {
        boolean hasRod = true;
        boolean createRod = false;
        int amount = 0;

        if (itemStack.hasTagCompound() && itemStack.getTagCompound().hasKey("HasRod"))
        {
            hasRod = itemStack.getTagCompound().getBoolean("HasRod");
            createRod = itemStack.getTagCompound().getBoolean("CreateRod");
            amount = itemStack.getTagCompound().hasKey("FluidTank") ? itemStack.getTagCompound().getCompoundTag("FluidTank").getInteger("Amount") : 0;
        }
        TileEntityNuclearWasteTankRenderer.INSTANCE.render(hasRod, createRod, amount);
    }

    @Override
    protected CCModelState getCustomTransforms()
    {
        Map<TransformType, TRSRTransformation> map = new HashMap<>();
        TRSRTransformation thirdPerson = TransformUtils.create(0, 2.5F, 0, 75, 45, 0, 0.375F);
        map.put(TransformType.GUI, TransformUtils.create(0, -4, 0, 30, 225, 0, 0.3F));
        map.put(TransformType.GROUND, TransformUtils.create(0, 3, 0, 0, 0, 0, 0.25F));
        map.put(TransformType.FIXED, TransformUtils.create(0, 0, 0, 0, 0, 0, 0.5F));
        map.put(TransformType.THIRD_PERSON_RIGHT_HAND, thirdPerson);
        map.put(TransformType.THIRD_PERSON_LEFT_HAND, thirdPerson);
        map.put(TransformType.FIRST_PERSON_RIGHT_HAND, TransformUtils.create(0, 0, 0, 0, 45, 0, 0.4F));
        map.put(TransformType.FIRST_PERSON_LEFT_HAND, TransformUtils.create(0, 0, 0, 0, 225, 0, 0.4F));
        return new CCModelState(map);
    }
}