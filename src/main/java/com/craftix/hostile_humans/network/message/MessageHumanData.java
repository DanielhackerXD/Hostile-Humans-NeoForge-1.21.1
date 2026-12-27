package com.craftix.hostile_humans.network.message;

import com.craftix.hostile_humans.HostileHumans;
import io.netty.buffer.ByteBuf;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.neoforge.network.handling.IPayloadContext;

public record MessageHumanData(String humanMobEntityUUID, CompoundTag data) implements CustomPacketPayload {

    public static final Type<MessageHumanData> TYPE = new Type<>(ResourceLocation.fromNamespaceAndPath(HostileHumans.MOD_ID, "human_data"));
    public static final StreamCodec<ByteBuf, MessageHumanData> STREAM_CODEC = StreamCodec.composite(
            ByteBufCodecs.STRING_UTF8, MessageHumanData::humanMobEntityUUID,
            ByteBufCodecs.COMPOUND_TAG, MessageHumanData::data,
            MessageHumanData::new);

    public static void handle(MessageHumanData message, IPayloadContext context) {
        //  HumansClientData.load(message.data(), context.player().registryAccess());
    }

    @Override
    public Type<MessageHumanData> type() {
        return TYPE;
    }
}
