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
package net.raphimc.vialegacy.protocol.release.r1_5_2tor1_6_1.storage;

import com.viaversion.viaversion.api.connection.StorableObject;

public class AttachTracker implements StorableObject {

    private int vehicleEntityId = -1;
    private boolean lastSneakState = false;

    public int getVehicleEntityId() {
        return this.vehicleEntityId;
    }

    public void setVehicleEntityId(final int vehicleEntityId) {
        this.vehicleEntityId = vehicleEntityId;
    }

    public boolean isLastSneakState() {
        return this.lastSneakState;
    }

    public void setLastSneakState(final boolean lastSneakState) {
        this.lastSneakState = lastSneakState;
    }

}
