package com.craftix.hostile_humans.network.message;

import com.craftix.hostile_humans.HostileHumans;
import com.craftix.hostile_humans.entity.data.HumansClientData;
import io.netty.buffer.ByteBuf;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.neoforge.network.handling.IPayloadContext;

public record MessageHumansData(CompoundTag data) implements CustomPacketPayload {

    public static final Type<MessageHumansData> TYPE = new Type<>(ResourceLocation.fromNamespaceAndPath(HostileHumans.MOD_ID, "humans_data"));
    public static final StreamCodec<ByteBuf, MessageHumansData> STREAM_CODEC =
            ByteBufCodecs.COMPOUND_TAG.map(MessageHumansData::new, MessageHumansData::data);

    public static void handle(MessageHumansData message, IPayloadContext context) {
        HumansClientData.load(message.data(), context.player().registryAccess());
    }

    @Override
    public Type<MessageHumansData> type() {
        return TYPE;
    }
}
