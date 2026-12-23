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
import com.viaversion.viaversion.libs.fastutil.ints.IntOpenHashSet;
import com.viaversion.viaversion.libs.fastutil.ints.IntSet;

/**
 * Tracks which entities are players, because their positions are sent relative to the eyes instead of the feet.
 */
public class PlayerEntityStorage implements StorableObject {

    private final IntSet playerEntities = new IntOpenHashSet();

    public void add(final int entityId) {
        this.playerEntities.add(entityId);
    }

    public void remove(final int entityId) {
        this.playerEntities.remove(entityId);
    }

    public boolean contains(final int entityId) {
        return this.playerEntities.contains(entityId);
    }

}
