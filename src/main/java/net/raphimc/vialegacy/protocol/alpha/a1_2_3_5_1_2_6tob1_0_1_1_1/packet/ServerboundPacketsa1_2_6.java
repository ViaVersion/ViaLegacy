/*
 * This file is part of ViaLegacy - https://github.com/RaphiMC/ViaLegacy
 * Copyright (C) 2020-2027 RK_01/RaphiMC and contributors
 *
 * SPDX-License-Identifier: GPL-3.0-or-later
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
 * along with this program.  If not, see <https://www.gnu.org/licenses/>.
 */
package net.raphimc.vialegacy.protocol.alpha.a1_2_3_5_1_2_6tob1_0_1_1_1.packet;

import com.viaversion.viaversion.api.connection.UserConnection;
import com.viaversion.viaversion.api.protocol.packet.ServerboundPacketType;
import io.netty.buffer.ByteBuf;
import net.raphimc.vialegacy.api.splitter.PreNettyPacketType;
import net.raphimc.vialegacy.api.splitter.PreNettyTypes;

import java.util.function.BiConsumer;

public enum ServerboundPacketsa1_2_6 implements ServerboundPacketType, PreNettyPacketType {

    KEEP_ALIVE(0, (user, buf) -> {
    }),
    LOGIN(1, (user, buf) -> {
        buf.skipBytes(4);
        PreNettyTypes.readUtf(buf);
        PreNettyTypes.readUtf(buf);
        buf.skipBytes(9);
    }),
    HANDSHAKE(2, (user, buf) -> PreNettyTypes.readUtf(buf)),
    CHAT(3, (user, buf) -> PreNettyTypes.readUtf(buf)),
    PLAYER_INVENTORY(5, (user, buf) -> {
        buf.skipBytes(4);
        final int x = buf.readShort();
        for (int i = 0; i < x; i++) {
            PreNettyTypes.readItemStackb1_2(buf);
        }
    }),
    INTERACT(7, (user, buf) -> buf.skipBytes(9)),
    RESPAWN(9, (user, buf) -> {
    }),
    MOVE_PLAYER_STATUS_ONLY(10, (user, buf) -> buf.skipBytes(1)),
    MOVE_PLAYER_POS(11, (user, buf) -> buf.skipBytes(33)),
    MOVE_PLAYER_ROT(12, (user, buf) -> buf.skipBytes(9)),
    MOVE_PLAYER_POS_ROT(13, (user, buf) -> buf.skipBytes(41)),
    PLAYER_ACTION(14, (user, buf) -> buf.skipBytes(11)),
    USE_ITEM_ON(15, (user, buf) -> buf.skipBytes(12)),
    SET_CARRIED_ITEM(16, (user, buf) -> buf.skipBytes(6)),
    SWING(18, (user, buf) -> buf.skipBytes(5)),
    SPAWN_ITEM(21, (user, buf) -> buf.skipBytes(22)),
    BLOCK_ENTITY_DATA(59, (user, buf) -> {
        buf.skipBytes(10);
        final int x = buf.readUnsignedShort();
        for (int i = 0; i < x; i++) {
            buf.readByte();
        }
    }),
    DISCONNECT(255, (user, buf) -> PreNettyTypes.readUtf(buf));

    private static final ServerboundPacketsa1_2_6[] REGISTRY = new ServerboundPacketsa1_2_6[256];

    private final int id;
    private final BiConsumer<UserConnection, ByteBuf> packetReader;

    static {
        for (ServerboundPacketsa1_2_6 packet : values()) {
            REGISTRY[packet.id] = packet;
        }
    }

    public static ServerboundPacketsa1_2_6 getPacket(final int id) {
        return REGISTRY[id];
    }

    ServerboundPacketsa1_2_6(final int id, final BiConsumer<UserConnection, ByteBuf> packetReader) {
        this.id = id;
        this.packetReader = packetReader;
    }

    @Override
    public int getId() {
        return this.id;
    }

    @Override
    public String getName() {
        return name();
    }

    @Override
    public BiConsumer<UserConnection, ByteBuf> getPacketReader() {
        return this.packetReader;
    }

}
