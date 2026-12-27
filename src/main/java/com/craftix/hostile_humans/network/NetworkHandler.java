package com.craftix.hostile_humans.network;

import com.craftix.hostile_humans.network.message.MessageCommandHuman;
import com.craftix.hostile_humans.network.message.MessageHumanData;
import com.craftix.hostile_humans.network.message.MessageHumansData;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent.PlayerChangedDimensionEvent;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.network.PacketDistributor;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
import net.neoforged.neoforge.network.registration.PayloadRegistrar;

import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

@EventBusSubscriber
public class NetworkHandler {

    private static final String PROTOCOL_VERSION = "2";
    private static final ConcurrentHashMap<UUID, ServerPlayer> serverPlayerMap = new ConcurrentHashMap<>();
    private static CompoundTag lastHumanMobDataPackage;
    private static CompoundTag lastHumanMobsDataPackage;

    protected NetworkHandler() {
    }

    @SubscribeEvent(priority = EventPriority.HIGHEST)
    public static void handlePlayerChangedDimensionEvent(PlayerChangedDimensionEvent event) {
        addServerPlayer(event.getEntity());
    }

    @SubscribeEvent(priority = EventPriority.HIGHEST)
    public static void handlePlayerLoggedInEvent(PlayerEvent.PlayerLoggedInEvent event) {
        addServerPlayer(event.getEntity());
    }

    @SubscribeEvent(priority = EventPriority.HIGHEST)
    public static void handlePlayerLoggedOutEvent(PlayerEvent.PlayerLoggedOutEvent event) {
        removeServerPlayer(event.getEntity());
    }

    public static void registerNetworkHandler(final RegisterPayloadHandlersEvent event) {
        PayloadRegistrar registrar = event.registrar(PROTOCOL_VERSION);
        registrar.playToServer(MessageCommandHuman.TYPE, MessageCommandHuman.STREAM_CODEC, MessageCommandHuman::handle);
        registrar.playToClient(MessageHumansData.TYPE, MessageHumansData.STREAM_CODEC, MessageHumansData::handle);
        registrar.playToClient(MessageHumanData.TYPE, MessageHumanData.STREAM_CODEC, MessageHumanData::handle);
    }

    public static void updateHHFollowersData(UUID ownerUUID, CompoundTag humanMobsData) {
        if (ownerUUID != null && humanMobsData != null && !humanMobsData.isEmpty()
                && !humanMobsData.equals(lastHumanMobsDataPackage)) {
            ServerPlayer serverPlayer = getServerPlayer(ownerUUID);
            if (serverPlayer == null) {
                return;
            }

            PacketDistributor.sendToPlayer(serverPlayer,
                    new MessageHumansData(humanMobsData));
            lastHumanMobsDataPackage = humanMobsData;
        }
    }

    public static void updateHHFollowerData(UUID humanMobEntityUUID, UUID ownerUUID,
                                            CompoundTag humanMobData) {
        if (humanMobEntityUUID != null && ownerUUID != null && humanMobData != null
                && !humanMobData.isEmpty() && !humanMobData.equals(lastHumanMobDataPackage)) {
            ServerPlayer serverPlayer = getServerPlayer(ownerUUID);
            if (serverPlayer == null) {
                return;
            }

            PacketDistributor.sendToPlayer(serverPlayer,
                    new MessageHumanData(humanMobEntityUUID.toString(), humanMobData));
            lastHumanMobDataPackage = humanMobData;
        }
    }

    public static void addServerPlayer(Player player) {
        if (player instanceof ServerPlayer serverPlayer) {
            addServerPlayer(serverPlayer.getUUID(), serverPlayer);
        }
    }

    public static void addServerPlayer(UUID uuid, ServerPlayer serverPlayer) {
        serverPlayerMap.put(uuid, serverPlayer);
    }

    public static void removeServerPlayer(Player player) {
        if (player instanceof ServerPlayer serverPlayer) {
            removeServerPlayer(serverPlayer.getUUID());
        }
    }

    public static void removeServerPlayer(UUID uuid) {
        serverPlayerMap.remove(uuid);
    }

    public static ServerPlayer getServerPlayer(UUID uuid) {
        return serverPlayerMap.get(uuid);
    }
}
