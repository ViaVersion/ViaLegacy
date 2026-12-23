/*
 * This file is part of ViaLegacy - https://github.com/RaphiMC/ViaLegacy
 * Copyright (C) 2020-2026 RK_01/RaphiMC and contributors
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 *
 * This program is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 * GNU General Public License for more details.
 *
 * You should have received a copy of the GNU General Public License
 * along with this program.  If not, see <http://www.gnu.org/licenses/>.
 */
package net.raphimc.vialegacy.protocol.alpha.a1_0_13_1_0_14toa1_0_15;

import com.viaversion.viaversion.api.connection.UserConnection;
import com.viaversion.viaversion.api.minecraft.chunks.Chunk;
import com.viaversion.viaversion.api.protocol.packet.PacketWrapper;
import com.viaversion.viaversion.api.type.Types;
import net.raphimc.vialegacy.api.protocol.StatelessProtocol;
import net.raphimc.vialegacy.api.splitter.PreNettySplitter;
import net.raphimc.vialegacy.protocol.alpha.a1_0_13_1_0_14toa1_0_15.packet.ClientboundPacketsa1_0_13;
import net.raphimc.vialegacy.protocol.alpha.a1_0_13_1_0_14toa1_0_15.packet.ServerboundPacketsa1_0_13;
import net.raphimc.vialegacy.protocol.alpha.a1_0_13_1_0_14toa1_0_15.storage.PlayerEntityStorage;
import net.raphimc.vialegacy.protocol.alpha.a1_0_13_1_0_14toa1_0_15.storage.TeleportStorage;
import net.raphimc.vialegacy.protocol.alpha.a1_0_13_1_0_14toa1_0_15.storage.TeleportStorage.Teleport;
import net.raphimc.vialegacy.protocol.alpha.a1_0_15toa1_0_16_2.packet.ClientboundPacketsa1_0_15;
import net.raphimc.vialegacy.protocol.alpha.a1_0_15toa1_0_16_2.packet.ServerboundPacketsa1_0_15;
import net.raphimc.vialegacy.protocol.beta.b1_7_0_3tob1_8_0_1.types.Typesb1_7_0_3;
import net.raphimc.vialegacy.protocol.release.r1_1tor1_2_1_3.types.Types1_1;

public class Protocola1_0_13_1_0_14Toa1_0_15 extends StatelessProtocol<ClientboundPacketsa1_0_13, ClientboundPacketsa1_0_15, ServerboundPacketsa1_0_13, ServerboundPacketsa1_0_15> {

    private static final int PLAYER_EYE_HEIGHT = Math.round(1.62F * 32F);
    private static final int PLAYER_ENTITY_ID = -2; // -1 means that the id is not known yet

    public Protocola1_0_13_1_0_14Toa1_0_15() {
        super(ClientboundPacketsa1_0_13.class, ClientboundPacketsa1_0_15.class, ServerboundPacketsa1_0_13.class, ServerboundPacketsa1_0_15.class);
    }

    @Override
    protected void registerPackets() {
        this.registerClientbound(ClientboundPacketsa1_0_13.LOGIN, wrapper -> {
            wrapper.read(Types.INT); // Always 0, which is also the id of the first entity in the world
            wrapper.write(Types.INT, PLAYER_ENTITY_ID); // entity id
        });
        this.registerClientbound(ClientboundPacketsa1_0_13.PLAYER_POSITION, wrapper -> {
            wrapper.cancel();
            final TeleportStorage teleportStorage = wrapper.user().get(TeleportStorage.class);
            final Teleport teleport = new Teleport(
                wrapper.read(Types.DOUBLE), // x
                wrapper.read(Types.DOUBLE), // stance
                wrapper.read(Types.DOUBLE), // z
                wrapper.read(Types.FLOAT), // yaw
                wrapper.read(Types.FLOAT), // pitch
                wrapper.read(Types.BOOLEAN) // onGround
            );
            teleportStorage.setTeleport(teleport);

            // The server ignores all movement and doesn't send any chunks until it receives the exact same position back.
            // Normal movement contains the y position of the feet, but here it has to be the unmodified one, which is at the eyes.
            final PacketWrapper confirmTeleport = PacketWrapper.create(ServerboundPacketsa1_0_13.MOVE_PLAYER_POS_ROT, wrapper.user());
            confirmTeleport.write(Types.DOUBLE, teleport.x()); // x
            confirmTeleport.write(Types.DOUBLE, teleport.stance()); // y
            confirmTeleport.write(Types.DOUBLE, teleport.z()); // z
            confirmTeleport.write(Types.FLOAT, teleport.yaw()); // yaw
            confirmTeleport.write(Types.FLOAT, teleport.pitch()); // pitch
            confirmTeleport.write(Types.BOOLEAN, teleport.onGround()); // onGround
            confirmTeleport.sendToServer(Protocola1_0_13_1_0_14Toa1_0_15.class);

            // The server now thinks that the feet are where the eyes should be, so correct it before other players can see that.
            final PacketWrapper movePlayer = PacketWrapper.create(ServerboundPacketsa1_0_13.MOVE_PLAYER_POS, wrapper.user());
            movePlayer.write(Types.DOUBLE, teleport.x()); // x
            movePlayer.write(Types.DOUBLE, teleport.stance() - 1.62F); // y
            movePlayer.write(Types.DOUBLE, teleport.z()); // z
            movePlayer.write(Types.BOOLEAN, teleport.onGround()); // onGround
            movePlayer.sendToServer(Protocola1_0_13_1_0_14Toa1_0_15.class);

            this.sendReadyTeleport(wrapper.user());
        });
        this.registerClientbound(ClientboundPacketsa1_0_13.PRE_CHUNK, wrapper -> {
            final int chunkX = wrapper.passthrough(Types.INT); // chunkX
            final int chunkZ = wrapper.passthrough(Types.INT); // chunkZ
            final boolean load = wrapper.passthrough(Types.BOOLEAN); // load

            final TeleportStorage teleportStorage = wrapper.user().get(TeleportStorage.class);
            if (!load) {
                teleportStorage.unloadChunk(chunkX, chunkZ);
            } else if (teleportStorage.isWaitingForChunk(chunkX, chunkZ)) {
                // The server sends the closest missing chunk each time it receives a movement packet
                final PacketWrapper movePlayer = PacketWrapper.create(ServerboundPacketsa1_0_13.MOVE_PLAYER_STATUS_ONLY, wrapper.user());
                movePlayer.write(Types.BOOLEAN, false); // onGround
                movePlayer.sendToServer(Protocola1_0_13_1_0_14Toa1_0_15.class);
            }
        });
        this.registerClientbound(ClientboundPacketsa1_0_13.LEVEL_CHUNK, wrapper -> {
            final Chunk chunk = wrapper.passthrough(Types1_1.CHUNK); // chunk
            if (!chunk.isFullChunk()) {
                return;
            }

            wrapper.user().get(TeleportStorage.class).loadChunk(chunk.getX(), chunk.getZ());
            wrapper.send(Protocola1_0_13_1_0_14Toa1_0_15.class);
            wrapper.cancel();
            this.sendReadyTeleport(wrapper.user());
        });
        this.registerClientbound(ClientboundPacketsa1_0_13.ADD_PLAYER, wrapper -> {
            final int entityId = wrapper.passthrough(Types.INT); // entity id
            wrapper.passthrough(Typesb1_7_0_3.STRING); // name
            wrapper.passthrough(Types.INT); // x
            wrapper.write(Types.INT, wrapper.read(Types.INT) - PLAYER_EYE_HEIGHT); // y

            wrapper.user().get(PlayerEntityStorage.class).add(entityId);
        });
        this.registerClientbound(ClientboundPacketsa1_0_13.REMOVE_ENTITIES, wrapper -> {
            final int entityId = wrapper.passthrough(Types.INT); // entity id

            wrapper.user().get(PlayerEntityStorage.class).remove(entityId);
        });
        this.registerClientbound(ClientboundPacketsa1_0_13.TELEPORT_ENTITY, wrapper -> {
            final int entityId = wrapper.passthrough(Types.INT); // entity id
            wrapper.passthrough(Types.INT); // x
            if (wrapper.user().get(PlayerEntityStorage.class).contains(entityId)) {
                wrapper.write(Types.INT, wrapper.read(Types.INT) - PLAYER_EYE_HEIGHT); // y
            }
        });
        this.registerServerbound(ServerboundPacketsa1_0_15.MOVE_PLAYER_POS, this::handleMovement);
        this.registerServerbound(ServerboundPacketsa1_0_15.MOVE_PLAYER_POS_ROT, this::handleMovement);
        this.cancelServerbound(ServerboundPacketsa1_0_15.SWING);
    }

    private void handleMovement(final PacketWrapper wrapper) {
        final double x = wrapper.passthrough(Types.DOUBLE); // x
        final double y = wrapper.passthrough(Types.DOUBLE); // y
        wrapper.read(Types.DOUBLE); // stance
        final double z = wrapper.passthrough(Types.DOUBLE); // z

        if (!wrapper.user().get(TeleportStorage.class).canMove(x, y + 1.62F, z)) {
            wrapper.cancel(); // Sent before the client received the teleport
        }
    }

    private void sendReadyTeleport(final UserConnection user) {
        final Teleport teleport = user.get(TeleportStorage.class).pollReadyTeleport();
        if (teleport == null) {
            return;
        }

        final PacketWrapper playerPosition = PacketWrapper.create(ClientboundPacketsa1_0_15.PLAYER_POSITION, user);
        playerPosition.write(Types.DOUBLE, teleport.x()); // x
        playerPosition.write(Types.DOUBLE, teleport.stance()); // stance
        playerPosition.write(Types.DOUBLE, teleport.stance() - 1.62F); // y
        playerPosition.write(Types.DOUBLE, teleport.z()); // z
        playerPosition.write(Types.FLOAT, teleport.yaw()); // yaw
        playerPosition.write(Types.FLOAT, teleport.pitch()); // pitch
        playerPosition.write(Types.BOOLEAN, teleport.onGround()); // onGround
        playerPosition.send(Protocola1_0_13_1_0_14Toa1_0_15.class);
    }

    @Override
    public void init(final UserConnection userConnection) {
        userConnection.put(new PreNettySplitter(Protocola1_0_13_1_0_14Toa1_0_15.class, ClientboundPacketsa1_0_13::getPacket));

        userConnection.put(new TeleportStorage());
        userConnection.put(new PlayerEntityStorage());
    }

}
