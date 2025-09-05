package net.minecraft.client.renderer.entity;



import com.pattheworld.PatEntity;

import com.pattheworld.PatTheWorld;

import com.pattheworld.config.ModConfig;

import net.minecraft.client.Minecraft;

import net.minecraft.client.renderer.BufferBuilder;

import net.minecraft.client.renderer.GlStateManager;

import net.minecraft.client.renderer.Tessellator;

import net.minecraft.client.renderer.vertex.DefaultVertexFormats;

import net.minecraft.client.renderer.texture.DynamicTexture;

import net.minecraft.entity.EntityLivingBase;

import net.minecraft.item.ItemStack;

import net.minecraft.util.ResourceLocation;

import net.minecraftforge.client.event.RenderLivingEvent;

import net.minecraftforge.fml.common.Mod;

import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;

import org.lwjgl.opengl.GL11;



import javax.imageio.ImageIO;

import java.awt.image.BufferedImage;

import java.io.File;

import java.io.FileInputStream;

import java.io.IOException;

import java.util.HashMap;

import java.util.Map;

import java.util.UUID;



@Mod.EventBusSubscriber(modid = PatTheWorld.MODID, value = net.minecraftforge.fml.relauncher.Side.CLIENT)
public class ClientRenderEventHandler {

    private static final float DEFAULT_FRAME_WIDTH = 112.0F;
    private static final float DEFAULT_FRAME_HEIGHT = 112.0F;
    private static final int ANIMATION_FRAMES = 5;

    private static final Map<String, ResourceLocation> customPatTextures = new HashMap<>();
    private static final Map<String, int[]> customPatTextureDimensions = new HashMap<>();
    private static final Map<String, Boolean> textureLoadAttempted = new HashMap<>();

    @SubscribeEvent
    public static void onRenderLivingPre(RenderLivingEvent.Pre<EntityLivingBase> event) {
        EntityLivingBase targetEntity = event.getEntity();
        UUID targetUUID = targetEntity.getUniqueID();

        Map<UUID, PatEntity> activeAnimations = PatTheWorld.getActivePatAnimations();
        PatEntity patEntity = activeAnimations.get(targetUUID);

        if (patEntity != null) {
            event.setCanceled(true);

            GlStateManager.pushMatrix();

            RenderLivingBase<EntityLivingBase> renderer = event.getRenderer();
            float partialTicks = event.getPartialRenderTick();
            double x = event.getX();
            double y = event.getY();
            double z = event.getZ();

            GlStateManager.disableCull();

            renderer.mainModel.swingProgress = renderer.getSwingProgress(targetEntity, partialTicks);
            renderer.mainModel.isRiding = targetEntity.isRiding() && (targetEntity.getRidingEntity() != null && targetEntity.getRidingEntity().shouldRiderSit());
            renderer.mainModel.isChild = targetEntity.isChild();

            try {
                float renderYawOffset = renderer.interpolateRotation(targetEntity.prevRenderYawOffset, targetEntity.renderYawOffset, partialTicks);
                float rotationYawHead = renderer.interpolateRotation(targetEntity.prevRotationYawHead, targetEntity.rotationYawHead, partialTicks);
                float rotationPitch = targetEntity.prevRotationPitch + (targetEntity.rotationPitch - targetEntity.prevRotationPitch) * partialTicks;

                renderer.renderLivingAt(targetEntity, x, y, z);
                float rotationFloat = renderer.handleRotationFloat(targetEntity, partialTicks);

                GlStateManager.pushMatrix();

                renderer.applyRotations(targetEntity, rotationFloat, renderYawOffset, partialTicks);

                float squashScale = patEntity.getSquashScaleY(event.getPartialRenderTick());
                GlStateManager.scale(1.0F, squashScale, 1.0F);

                float limbSwingAmount = targetEntity.prevLimbSwingAmount + (targetEntity.limbSwingAmount - targetEntity.limbSwingAmount) * partialTicks;
                float limbSwing = targetEntity.limbSwing - targetEntity.limbSwingAmount * (1.0F - partialTicks);
                if (targetEntity.isChild()) limbSwing *= 3.0F;

                float scaleFactor = renderer.prepareScale(targetEntity, partialTicks);

                GlStateManager.enableAlpha();
                renderer.mainModel.setLivingAnimations(targetEntity, limbSwing, limbSwingAmount, partialTicks);
                renderer.mainModel.setRotationAngles(limbSwing, limbSwingAmount, rotationFloat, rotationYawHead - renderYawOffset, rotationPitch, scaleFactor, targetEntity);

                boolean flag = renderer.setDoRenderBrightness(targetEntity, partialTicks);
                renderer.renderModel(targetEntity, limbSwing, limbSwingAmount, rotationFloat, rotationYawHead - renderYawOffset, rotationPitch,scaleFactor);
                if (flag) renderer.unsetBrightness();
                GlStateManager.depthMask(true);

                renderer.renderLayers(targetEntity, limbSwing, limbSwingAmount, partialTicks, rotationFloat, rotationYawHead - renderYawOffset, rotationPitch, scaleFactor);

                GlStateManager.popMatrix();

                GlStateManager.pushMatrix();

                GlStateManager.enableBlend();
                GlStateManager.blendFunc(GlStateManager.SourceFactor.SRC_ALPHA, GlStateManager.DestFactor.ONE_MINUS_SRC_ALPHA);
                GlStateManager.disableLighting();
                GlStateManager.enableTexture2D();
                GlStateManager.enableAlpha();
                GlStateManager.alphaFunc(GL11.GL_GREATER, 0.1F);
                GL11.glDepthFunc(GL11.GL_ALWAYS);

                GlStateManager.translate(0.0D, targetEntity.height + 0.3D, 0.0D);
                GlStateManager.rotate(-Minecraft.getMinecraft().getRenderManager().playerViewY, 0.0F, 1.0F, 0.0F);
                GlStateManager.rotate((float) (Minecraft.getMinecraft().gameSettings.thirdPersonView == 2 ? -1 : 1) * Minecraft.getMinecraft().getRenderManager().playerViewX, 1.0F, 0.0F, 0.0F);

                float handTextureConfigScale = 1.0F;
                String itemIdentifier = PatTheWorld.getPattingItemIdentifier(targetEntity.getUniqueID());

                ResourceLocation currentHandTexture = getCustomPatTexture(itemIdentifier);
                int[] textureDims = customPatTextureDimensions.get(itemIdentifier);

                if (currentHandTexture == null) {
                    currentHandTexture = new ResourceLocation(PatTheWorld.MODID, "textures/entity/hand.png");
                    if (!customPatTextureDimensions.containsKey("default_hand_texture")) {
                        try (FileInputStream fis = new FileInputStream(new File(Minecraft.getMinecraft().mcDataDir, "assets/" + PatTheWorld.MODID + "/textures/entity/hand.png"))) {
                            BufferedImage defaultImage = ImageIO.read(fis);
                            if (defaultImage != null) {
                                textureDims = new int[]{defaultImage.getWidth(), defaultImage.getHeight()};
                                customPatTextureDimensions.put("default_hand_texture", textureDims);
                            } else {
                                textureDims = new int[]{(int)(DEFAULT_FRAME_WIDTH * ANIMATION_FRAMES), (int)DEFAULT_FRAME_HEIGHT};
                            }
                        } catch (IOException e) {
                            textureDims = new int[]{(int)(DEFAULT_FRAME_WIDTH * ANIMATION_FRAMES), (int)DEFAULT_FRAME_HEIGHT};
                        }
                    } else {
                        textureDims = customPatTextureDimensions.get("default_hand_texture");
                    }
                }

                float sheetWidth = (textureDims != null && textureDims.length == 2) ? (float)textureDims[0] : (DEFAULT_FRAME_WIDTH * ANIMATION_FRAMES);
                float sheetHeight = (textureDims != null && textureDims.length == 2) ? (float)textureDims[1] : DEFAULT_FRAME_HEIGHT;
                float frameWidth = sheetWidth / (float)ANIMATION_FRAMES;
                float frameHeight = sheetHeight;

                float handScaleFactor = targetEntity.width * handTextureConfigScale;
                GlStateManager.scale(handScaleFactor, handScaleFactor, handScaleFactor);

                Minecraft.getMinecraft().renderEngine.bindTexture(currentHandTexture);
                GlStateManager.color(1.0F, 1.0F, 1.0F, 1.0F);

                float totalProgressMillis = patEntity.getProgress(event.getPartialRenderTick());
                int currentFrame = (int) (totalProgressMillis / PatEntity.ANIMATION_SPEED_MS_PER_FRAME) % ANIMATION_FRAMES;
                currentFrame = Math.max(0, Math.min(currentFrame, ANIMATION_FRAMES - 1));

                float uMin = (float) currentFrame * frameWidth / sheetWidth;
                float uMax = ((float) currentFrame + 1) * frameWidth / sheetWidth;
                float vMin = 0.0F;
                float vMax = frameHeight / sheetHeight;

                float halfSize = 0.5F;

                Tessellator tessellator = Tessellator.getInstance();
                BufferBuilder bufferbuilder = tessellator.getBuffer();

                bufferbuilder.begin(GL11.GL_QUADS, DefaultVertexFormats.POSITION_TEX);
                bufferbuilder.pos(-halfSize, -halfSize, 0.0D).tex(uMin, vMax).endVertex();
                bufferbuilder.pos(-halfSize, halfSize, 0.0D).tex(uMin, vMin).endVertex();
                bufferbuilder.pos(halfSize, halfSize, 0.0D).tex(uMax, vMin).endVertex();
                bufferbuilder.pos(halfSize, -halfSize, 0.0D).tex(uMax, vMax).endVertex();
                tessellator.draw();

                GL11.glDepthFunc(GL11.GL_LEQUAL);
                GlStateManager.enableLighting();
                GlStateManager.disableAlpha();
                GlStateManager.disableBlend();
                GlStateManager.popMatrix();

            } catch (Exception exception) {
                exception.printStackTrace();
            }

            GlStateManager.enableCull();
            GlStateManager.popMatrix();
        }
    }

    private static ResourceLocation getCustomPatTexture(String itemIdentifier) {
        if (textureLoadAttempted.containsKey(itemIdentifier)) {
            return customPatTextures.get(itemIdentifier);
        }

        String normalizedIdentifier = itemIdentifier.replace(":", "__");

        File configDir = new File(Minecraft.getMinecraft().mcDataDir, "config");
        File modConfigDir = new File(configDir, PatTheWorld.MODID);
        File customTexturesDir = new File(modConfigDir, "textures/pat");
        File textureFile = new File(customTexturesDir, normalizedIdentifier + ".png");

        if (textureFile.exists() && textureFile.isFile()) {
            try (FileInputStream fis = new FileInputStream(textureFile)) {
                BufferedImage image = ImageIO.read(fis);
                if (image != null) {
                    DynamicTexture dynamicTexture = new DynamicTexture(image);
                    ResourceLocation resourceLocation = Minecraft.getMinecraft().getTextureManager().getDynamicTextureLocation(
                            "pattheworld_custom_pat_" + normalizedIdentifier, dynamicTexture);

                    customPatTextures.put(itemIdentifier, resourceLocation);
                    customPatTextureDimensions.put(itemIdentifier, new int[]{image.getWidth(), image.getHeight()});
                    textureLoadAttempted.put(itemIdentifier, true);
                    return resourceLocation;
                }
            } catch (IOException e) {
                // Error handling removed for brevity
            }
        }

        textureLoadAttempted.put(itemIdentifier, false);
        return null;
    }
}
