package com.stevekung.moreplanets.client.renderer.sky;

import com.stevekung.lib.utils.ColorUtils;
import com.stevekung.lib.utils.client.GLConstants;
import com.stevekung.moreplanets.core.config.ConfigManagerMP;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.WorldClient;
import net.minecraft.client.renderer.*;
import net.minecraft.client.renderer.texture.TextureUtil;
import net.minecraft.client.renderer.vertex.DefaultVertexFormats;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import net.minecraftforge.client.IRenderHandler;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;
import org.lwjgl.opengl.GL11;

import java.nio.FloatBuffer;
import java.util.HashMap;
import java.util.Map;
import java.util.Random;

public abstract class SkyProviderBaseMP extends IRenderHandler
{
    private static final int[] STAR_COLORS = {
            0x9BB2FF, 0x9EB5FF, 0xA3B9FF, 0xAABFFF, 0xB2C5FF, 0xBBCCFF, 0xC4D2FF, 0xCCD8FF,
            0xD3DDFF, 0xDAE2FF, 0xDFE5FF, 0xE4E9FF, 0xE9ECFF, 0xEEEFFF, 0xF3F2FF, 0xF8F6FF,
            0xFEF9FF, 0xFFF9FB, 0xFFF7F5, 0xFFF5EF, 0xFFF3EA, 0xFFF1E5, 0xFFEFE0, 0xFFEDDB,
            0xFFEBD6, 0xFFE9D2, 0xFFE8CE, 0xFFE6CA, 0xFFE5C6, 0xFFE3C3, 0xFFE2BF, 0xFFE0BB,
            0xFFDFB8, 0xFFDDB4, 0xFFDBB0, 0xFFDAAD, 0xFFD8A9, 0xFFD6A5, 0xFFD5A1, 0xFFD29C,
            0xFFD096, 0xFFCC8F, 0xFFC885, 0xFFC178, 0xFFB765, 0xFFA94B, 0xFF9523
    };
    /**
     * The world provider is created again every time a player enters a dimension, so the display lists are shared instead of
     * building them again. The key contains everything that changes the stars.
     */
    private static final Map<String, Integer> STAR_LISTS = new HashMap<>();
    private static final FloatBuffer STAR_FADE_BUFFER = GLAllocation.createDirectFloatBuffer(4);
    private static int glSkyList = -1;
    private static int glSkyList2 = -1;
    private int starList = -1;
    private boolean coloredStar;
    private boolean fancyStar;
    protected float solarSize;
    protected boolean hasRain;

    public SkyProviderBaseMP()
    {
        this.updateStarList();

        if (glSkyList == -1)
        {
            SkyProviderBaseMP.createSkyLists();
        }
    }

    /**
     * Use other stars when the config was changed, they are only built the first time they are needed
     */
    private void updateStarList()
    {
        boolean coloredStar = ConfigManagerMP.moreplanets_general.useColoredStar;
        boolean fancyStar = ConfigManagerMP.moreplanets_general.useFancyStar;

        if (this.starList != -1 && this.coloredStar == coloredStar && this.fancyStar == fancyStar)
        {
            return;
        }
        this.coloredStar = coloredStar;
        this.fancyStar = fancyStar;
        // Colored stars look the same with and without fancy stars
        String type = coloredStar ? "colored" : fancyStar ? "fancy" : "plain";
        this.starList = STAR_LISTS.computeIfAbsent(this.getStarCount() + ":" + this.getStarSpreadMultiplier() + ":" + type, key -> SkyProviderBaseMP.createStarList(this.getStarCount(), this.getStarSpreadMultiplier(), coloredStar, fancyStar));
    }

    private static int createStarList(int starCount, double spreadMultiplier, boolean coloredStar, boolean fancyStar)
    {
        int list = GLAllocation.generateDisplayLists(1);
        GlStateManager.glNewList(list, 4864);
        SkyProviderBaseMP.buildStars(starCount, spreadMultiplier, coloredStar, fancyStar);
        GlStateManager.glEndList();
        return list;
    }

    private static void createSkyLists()
    {
        Tessellator tessellator = Tessellator.getInstance();
        BufferBuilder buffer = tessellator.getBuffer();
        glSkyList = GLAllocation.generateDisplayLists(2);
        glSkyList2 = glSkyList + 1;

        GlStateManager.glNewList(glSkyList, 4864);
        byte byte2 = 64;
        int i = 256 / byte2 + 2;
        float f = 16F;

        for (int j = -byte2 * i; j <= byte2 * i; j += byte2)
        {
            for (int l = -byte2 * i; l <= byte2 * i; l += byte2)
            {
                buffer.begin(GLConstants.QUADS, DefaultVertexFormats.POSITION);
                buffer.pos(j, f, l).endVertex();
                buffer.pos(j + byte2, f, l).endVertex();
                buffer.pos(j + byte2, f, l + byte2).endVertex();
                buffer.pos(j, f, l + byte2).endVertex();
                tessellator.draw();
            }
        }
        GlStateManager.glEndList();

        GlStateManager.glNewList(glSkyList2, 4864);
        f = -16F;
        buffer.begin(GLConstants.QUADS, DefaultVertexFormats.POSITION);

        for (int k = -byte2 * i; k <= byte2 * i; k += byte2)
        {
            for (int i1 = -byte2 * i; i1 <= byte2 * i; i1 += byte2)
            {
                buffer.pos(k + byte2, f, i1).endVertex();
                buffer.pos(k, f, i1).endVertex();
                buffer.pos(k, f, i1 + byte2).endVertex();
                buffer.pos(k + byte2, f, i1 + byte2).endVertex();
            }
        }
        tessellator.draw();
        GlStateManager.glEndList();
    }

    @Override
    @SideOnly(Side.CLIENT)
    public void render(float partialTicks, WorldClient world, Minecraft mc)
    {
        Tessellator tessellator = Tessellator.getInstance();
        BufferBuilder buffer = tessellator.getBuffer();
        Vec3d vec3 = world.getSkyColor(mc.getRenderViewEntity(), partialTicks);
        float red = (float) vec3.x;
        float green = (float) vec3.y;
        float blue = (float) vec3.z;

        GlStateManager.disableTexture2D();
        GlStateManager.disableRescaleNormal();
        RenderHelper.enableStandardItemLighting();
        GlStateManager.color(red, green, blue);
        GlStateManager.depthMask(false);
        GlStateManager.enableFog();
        GlStateManager.color(red, green, blue);
        GlStateManager.callList(glSkyList);
        GlStateManager.disableFog();
        GlStateManager.disableAlpha();
        GlStateManager.enableBlend();
        GlStateManager.tryBlendFuncSeparate(GlStateManager.SourceFactor.SRC_ALPHA, GlStateManager.DestFactor.ONE_MINUS_SRC_ALPHA, GlStateManager.SourceFactor.ONE, GlStateManager.DestFactor.ZERO);
        RenderHelper.disableStandardItemLighting();

        // sunset colors
        float[] sunsetColors = world.provider.calcSunriseSunsetColors(world.getCelestialAngle(partialTicks), partialTicks);

        if (sunsetColors != null)
        {
            GlStateManager.disableTexture2D();
            GlStateManager.shadeModel(7425);
            GlStateManager.pushMatrix();
            GlStateManager.rotate(90.0F, 1.0F, 0.0F, 0.0F);
            GlStateManager.rotate(MathHelper.sin(world.getCelestialAngle(partialTicks)) < 0.0F ? 180.0F : 0.0F, 0.0F, 0.0F, 1.0F);
            GlStateManager.rotate(90.0F, 0.0F, 0.0F, 1.0F);
            float sunRed = sunsetColors[0];
            float sunGreen = sunsetColors[1];
            float sunBlue = sunsetColors[2];
            float sunAlpha = sunsetColors[3];
            buffer.begin(GLConstants.TRIANGLE_FAN, DefaultVertexFormats.POSITION_COLOR);
            buffer.pos(0.0D, 100.0D, 0.0D).color(sunRed, sunGreen, sunBlue, sunAlpha).endVertex();

            for (int j2 = 0; j2 <= 16; ++j2)
            {
                float f21 = j2 * ((float) Math.PI * 2F) / 16.0F;
                float f12 = MathHelper.sin(f21);
                float f13 = MathHelper.cos(f21);
                buffer.pos(f12 * 120.0F, f13 * 120.0F, -f13 * 40.0F * sunAlpha).color(sunRed, sunGreen, sunBlue, 0.0F).endVertex();
            }
            tessellator.draw();
            GlStateManager.popMatrix();
            GlStateManager.shadeModel(7424);
        }

        GlStateManager.pushMatrix();

        float rainStrength = 0.0F;

        // rain strength
        if (this.hasRain)
        {
            rainStrength = 1.0F - world.getRainStrength(partialTicks);
            GlStateManager.color(1.0F, 1.0F, 1.0F, rainStrength);
        }

        // star brightness
        float starBrightness = this.hasRain ? world.getStarBrightness(partialTicks) * rainStrength : world.getStarBrightness(partialTicks);

        if (starBrightness > 0.0F)
        {
            this.updateStarList();
            GlStateManager.pushMatrix();
            GlStateManager.rotate(-90.0F, 0.0F, 1.0F, 0.0F);
            GlStateManager.rotate(world.getCelestialAngle(partialTicks) * 360.0F, 1.0F, 0.0F, 0.0F);
            GlStateManager.rotate(-19.0F, 0.0F, 1.0F, 0.0F);
            this.renderStars(starBrightness);
            this.drawStars(starBrightness);
            GlStateManager.popMatrix();
        }

        // sunset facing
        GlStateManager.rotate(-90.0F, 0.0F, 1.0F, 0.0F);

        // sky rotation
        GlStateManager.rotate(world.getCelestialAngle(partialTicks) * 360.0F, 1.0F, 0.0F, 0.0F);

        // render additional objects
        this.renderObjects(partialTicks, world, mc);

        GlStateManager.color(1.0F, 1.0F, 1.0F, 1.0F);
        GlStateManager.disableBlend();
        GlStateManager.enableAlpha();
        GlStateManager.enableFog();
        GlStateManager.popMatrix();
        GlStateManager.disableTexture2D();
        GlStateManager.color(0.0F, 0.0F, 0.0F);
        double playerHorizon = mc.player.getPositionEyes(partialTicks).y - world.getHorizon();

        if (playerHorizon < 0.0D)
        {
            GlStateManager.pushMatrix();
            GlStateManager.translate(0.0F, 12.0F, 0.0F);
            GlStateManager.callList(glSkyList2);
            GlStateManager.popMatrix();
            float f19 = -((float) (playerHorizon + 65.0D));
            buffer.begin(GLConstants.QUADS, DefaultVertexFormats.POSITION_COLOR);
            buffer.pos(-1.0D, f19, 1.0D).color(0, 0, 0, 255).endVertex();
            buffer.pos(1.0D, f19, 1.0D).color(0, 0, 0, 255).endVertex();
            buffer.pos(1.0D, -1.0D, 1.0D).color(0, 0, 0, 255).endVertex();
            buffer.pos(-1.0D, -1.0D, 1.0D).color(0, 0, 0, 255).endVertex();
            buffer.pos(-1.0D, -1.0D, -1.0D).color(0, 0, 0, 255).endVertex();
            buffer.pos(1.0D, -1.0D, -1.0D).color(0, 0, 0, 255).endVertex();
            buffer.pos(1.0D, f19, -1.0D).color(0, 0, 0, 255).endVertex();
            buffer.pos(-1.0D, f19, -1.0D).color(0, 0, 0, 255).endVertex();
            buffer.pos(1.0D, -1.0D, -1.0D).color(0, 0, 0, 255).endVertex();
            buffer.pos(1.0D, -1.0D, 1.0D).color(0, 0, 0, 255).endVertex();
            buffer.pos(1.0D, f19, 1.0D).color(0, 0, 0, 255).endVertex();
            buffer.pos(1.0D, f19, -1.0D).color(0, 0, 0, 255).endVertex();
            buffer.pos(-1.0D, f19, -1.0D).color(0, 0, 0, 255).endVertex();
            buffer.pos(-1.0D, f19, 1.0D).color(0, 0, 0, 255).endVertex();
            buffer.pos(-1.0D, -1.0D, 1.0D).color(0, 0, 0, 255).endVertex();
            buffer.pos(-1.0D, -1.0D, -1.0D).color(0, 0, 0, 255).endVertex();
            buffer.pos(-1.0D, -1.0D, -1.0D).color(0, 0, 0, 255).endVertex();
            buffer.pos(-1.0D, -1.0D, 1.0D).color(0, 0, 0, 255).endVertex();
            buffer.pos(1.0D, -1.0D, 1.0D).color(0, 0, 0, 255).endVertex();
            buffer.pos(1.0D, -1.0D, -1.0D).color(0, 0, 0, 255).endVertex();
            tessellator.draw();
        }

        GlStateManager.color(red, green, blue);//sky color
        GlStateManager.pushMatrix();
        GlStateManager.translate(0.0F, -((float) (playerHorizon - 16.0D)), 0.0F);
        GlStateManager.callList(glSkyList2);
        GlStateManager.popMatrix();
        GlStateManager.enableTexture2D();
        GlStateManager.depthMask(true);
        GlStateManager.enableRescaleNormal();
        GlStateManager.enableColorMaterial();
        GlStateManager.tryBlendFuncSeparate(GlStateManager.SourceFactor.SRC_ALPHA, GlStateManager.DestFactor.ONE_MINUS_SRC_ALPHA, GlStateManager.SourceFactor.ONE, GlStateManager.DestFactor.ZERO);
    }

    private void drawStars(float starBrightness)
    {
        float fade = MathHelper.clamp(starBrightness / this.getMaxStarBrightness(), 0.0F, 1.0F);

        if (!this.coloredStar && !this.fancyStar)
        {
            GlStateManager.callList(this.starList);
            return;
        }
        if (fade >= 1.0F)
        {
            GlStateManager.callList(this.starList);
        }
        else
        {
            // The color of each star replaces GlStateManager.color, so the alpha has to be multiplied by a constant instead.
            // The texture is never sampled, but one has to be bound to use the texture environment.
            GlStateManager.enableTexture2D();
            GlStateManager.bindTexture(TextureUtil.MISSING_TEXTURE.getGlTextureId());
            GL11.glPushAttrib(GL11.GL_TEXTURE_BIT);
            STAR_FADE_BUFFER.clear();
            STAR_FADE_BUFFER.put(1.0F).put(1.0F).put(1.0F).put(fade);
            STAR_FADE_BUFFER.flip();
            GlStateManager.glTexEnv(GL11.GL_TEXTURE_ENV, GL11.GL_TEXTURE_ENV_COLOR, STAR_FADE_BUFFER);
            GlStateManager.glTexEnvi(GL11.GL_TEXTURE_ENV, GL11.GL_TEXTURE_ENV_MODE, OpenGlHelper.GL_COMBINE);
            GlStateManager.glTexEnvi(GL11.GL_TEXTURE_ENV, OpenGlHelper.GL_COMBINE_RGB, GL11.GL_REPLACE);
            GlStateManager.glTexEnvi(GL11.GL_TEXTURE_ENV, OpenGlHelper.GL_SOURCE0_RGB, OpenGlHelper.GL_PRIMARY_COLOR);
            GlStateManager.glTexEnvi(GL11.GL_TEXTURE_ENV, OpenGlHelper.GL_OPERAND0_RGB, GL11.GL_SRC_COLOR);
            GlStateManager.glTexEnvi(GL11.GL_TEXTURE_ENV, OpenGlHelper.GL_COMBINE_ALPHA, GL11.GL_MODULATE);
            GlStateManager.glTexEnvi(GL11.GL_TEXTURE_ENV, OpenGlHelper.GL_SOURCE0_ALPHA, OpenGlHelper.GL_PRIMARY_COLOR);
            GlStateManager.glTexEnvi(GL11.GL_TEXTURE_ENV, OpenGlHelper.GL_OPERAND0_ALPHA, GL11.GL_SRC_ALPHA);
            GlStateManager.glTexEnvi(GL11.GL_TEXTURE_ENV, OpenGlHelper.GL_SOURCE1_ALPHA, OpenGlHelper.GL_CONSTANT);
            GlStateManager.glTexEnvi(GL11.GL_TEXTURE_ENV, OpenGlHelper.GL_OPERAND1_ALPHA, GL11.GL_SRC_ALPHA);
            GlStateManager.callList(this.starList);
            GlStateManager.popAttrib();
            GlStateManager.disableTexture2D();
        }
        // The color array changed the color without GlStateManager knowing about it
        GlStateManager.resetColor();
    }

    private static void buildStars(int starCount, double spreadMultiplier, boolean coloredStar, boolean fancyStar)
    {
        Tessellator tessellator = Tessellator.getInstance();
        BufferBuilder buffer = tessellator.getBuffer();
        Random rand = new Random(10842L);
        buffer.begin(GLConstants.QUADS, coloredStar || fancyStar ? DefaultVertexFormats.POSITION_COLOR : DefaultVertexFormats.POSITION);

        for (int i = 0; i < starCount; ++i)
        {
            double d0 = rand.nextFloat() * 2.0F - 1.0F;
            double d1 = rand.nextFloat() * 2.0F - 1.0F;
            double d2 = rand.nextFloat() * 2.0F - 1.0F;
            double d3 = 0.15F + rand.nextFloat() * 0.1F;
            double d4 = d0 * d0 + d1 * d1 + d2 * d2;

            if (d4 < 1.0D && d4 > 0.01D)
            {
                d4 = 1.0D / Math.sqrt(d4);
                d0 *= d4;
                d1 *= d4;
                d2 *= d4;
                double d5 = d0 * (rand.nextDouble() * spreadMultiplier + 100D);
                double d6 = d1 * (rand.nextDouble() * spreadMultiplier + 100D);
                double d7 = d2 * (rand.nextDouble() * spreadMultiplier + 100D);
                double d8 = Math.atan2(d0, d2);
                double d9 = Math.sin(d8);
                double d10 = Math.cos(d8);
                double d11 = Math.atan2(Math.sqrt(d0 * d0 + d2 * d2), d1);
                double d12 = Math.sin(d11);
                double d13 = Math.cos(d11);
                double d14 = rand.nextDouble() * Math.PI * 2.0D;
                double d15 = Math.sin(d14);
                double d16 = Math.cos(d14);

                for (int j = 0; j < 4; ++j)
                {
                    double d18 = ((j & 2) - 1) * d3;
                    double d19 = ((j + 1 & 2) - 1) * d3;
                    double d21 = d18 * d16 - d19 * d15;
                    double d22 = d19 * d16 + d18 * d15;
                    double d23 = d21 * d12 + 0.0D * d13;
                    double d24 = 0.0D * d12 - d21 * d13;
                    double d25 = d24 * d9 - d22 * d10;
                    double d26 = d22 * d9 + d24 * d10;

                    if (coloredStar)
                    {
                        int color = STAR_COLORS[rand.nextInt(STAR_COLORS.length)];
                        buffer.pos(d5 + d25, d6 + d23, d7 + d26).color(color >> 16 & 255, color >> 8 & 255, color & 255, rand.nextInt(255)).endVertex();
                    }
                    else if (fancyStar)
                    {
                        buffer.pos(d5 + d25, d6 + d23, d7 + d26).color(255, 255, 255, rand.nextInt(255)).endVertex();
                    }
                    else
                    {
                        buffer.pos(d5 + d25, d6 + d23, d7 + d26).endVertex();
                    }
                }
            }
        }
        tessellator.draw();
    }

    protected void renderSolar(ResourceLocation resource, float scale, boolean renderBlack, boolean renderConceal, float toDivide)
    {
        this.renderSolar(resource, scale, renderBlack, renderConceal, toDivide, 1.0F);
    }

    protected void renderSolar(ResourceLocation resource, float scale, boolean renderBlack, boolean renderConceal, float toDivide, float alpha)
    {
        Minecraft mc = Minecraft.getMinecraft();
        Tessellator tessellator = Tessellator.getInstance();
        BufferBuilder buffer = tessellator.getBuffer();
        GlStateManager.pushMatrix();

        if (renderBlack)
        {
            GlStateManager.blendFunc(GlStateManager.SourceFactor.SRC_ALPHA, GlStateManager.DestFactor.ONE_MINUS_SRC_ALPHA);
            GlStateManager.disableTexture2D();
            GlStateManager.color(0.0F, 0.0F, 0.0F, 1.0F);
            float blackScale = scale / toDivide;
            buffer.begin(GLConstants.QUADS, DefaultVertexFormats.POSITION);
            buffer.pos(-blackScale, 99.9D, -blackScale).endVertex();
            buffer.pos(blackScale, 99.9D, -blackScale).endVertex();
            buffer.pos(blackScale, 99.9D, blackScale).endVertex();
            buffer.pos(-blackScale, 99.9D, blackScale).endVertex();
            tessellator.draw();
            GlStateManager.enableTexture2D();
            GlStateManager.color(1.0F, 1.0F, 1.0F, 1.0F);
        }
        if (renderConceal)
        {
            float blackScale2 = scale / toDivide;// Some blanking to conceal the stars
            GlStateManager.disableTexture2D();
            GlStateManager.blendFunc(GlStateManager.SourceFactor.SRC_ALPHA, GlStateManager.DestFactor.ONE);
            GlStateManager.color(0.0F, 0.0F, 0.0F, 1.0F);
            buffer.begin(GLConstants.QUADS, DefaultVertexFormats.POSITION);
            buffer.pos(-blackScale2, 99.9D, -blackScale2).endVertex();
            buffer.pos(blackScale2, 99.9D, -blackScale2).endVertex();
            buffer.pos(blackScale2, 99.9D, blackScale2).endVertex();
            buffer.pos(-blackScale2, 99.9D, blackScale2).endVertex();
            tessellator.draw();
            GlStateManager.enableTexture2D();
        }

        // render solar
        mc.getTextureManager().bindTexture(resource);
        GlStateManager.color(1.0F, 1.0F, 1.0F, alpha);
        buffer.begin(GLConstants.QUADS, DefaultVertexFormats.POSITION_TEX);
        buffer.pos(-scale, 100.0D, -scale).tex(0.0D, 0.0D).endVertex();
        buffer.pos(scale, 100.0D, -scale).tex(1.0D, 0.0D).endVertex();
        buffer.pos(scale, 100.0D, scale).tex(1.0D, 1.0D).endVertex();
        buffer.pos(-scale, 100.0D, scale).tex(0.0D, 1.0D).endVertex();
        tessellator.draw();
        GlStateManager.disableBlend();
        GlStateManager.popMatrix();
    }

    protected void renderSolarAura(float smallAuraScale, float largeAuraScale, float starBrightness, ColorUtils.RGB rgb, float partialTicks)
    {
        Tessellator tessellator = Tessellator.getInstance();
        BufferBuilder buffer = tessellator.getBuffer();
        float red = rgb.floatRed();
        float green = rgb.floatGreen();
        float blue = rgb.floatBlue();
        float alpha = rgb.floatAlpha();
        starBrightness = 1.0F - starBrightness;
        GlStateManager.pushMatrix();
        GlStateManager.disableTexture2D();
        GlStateManager.shadeModel(7425);

        buffer.begin(GLConstants.TRIANGLE_FAN, DefaultVertexFormats.POSITION_COLOR);
        buffer.pos(0.0D, 100.0D, 0.0D).color(red * starBrightness, green * starBrightness, blue * starBrightness, alpha * 2 / starBrightness).endVertex();

        // Render small aura
        buffer.pos(-smallAuraScale, 100.0D, -smallAuraScale).color(red * starBrightness, green * starBrightness, blue * starBrightness, 0.0F).endVertex();
        buffer.pos(0, 100.0D, (double) -smallAuraScale * 1.5F).color(red * starBrightness, green * starBrightness, blue * starBrightness, 0.0F).endVertex();
        buffer.pos(smallAuraScale, 100.0D, -smallAuraScale).color(red * starBrightness, green * starBrightness, blue * starBrightness, 0.0F).endVertex();
        buffer.pos((double) smallAuraScale * 1.5F, 100.0D, 0).color(red * starBrightness, green * starBrightness, blue * starBrightness, 0.0F).endVertex();
        buffer.pos(smallAuraScale, 100.0D, smallAuraScale).color(red * starBrightness, green * starBrightness, blue * starBrightness, 0.0F).endVertex();
        buffer.pos(0, 100.0D, (double) smallAuraScale * 1.5F).color(red * starBrightness, green * starBrightness, blue * starBrightness, 0.0F).endVertex();
        buffer.pos(-smallAuraScale, 100.0D, smallAuraScale).color(red * starBrightness, green * starBrightness, blue * starBrightness, 0.0F).endVertex();
        buffer.pos((double) -smallAuraScale * 1.5F, 100.0D, 0).color(red * starBrightness, green * starBrightness, blue * starBrightness, 0.0F).endVertex();
        buffer.pos(-smallAuraScale, 100.0D, -smallAuraScale).color(red * starBrightness, green * starBrightness, blue * starBrightness, 0.0F).endVertex();

        tessellator.draw();
        buffer.begin(GLConstants.TRIANGLE_FAN, DefaultVertexFormats.POSITION_COLOR);
        buffer.pos(0.0D, 100.0D, 0.0D).color(red * starBrightness, green * starBrightness, blue * starBrightness, alpha * starBrightness).endVertex();

        // Render larger aura
        buffer.pos(-largeAuraScale, 100.0D, -largeAuraScale).color(red * starBrightness, green * starBrightness, blue * starBrightness, 0.0F).endVertex();
        buffer.pos(0, 100.0D, (double) -largeAuraScale * 1.5F).color(red * starBrightness, green * starBrightness, blue * starBrightness, 0.0F).endVertex();
        buffer.pos(largeAuraScale, 100.0D, -largeAuraScale).color(red * starBrightness, green * starBrightness, blue * starBrightness, 0.0F).endVertex();
        buffer.pos((double) largeAuraScale * 1.5F, 100.0D, 0).color(red * starBrightness, green * starBrightness, blue * starBrightness, 0.0F).endVertex();
        buffer.pos(largeAuraScale, 100.0D, largeAuraScale).color(red * starBrightness, green * starBrightness, blue * starBrightness, 0.0F).endVertex();
        buffer.pos(0, 100.0D, (double) largeAuraScale * 1.5F).color(red * starBrightness, green * starBrightness, blue * starBrightness, 0.0F).endVertex();
        buffer.pos(-largeAuraScale, 100.0D, largeAuraScale).color(red * starBrightness, green * starBrightness, blue * starBrightness, 0.0F).endVertex();
        buffer.pos((double) -largeAuraScale * 1.5F, 100.0D, 0).color(red * starBrightness, green * starBrightness, blue * starBrightness, 0.0F).endVertex();
        buffer.pos(-largeAuraScale, 100.0D, -largeAuraScale).color(red * starBrightness, green * starBrightness, blue * starBrightness, 0.0F).endVertex();
        tessellator.draw();
        GlStateManager.popMatrix();
        GlStateManager.shadeModel(7424);
        GlStateManager.enableTexture2D();
        GlStateManager.tryBlendFuncSeparate(GlStateManager.SourceFactor.SRC_ALPHA, GlStateManager.DestFactor.ONE, GlStateManager.SourceFactor.ONE, GlStateManager.DestFactor.ZERO);
    }

    protected void renderObject(float scale, float rot1, float rot2, boolean rotate, ResourceLocation resource, float partialTicks)
    {
        Minecraft mc = Minecraft.getMinecraft();
        Tessellator tessellator = Tessellator.getInstance();
        BufferBuilder buffer = tessellator.getBuffer();

        GlStateManager.pushMatrix();
        GlStateManager.rotate(rot1, 0.0F, 0.0F, 1.0F);
        GlStateManager.rotate(rot2, 1.0F, 0.0F, 0.0F);

        if (rotate)
        {
            GlStateManager.rotate(mc.world.getCelestialAngle(partialTicks) * 360.0F, 1.0F, 0.0F, 0.0F);
        }

        mc.getTextureManager().bindTexture(resource);
        GlStateManager.color(1.0F, 1.0F, 1.0F, 1.0F);
        buffer.begin(GLConstants.QUADS, DefaultVertexFormats.POSITION_TEX);
        buffer.pos(-scale, 100.0D, -scale).tex(0.0D, 0.0D).endVertex();
        buffer.pos(scale, 100.0D, -scale).tex(1.0D, 0.0D).endVertex();
        buffer.pos(scale, 100.0D, scale).tex(1.0D, 1.0D).endVertex();
        buffer.pos(-scale, 100.0D, scale).tex(0.0D, 1.0D).endVertex();
        tessellator.draw();
        GlStateManager.popMatrix();
    }

    protected void renderObject(float scale, float rot1, float rot2, boolean rotate, ResourceLocation resource, float partialTicks, float alpha)
    {
        Minecraft mc = Minecraft.getMinecraft();
        Tessellator tessellator = Tessellator.getInstance();
        BufferBuilder buffer = tessellator.getBuffer();

        GlStateManager.pushMatrix();
        GlStateManager.rotate(rot1, 0.0F, 0.0F, 1.0F);
        GlStateManager.rotate(rot2, 1.0F, 0.0F, 0.0F);

        if (rotate)
        {
            GlStateManager.rotate(mc.world.getCelestialAngle(partialTicks) * 360.0F, 1.0F, 0.0F, 0.0F);
        }

        mc.getTextureManager().bindTexture(resource);
        GlStateManager.enableBlend();
        GlStateManager.color(1.0F, 1.0F, 1.0F, alpha);
        buffer.begin(GLConstants.QUADS, DefaultVertexFormats.POSITION_TEX);
        buffer.pos(-scale, 100.0D, -scale).tex(0.0D, 0.0D).endVertex();
        buffer.pos(scale, 100.0D, -scale).tex(1.0D, 0.0D).endVertex();
        buffer.pos(scale, 100.0D, scale).tex(1.0D, 1.0D).endVertex();
        buffer.pos(-scale, 100.0D, scale).tex(0.0D, 1.0D).endVertex();
        tessellator.draw();
        GlStateManager.popMatrix();
    }

    protected boolean useDefaultStarBrightness()
    {
        return false;
    }

    protected abstract void renderObjects(float partialTicks, WorldClient world, Minecraft mc);

    protected abstract void renderStars(float starBrightness);

    protected abstract int getStarCount();

    protected abstract double getStarSpreadMultiplier();

    protected abstract float getStarBrightness();

    /**
     * The highest value the world provider of this planet returns for the star brightness, stars are fully visible there
     */
    protected abstract float getMaxStarBrightness();
}