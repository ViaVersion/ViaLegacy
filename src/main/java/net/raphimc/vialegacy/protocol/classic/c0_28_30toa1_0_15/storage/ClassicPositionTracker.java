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
package net.raphimc.vialegacy.protocol.classic.c0_28_30toa1_0_15.storage;

import com.viaversion.viaversion.api.connection.StorableObject;
import com.viaversion.viaversion.api.minecraft.BlockPosition;
import com.viaversion.viaversion.api.protocol.packet.PacketWrapper;
import com.viaversion.viaversion.api.type.Types;
import net.raphimc.vialegacy.api.model.ChunkCoord;

public class ClassicPositionTracker implements StorableObject {

    private double posX;
    private double stance;
    private double posZ;
    private float yaw;
    private float pitch;

    private boolean spawned;

    public void writeToPacket(final PacketWrapper wrapper) {
        final int x = (int) (this.posX * 32.0F);
        final int y = (int) (this.stance * 32.0F);
        final int z = (int) (this.posZ * 32.0F);
        final int yaw = (int) (this.yaw * 256.0F / 360.0F) & 255;
        final int pitch = (int) (this.pitch * 256.0F / 360.0F) & 255;

        wrapper.write(Types.BYTE, (byte) -1); // entity id
        wrapper.write(Types.SHORT, (short) x); // x
        wrapper.write(Types.SHORT, (short) y); // y
        wrapper.write(Types.SHORT, (short) z); // z
        wrapper.write(Types.BYTE, (byte) (yaw - 128)); // yaw
        wrapper.write(Types.BYTE, (byte) pitch); // pitch
    }

    public BlockPosition getBlockPosition() {
        return new BlockPosition(floor(this.posX), floor(this.stance), floor(this.posZ));
    }

    public ChunkCoord getChunkPosition() {
        final BlockPosition pos = this.getBlockPosition();
        return new ChunkCoord(pos.x() >> 4, pos.z() >> 4);
    }

    private static int floor(final double f) {
        final int i = (int) f;
        return f < (double) i ? i - 1 : i;
    }

    public double getPosX() {
        return this.posX;
    }

    public void setPosX(final double posX) {
        this.posX = posX;
    }

    public double getStance() {
        return this.stance;
    }

    public void setStance(final double stance) {
        this.stance = stance;
    }

    public double getPosZ() {
        return this.posZ;
    }

    public void setPosZ(final double posZ) {
        this.posZ = posZ;
    }

    public float getYaw() {
        return this.yaw;
    }

    public void setYaw(final float yaw) {
        this.yaw = yaw;
    }

    public float getPitch() {
        return this.pitch;
    }

    public void setPitch(final float pitch) {
        this.pitch = pitch;
    }

    public boolean isSpawned() {
        return this.spawned;
    }

    public void setSpawned(final boolean spawned) {
        this.spawned = spawned;
    }

}
