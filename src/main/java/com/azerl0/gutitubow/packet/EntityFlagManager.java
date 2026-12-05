package com.azerl0.gutitubow.packet;

import com.github.retrooper.packetevents.PacketEvents;
import com.github.retrooper.packetevents.protocol.entity.data.EntityData;
import com.github.retrooper.packetevents.protocol.entity.data.EntityDataTypes;
import com.github.retrooper.packetevents.wrapper.play.server.WrapperPlayServerEntityMetadata;
import net.kyori.adventure.util.TriState;
import org.bukkit.Bukkit;
import org.bukkit.entity.Entity;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.plugin.java.JavaPlugin;
import org.bukkit.potion.PotionEffectType;
import org.bukkit.scheduler.BukkitRunnable;
import org.bukkit.scheduler.BukkitTask;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

public class EntityFlagManager {
    private final JavaPlugin plugin;
    private final Map<UUID, Map<UUID, Byte>> clientSideAddedFlags = new HashMap<>();
    private final Map<UUID, Map<UUID, Byte>> clientSideRemovedFlags = new HashMap<>();
    private final BukkitTask resendTask;

    public EntityFlagManager(JavaPlugin plugin) {
        this.plugin = plugin;

        resendTask = new BukkitRunnable() {
            @Override
            public void run() {
                for (Player onlinePlayer : Bukkit.getOnlinePlayers()) {
                    resendFlags(onlinePlayer);
                }
            }
        }.runTaskTimer(plugin, 15L, 1L);
    }

    public void setFlagState(Player viewer, Entity target, byte flag, FlagState state) {
        UUID viewerId = viewer.getUniqueId();
        UUID entityUUID = target.getUniqueId();

        switch (state) {
            case DEFAULT -> {
                Map<UUID, Byte> addedMap = clientSideAddedFlags.get(viewerId);
                if (addedMap != null) {
                    byte newAdded = (byte) (addedMap.getOrDefault(entityUUID, (byte) 0) & ~flag);
                    if (newAdded == 0) {
                        addedMap.remove(entityUUID);
                        if (addedMap.isEmpty()) clientSideAddedFlags.remove(viewerId);
                    } else {
                        addedMap.put(entityUUID, newAdded);
                    }
                }

                Map<UUID, Byte> removedMap = clientSideRemovedFlags.get(viewerId);
                if (removedMap != null) {
                    byte newRemoved = (byte) (removedMap.getOrDefault(entityUUID, (byte) 0) & ~flag);
                    if (newRemoved == 0) {
                        removedMap.remove(entityUUID);
                        if (removedMap.isEmpty()) clientSideRemovedFlags.remove(viewerId);
                    } else {
                        removedMap.put(entityUUID, newRemoved);
                    }
                }
            }

            case FORCE_ADDED -> {
                Map<UUID, Byte> removedMap = clientSideRemovedFlags.get(viewerId);
                if (removedMap != null) {
                    byte newRemoved = (byte) (removedMap.getOrDefault(entityUUID, (byte) 0) & ~flag);
                    if (newRemoved == 0) {
                        removedMap.remove(entityUUID);
                        if (removedMap.isEmpty()) clientSideRemovedFlags.remove(viewerId);
                    } else {
                        removedMap.put(entityUUID, newRemoved);
                    }
                }

                Map<UUID, Byte> addedMap = clientSideAddedFlags.computeIfAbsent(viewerId, _ -> new HashMap<>());
                byte newAdded = (byte) (addedMap.getOrDefault(entityUUID, (byte) 0) | flag);
                addedMap.put(entityUUID, newAdded);
            }

            case FORCE_REMOVED -> {
                Map<UUID, Byte> addedMap = clientSideAddedFlags.get(viewerId);
                if (addedMap != null) {
                    byte newAdded = (byte) (addedMap.getOrDefault(entityUUID, (byte) 0) & ~flag);

                    if (newAdded == 0) {
                        addedMap.remove(entityUUID);
                        if (addedMap.isEmpty()) clientSideAddedFlags.remove(viewerId);
                    } else {
                        addedMap.put(entityUUID, newAdded);
                    }
                }

                Map<UUID, Byte> removedMap = clientSideRemovedFlags.computeIfAbsent(viewerId, _ -> new HashMap<>());
                byte newRemoved = (byte) (removedMap.getOrDefault(entityUUID, (byte) 0) | flag);
                removedMap.put(entityUUID, newRemoved);
            }
        }

        sendFlagPacket(viewer, target, computeEffectiveFlag(viewerId, target));
    }

    public FlagState getFlagState(Player viewer, Entity target, byte flag) {
        UUID viewerId = viewer.getUniqueId();
        UUID entityUUID = target.getUniqueId();

        Map<UUID, Byte> addedMap = clientSideAddedFlags.get(viewerId);
        if (addedMap != null && (addedMap.getOrDefault(entityUUID, (byte) 0) & flag) != 0) {
            return FlagState.FORCE_ADDED;
        }

        Map<UUID, Byte> removedMap = clientSideRemovedFlags.get(viewerId);
        if (removedMap != null && (removedMap.getOrDefault(entityUUID, (byte) 0) & flag) != 0) {
            return FlagState.FORCE_REMOVED;
        }

        return FlagState.DEFAULT;
    }

    private byte computeEffectiveFlag(UUID viewerId, Entity target) {
        UUID entityUUID = target.getUniqueId();
        byte base = getCurrentFlag(target);
        byte added = 0;
        byte removed = 0;

        Map<UUID, Byte> addedMap = clientSideAddedFlags.get(viewerId);
        if (addedMap != null) {
            added = addedMap.getOrDefault(entityUUID, (byte) 0);
        }
        Map<UUID, Byte> removedMap = clientSideRemovedFlags.get(viewerId);
        if (removedMap != null) {
            removed = removedMap.getOrDefault(entityUUID, (byte) 0);
        }
        return (byte) ((base | added) & ~removed);
    }

    public byte getFlag(Player viewer, UUID targetUUID) {
        Entity entity = Bukkit.getEntity(targetUUID);
        if (entity != null) {
            return computeEffectiveFlag(viewer.getUniqueId(), entity);
        }
        Map<UUID, Byte> addedMap = clientSideAddedFlags.get(viewer.getUniqueId());
        return addedMap != null ? addedMap.getOrDefault(targetUUID, (byte) 0) : (byte) 0;
    }

    public @NotNull Byte getFlag(Player viewer, Entity target) {
        return computeEffectiveFlag(viewer.getUniqueId(), target);
    }

    public void removeViewer(Player viewer) {
        clientSideAddedFlags.remove(viewer.getUniqueId());
        clientSideRemovedFlags.remove(viewer.getUniqueId());
    }

    public void removeEntity(Entity entity) {
        UUID entityUUID = entity.getUniqueId();

        clientSideAddedFlags.values().removeIf(map -> {
            map.remove(entityUUID);
            return map.isEmpty();
        });

        clientSideRemovedFlags.values().removeIf(map -> {
            map.remove(entityUUID);
            return map.isEmpty();
        });
    }

    public void clearAll() {
        Set<UUID> entityIds = new HashSet<>();

        for (Map<UUID, Byte> map : clientSideAddedFlags.values()) {
            entityIds.addAll(map.keySet());
        }

        for (Map<UUID, Byte> map : clientSideRemovedFlags.values()) {
            entityIds.addAll(map.keySet());
        }

        clientSideAddedFlags.clear();
        clientSideRemovedFlags.clear();

        for (Player viewer : Bukkit.getOnlinePlayers()) {
            for (UUID entityUUID : entityIds) {
                Entity target = findEntityByUUID(viewer, entityUUID);

                if (target == null) continue;

                sendFlagPacket(viewer, target, getCurrentFlag(target));
            }
        }
    }

    public void resendFlags(Player viewer) {
        UUID viewerId = viewer.getUniqueId();
        Map<UUID, Byte> addedMap = clientSideAddedFlags.get(viewerId);
        Map<UUID, Byte> removedMap = clientSideRemovedFlags.get(viewerId);
        if ((addedMap == null || addedMap.isEmpty()) && (removedMap == null || removedMap.isEmpty())) {
            return;
        }

        Set<UUID> entityIds = new HashSet<>();
        if (addedMap != null) entityIds.addAll(addedMap.keySet());
        if (removedMap != null) entityIds.addAll(removedMap.keySet());

        for (UUID entityUUID : entityIds) {
            Entity target = findEntityByUUID(viewer, entityUUID);
            if (target != null) {
                sendFlagPacket(viewer, target, computeEffectiveFlag(viewerId, target));
            }
        }
    }

    public void resendFlag(Player viewer, UUID target) {
        Entity targetEntity = Bukkit.getEntity(target);
        if (targetEntity == null) return;
        sendFlagPacket(viewer, targetEntity, getFlag(viewer, target));
    }

    public void resendFlag(Player viewer, Entity target) {
        sendFlagPacket(viewer, target, getFlag(viewer, target));
    }

    @Nullable
    private Entity findEntityByUUID(Player viewer, UUID entityUUID) {
        return viewer.getWorld().getEntity(entityUUID);
    }

    @Nullable
    public Entity findEntityById(Player viewer, int entityId) {
        for (Entity entity : viewer.getWorld().getEntities()) {
            if (entity.getEntityId() == entityId) return entity;
        }
        return null;
    }

    public void sendFlagPacket(Player viewer, Entity target, byte flags) {
        WrapperPlayServerEntityMetadata packet = new WrapperPlayServerEntityMetadata(
                target.getEntityId(),
                List.of(new EntityData<>(0, EntityDataTypes.BYTE, flags))
        );
        PacketEvents.getAPI().getPlayerManager().sendPacket(viewer, packet);
    }

    public byte getCurrentFlag(Entity entity) {
        byte flags = (byte) 0;


        if (entity.getFireTicks() > 0 && entity.getVisualFire() == TriState.NOT_SET || entity.getVisualFire() == TriState.TRUE) {
            flags = (byte) (flags | EntityBaseFlag.ON_FIRE);
        }

        if (entity.isSneaking()) {
            flags = (byte) (flags | EntityBaseFlag.SNEAKING);
        }

        if (entity instanceof Player player && player.isSprinting()) {
            flags = (byte) (flags | EntityBaseFlag.SPRINTING);
        }

        if (entity instanceof LivingEntity livingEntity && livingEntity.isSwimming()) {
            flags = (byte) (flags | EntityBaseFlag.SWIMMING);
        }

        if (entity instanceof LivingEntity livingEntity && livingEntity.hasPotionEffect(PotionEffectType.INVISIBILITY)) {
            flags = (byte) (flags | EntityBaseFlag.INVISIBLE);
        }

        if (entity.isGlowing()) {
            flags = (byte) (flags | EntityBaseFlag.GLOWING);
        }

        if (entity instanceof LivingEntity livingEntity && livingEntity.isGliding()) {
            flags = (byte) (flags | EntityBaseFlag.GLIDING);
        }

        return flags;
    }
}