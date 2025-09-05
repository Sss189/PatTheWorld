package com.pattheworld.api; // 建议使用专门的API包

import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraftforge.fml.common.eventhandler.Event;

/**
 * 当玩家成功拍打一个实体时触发。
 * 此事件在 MinecraftForge.EVENT_BUS 上触发。
 * 其他模组可以订阅此事件来响应拍打动作。
 *
 * 此事件默认不可取消。如果需要可取消的事件，请考虑创建一个单独的子类。
 */
public class PatEvent extends Event {
    private final EntityPlayer player;
    private final EntityLivingBase pattedEntity;
    private final String pattingItemIdentifier; // 拍打时使用的物品标识符，或 "default"

    public PatEvent(EntityPlayer player, EntityLivingBase pattedEntity, String pattingItemIdentifier) {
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