package com.pattheworld.api;

import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraftforge.fml.common.eventhandler.Event;

/**
 * Fired on the server after a pat reward roll succeeds and its command list
 * has been executed. This is intentionally separate from {@link PatEvent},
 * which represents every successful pat before the reward roll.
 */
public class PatRewardEvent extends Event {
    private final EntityPlayer player;
    private final EntityLivingBase pattedEntity;
    private final String pattingItemIdentifier;

    public PatRewardEvent(EntityPlayer player, EntityLivingBase pattedEntity, String pattingItemIdentifier) {
        this.player = player;
        this.pattedEntity = pattedEntity;
        this.pattingItemIdentifier = pattingItemIdentifier;
    }

    public EntityPlayer getPlayer() {
        return player;
    }

    public EntityLivingBase getPattedEntity() {
        return pattedEntity;
    }

    public String getPattingItemIdentifier() {
        return pattingItemIdentifier;
    }
}
