package com.craftix.hostile_humans.network.message;

import com.craftix.hostile_humans.HostileHumans;
import com.craftix.hostile_humans.entity.HumanCommand;
import com.craftix.hostile_humans.entity.HumanEntity;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.neoforged.neoforge.network.handling.IPayloadContext;

import java.util.UUID;

public record MessageCommandHuman(String humanMobEntityUUID, String command) implements CustomPacketPayload {

    public static final Type<MessageCommandHuman> TYPE = new Type<>(ResourceLocation.fromNamespaceAndPath(HostileHumans.MOD_ID, "command_human"));
    public static final StreamCodec<ByteBuf, MessageCommandHuman> STREAM_CODEC = StreamCodec.composite(
            ByteBufCodecs.STRING_UTF8, MessageCommandHuman::humanMobEntityUUID,
            ByteBufCodecs.STRING_UTF8, MessageCommandHuman::command,
            MessageCommandHuman::new);

    // Payload handlers run on the main thread by default
    public static void handle(MessageCommandHuman message, IPayloadContext context) {
        if (!(context.player() instanceof ServerPlayer serverPlayer)) {
            return;
        }
        ServerLevel serverLevel = serverPlayer.serverLevel();
        UUID uuid = UUID.fromString(message.humanMobEntityUUID());
        Entity entity = serverLevel.getEntity(uuid);

        if (entity instanceof HumanEntity humanEntity) {
            HumanCommand command = HumanCommand.valueOf(message.command());
            if (serverPlayer.getUUID().equals(humanEntity.getOwnerUUID())) {
                humanEntity.handleCommand(command);
            }
        }
    }

    @Override
    public Type<MessageCommandHuman> type() {
        return TYPE;
    }
}
