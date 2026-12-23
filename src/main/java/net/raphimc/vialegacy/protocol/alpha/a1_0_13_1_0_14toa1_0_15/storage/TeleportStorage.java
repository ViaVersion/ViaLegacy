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
package net.raphimc.vialegacy.protocol.alpha.a1_0_13_1_0_14toa1_0_15.storage;

import com.viaversion.viaversion.api.connection.StorableObject;
import com.viaversion.viaversion.api.minecraft.ChunkPosition;
import com.viaversion.viaversion.libs.fastutil.longs.LongOpenHashSet;
import com.viaversion.viaversion.libs.fastutil.longs.LongSet;

/**
 * Tracks the last teleport until the client has arrived there, as well as the chunks which it needs to not fall into the ground.
 */
public class TeleportStorage implements StorableObject {

    private static final double TOLERANCE = 0.05D;

    private final LongSet loadedChunks = new LongOpenHashSet();

    private Teleport teleport;
    private boolean sentToClient;

    public void loadChunk(final int chunkX, final int chunkZ) {
        this.loadedChunks.add(ChunkPosition.chunkKey(chunkX, chunkZ));
    }

    public void unloadChunk(final int chunkX, final int chunkZ) {
        this.loadedChunks.remove(ChunkPosition.chunkKey(chunkX, chunkZ));
    }

    public void setTeleport(final Teleport teleport) {
        this.teleport = teleport;
        this.sentToClient = false;
    }

    /**
     * @return the teleport if the client can be sent there now. Each teleport is only returned once.
     */
    public Teleport pollReadyTeleport() {
        if (this.teleport == null || this.sentToClient || !this.loadedChunks.contains(ChunkPosition.chunkKey(this.teleport.chunkX(), this.teleport.chunkZ()))) {
            return null;
        }
        this.sentToClient = true;
        return this.teleport;
    }

    /**
     * @return true if the client is waiting to be sent to a teleport target in the given chunk.
     */
    public boolean isWaitingForChunk(final int chunkX, final int chunkZ) {
        return this.teleport != null && !this.sentToClient && this.teleport.chunkX() == chunkX && this.teleport.chunkZ() == chunkZ;
    }

    /**
     * @return true if the position of the client can be sent to the server, because the client is not somewhere else than the server thinks.
     */
    public boolean canMove(final double x, final double stance, final double z) {
        if (this.teleport == null) {
            return true;
        }
        if (!this.sentToClient || Math.abs(this.teleport.x() - x) > TOLERANCE || Math.abs(this.teleport.stance() - stance) > TOLERANCE || Math.abs(this.teleport.z() - z) > TOLERANCE) {
            return false;
        }
        this.teleport = null;
        return true;
    }

    public record Teleport(double x, double stance, double z, float yaw, float pitch, boolean onGround) {

        public int chunkX() {
            return (int) Math.floor(this.x) >> 4;
        }

        public int chunkZ() {
            return (int) Math.floor(this.z) >> 4;
        }

    }

}
