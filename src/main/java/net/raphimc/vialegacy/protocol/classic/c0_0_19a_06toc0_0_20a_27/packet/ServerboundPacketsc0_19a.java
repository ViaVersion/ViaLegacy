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
package net.raphimc.vialegacy.protocol.classic.c0_0_19a_06toc0_0_20a_27.packet;

import com.viaversion.viaversion.api.connection.UserConnection;
import com.viaversion.viaversion.api.protocol.packet.ServerboundPacketType;
import io.netty.buffer.ByteBuf;
import net.raphimc.vialegacy.api.splitter.PreNettyPacketType;

import java.util.function.BiConsumer;

public enum ServerboundPacketsc0_19a implements ServerboundPacketType, PreNettyPacketType {

    LOGIN(0, (user, buf) -> buf.skipBytes(129)),
    USE_ITEM_ON(5, (user, buf) -> buf.skipBytes(8)),
    MOVE_PLAYER_POS_ROT(8, (user, buf) -> buf.skipBytes(9)),
    CHAT(13, (user, buf) -> buf.skipBytes(65));

    private static final ServerboundPacketsc0_19a[] REGISTRY = new ServerboundPacketsc0_19a[256];

    private final int id;
    private final BiConsumer<UserConnection, ByteBuf> packetReader;

    static {
        for (ServerboundPacketsc0_19a packet : values()) {
            REGISTRY[packet.id] = packet;
        }
    }

    public static ServerboundPacketsc0_19a getPacket(final int id) {
        return REGISTRY[id];
    }

    ServerboundPacketsc0_19a(final int id, final BiConsumer<UserConnection, ByteBuf> packetReader) {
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
