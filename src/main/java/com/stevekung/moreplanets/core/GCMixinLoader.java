package com.stevekung.moreplanets.core;

import java.util.List;

import com.google.common.collect.Lists;

import zone.rong.mixinbooter.ILateMixinLoader;

public class GCMixinLoader implements ILateMixinLoader
{
    @Override
    public List<String> getMixinConfigs()
    {
        return Lists.newArrayList("mixins.moreplanets_gc.json", "mixins.moreplanets_gs.json");
    }
}