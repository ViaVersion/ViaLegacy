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
package net.raphimc.vialegacy.protocol.release.r1_7_6_10tor1_8.model;

public class MapIcon {

    private final byte direction;
    private final byte type;
    private byte x;
    private byte z;

    public MapIcon(final byte direction, final byte type, final byte x, final byte z) {
        this.direction = direction;
        this.type = type;
        this.x = x;
        this.z = z;
    }

    public byte getDirection() {
        return this.direction;
    }

    public byte getType() {
        return this.type;
    }

    public byte getX() {
        return this.x;
    }

    public void setX(final byte x) {
        this.x = x;
    }

    public byte getZ() {
        return this.z;
    }

    public void setZ(final byte z) {
        this.z = z;
    }

}
