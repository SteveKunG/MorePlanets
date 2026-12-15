package com.stevekung.moreplanets.core;

import org.spongepowered.asm.mixin.Mixins;
import org.spongepowered.asm.mixin.connect.IMixinConnector;

import zone.rong.mixinbooter.service.ModDiscoverer;

public class MPMixinConnector implements IMixinConnector
{
    @Override
    public void connect()
    {
        Mixins.addConfiguration("mixins.stevekung_lib.json");
        Mixins.addConfiguration("mixins.moreplanets.json");
        Mixins.addConfiguration("mixins.moreplanets_gc.json");

        if (ModDiscoverer.isModPresent("galaxyspace"))
        {
            Mixins.addConfiguration("mixins.moreplanets_gs.json");
        }
    }
}