package com.stevekung.moreplanets.recipe;

import net.minecraft.item.ItemStack;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public class DarkEnergyRecipeData
{
    private final Map<Integer, ItemStack> input;
    private final ItemStack output;
    private final int timeMultiplier;
    private static final List<DarkEnergyRecipeData> RECIPES = new ArrayList<>();

    private DarkEnergyRecipeData(Map<Integer, ItemStack> input, ItemStack output, int timeMultiplier)
    {
        this.input = input;
        this.output = output;
        this.timeMultiplier = timeMultiplier;
    }

    public Map<Integer, ItemStack> getInput()
    {
        return this.input;
    }

    public ItemStack getOutput()
    {
        return this.output;
    }

    public int getTimeMultiplier()
    {
        return this.timeMultiplier;
    }

    public static void registerRecipe(Map<Integer, ItemStack> input, ItemStack output, int timeMultiplier)
    {
        DarkEnergyRecipeData.RECIPES.add(new DarkEnergyRecipeData(input, output, timeMultiplier));
    }

    public static List<DarkEnergyRecipeData> getRecipeList()
    {
        return DarkEnergyRecipeData.RECIPES;
    }
}