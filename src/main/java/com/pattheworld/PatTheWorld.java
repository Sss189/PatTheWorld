package com.pattheworld;

import com.pattheworld.config.ModConfig;
import net.minecraft.entity.CommandForceDrop;
import net.minecraft.entity.EntityLivingBase;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.event.FMLInitializationEvent;
import net.minecraftforge.fml.common.event.FMLPostInitializationEvent;
import net.minecraftforge.fml.common.event.FMLPreInitializationEvent;
import net.minecraftforge.fml.common.event.FMLServerStartingEvent;
import com.pattheworld.network.PacketHandler;
import net.minecraftforge.fml.common.Loader;

import java.io.File;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

@Mod(modid = PatTheWorld.MODID, name = PatTheWorld.NAME, version = PatTheWorld.VERSION, guiFactory = "com.pattheworld.config.ModGuiFactory")
public class PatTheWorld {

    public static final String MODID = "pattheworld";
    public static final String NAME = "Pat The World";
    public static final String VERSION = "1.0";

    @Mod.Instance(MODID)
    public static PatTheWorld INSTANCE;

    private static final Map<UUID, PatEntity> activePatAnimations = new ConcurrentHashMap<>();
    private static final Map<UUID, String> entityPattingItem = new ConcurrentHashMap<>();

    public static Map<UUID, PatEntity> getActivePatAnimations() {
        return activePatAnimations;
    }

    public static void activatePatAnimation(EntityLivingBase entity, String itemIdentifier) {
        PatEntity patEntity = activePatAnimations.computeIfAbsent(entity.getUniqueID(), uuid -> new PatEntity(entity));
        patEntity.resetAnimation();
        entityPattingItem.put(entity.getUniqueID(), itemIdentifier);
    }

    public static void deactivatePatAnimation(EntityLivingBase entity) {
        if (activePatAnimations.remove(entity.getUniqueID()) != null) {
            entityPattingItem.remove(entity.getUniqueID());
        }
    }

    public static String getPattingItemIdentifier(UUID entityUUID) {
        return entityPattingItem.get(entityUUID);
    }

    @Mod.EventHandler
    public void preInit(FMLPreInitializationEvent event) {
        ModConfig.loadConfig();
        PacketHandler.registerMessages();


        File modConfigDir = new File(event.getModConfigurationDirectory(), MODID);
        if (!modConfigDir.exists()) {
            modConfigDir.mkdirs();
        }

        File texturesDir = new File(modConfigDir, "textures");
        if (!texturesDir.exists()) {
            texturesDir.mkdirs();
        }

        File patTexturesDir = new File(texturesDir, "pat");
        if (!patTexturesDir.exists()) {
            patTexturesDir.mkdirs();
        }
    }
    @Mod.EventHandler
    public void serverStarting(FMLServerStartingEvent event) {
        // 使用 event 对象提供的 registerServerCommand 方法
        event.registerServerCommand(new CommandForceDrop());


    }
    @Mod.EventHandler
    public void init(FMLInitializationEvent event) {
    }


}
