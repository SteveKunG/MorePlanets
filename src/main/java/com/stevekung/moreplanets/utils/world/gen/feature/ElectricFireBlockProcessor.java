package com.stevekung.moreplanets.utils.world.gen.feature;

import com.stevekung.moreplanets.init.MPBlocks;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import net.minecraft.world.gen.structure.template.ITemplateProcessor;
import net.minecraft.world.gen.structure.template.PlacementSettings;
import net.minecraft.world.gen.structure.template.Template;

import javax.annotation.Nullable;
import java.util.Collections;
import java.util.Random;
import java.util.Set;

public class ElectricFireBlockProcessor implements ITemplateProcessor
{
    private final float chance;
    private final Random rand;
    private final Set<BlockPos> undamaged;

    public ElectricFireBlockProcessor(BlockPos pos, PlacementSettings settings)
    {
        this(pos, settings, Collections.emptySet());
    }

    /**
     * @param undamaged world positions that never turn into fire
     */
    public ElectricFireBlockProcessor(BlockPos pos, PlacementSettings settings, Set<BlockPos> undamaged)
    {
        this.undamaged = undamaged;
        this.chance = settings.getIntegrity();
        this.rand = settings.getRandom(pos);
    }

    @Override
    @Nullable
    public Template.BlockInfo processBlock(World world, BlockPos pos, Template.BlockInfo info)
    {
        if (this.undamaged.contains(pos))
        {
            return info;
        }
        return this.chance < 1.0F && this.rand.nextFloat() > this.chance ? new Template.BlockInfo(pos, MPBlocks.ELECTRICAL_FIRE.getDefaultState(), null) : this.chance < 0.8F && this.rand.nextFloat() > this.chance ? null : info;
    }
}