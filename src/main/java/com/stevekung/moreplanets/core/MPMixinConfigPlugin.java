package com.stevekung.moreplanets.core;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.spongepowered.asm.mixin.extensibility.IMixinConfigPlugin;

public class MPMixinConfigPlugin implements IMixinConfigPlugin
{
    private static final Logger LOGGER = LogManager.getLogger();
    private static final boolean foundMagmaServer;

    static
    {
        foundMagmaServer = findAndDetectModClass("org.magmafoundation.magma.Magma", "Magma Server");
    }

    @Override
    public boolean shouldApplyMixin(String targetClassName, String mixinClassName)
    {
        if (mixinClassName.equals("com.stevekung.moreplanets.core.mixin.MixinEntity"))
        {
            return !foundMagmaServer;
        }
        else if (mixinClassName.equals("com.stevekung.moreplanets.core.mixin.magma.MixinEntity"))
        {
            return foundMagmaServer;
        }
        return true;
    }

    static boolean findAndDetectModClass(String classPath, String modName)
    {
        boolean found = Thread.currentThread().getContextClassLoader().getResourceAsStream(classPath.replace('.', '/') + ".class") != null;
        LOGGER.info(found ? modName + " detected!" : modName + " not detected!");
        return found;
    }
}