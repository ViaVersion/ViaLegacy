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
package net.raphimc.vialegacy.protocol.classic.c0_30cpetoc0_28_30.data;

import com.viaversion.viaversion.libs.fastutil.ints.Int2ObjectMap;
import com.viaversion.viaversion.libs.fastutil.ints.Int2ObjectOpenHashMap;
import com.viaversion.viaversion.libs.fastutil.objects.Object2IntMap;
import com.viaversion.viaversion.libs.fastutil.objects.Object2IntOpenHashMap;
import com.viaversion.viaversion.util.IdAndData;
import net.raphimc.vialegacy.api.data.BlockList1_6;
import net.raphimc.vialegacy.protocol.classic.c0_28_30toa1_0_15.data.ClassicBlocks;

public final class ExtendedClassicBlocks {

    public static final int COBBLESTONE_SLAB = 50;
    public static final int ROPE = 51;
    public static final int SANDSTONE = 52;
    public static final int SNOW = 53;
    public static final int FIRE = 54;
    public static final int LIGHT_PINK_WOOL = 55;
    public static final int FOREST_GREEN_WOOL = 56;
    public static final int BROWN_WOOL = 57;
    public static final int DEEP_BLUE_WOOL = 58;
    public static final int TURQUOISE_WOOL = 59;
    public static final int ICE = 60;
    public static final int CERAMIC_TILE = 61;
    public static final int MAGMA = 62;
    public static final int PILLAR = 63;
    public static final int CRATE = 64;
    public static final int STONE_BRICK = 65;

    public static final Int2ObjectMap<IdAndData> MAPPING = new Int2ObjectOpenHashMap<>(15, 0.99F);
    public static final Object2IntMap<IdAndData> REVERSE_MAPPING = new Object2IntOpenHashMap<>(15, 0.99F);

    static {
        MAPPING.defaultReturnValue(new IdAndData(BlockList1_6.STONE, 0));
        REVERSE_MAPPING.defaultReturnValue(ClassicBlocks.STONE);

        MAPPING.put(COBBLESTONE_SLAB, new IdAndData(BlockList1_6.STONE_SINGLE_SLAB, 3));
        MAPPING.put(ROPE, new IdAndData(BlockList1_6.DEAD_BUSH, 0));
        MAPPING.put(SANDSTONE, new IdAndData(BlockList1_6.SAND_STONE, 0));
        MAPPING.put(SNOW, new IdAndData(BlockList1_6.SNOW, 0));
        MAPPING.put(FIRE, new IdAndData(BlockList1_6.TORCH_WOOD, 5));
        MAPPING.put(LIGHT_PINK_WOOL, new IdAndData(BlockList1_6.CLOTH, 6));
        MAPPING.put(FOREST_GREEN_WOOL, new IdAndData(BlockList1_6.CLOTH, 13));
        MAPPING.put(BROWN_WOOL, new IdAndData(BlockList1_6.CLOTH, 12));
        MAPPING.put(DEEP_BLUE_WOOL, new IdAndData(BlockList1_6.CLOTH, 11));
        MAPPING.put(TURQUOISE_WOOL, new IdAndData(BlockList1_6.CLOTH, 9));
        MAPPING.put(ICE, new IdAndData(BlockList1_6.ICE, 0));
        MAPPING.put(CERAMIC_TILE, new IdAndData(BlockList1_6.BLOCK_NETHER_QUARTZ, 1));
        MAPPING.put(MAGMA, new IdAndData(BlockList1_6.ORE_NETHER_QUARTZ, 0));
        MAPPING.put(PILLAR, new IdAndData(BlockList1_6.BLOCK_NETHER_QUARTZ, 2));
        MAPPING.put(CRATE, new IdAndData(BlockList1_6.JUKEBOX, 0));
        MAPPING.put(STONE_BRICK, new IdAndData(BlockList1_6.STONE_BRICK, 0));

        REVERSE_MAPPING.put(new IdAndData(BlockList1_6.STONE_SINGLE_SLAB, 3), COBBLESTONE_SLAB);
        REVERSE_MAPPING.put(new IdAndData(BlockList1_6.DEAD_BUSH, 0), ROPE);
        REVERSE_MAPPING.put(new IdAndData(BlockList1_6.SAND_STONE, 0), SANDSTONE);
        REVERSE_MAPPING.put(new IdAndData(BlockList1_6.SNOW, 0), SNOW);
        REVERSE_MAPPING.put(new IdAndData(BlockList1_6.TORCH_WOOD, 0), FIRE);
        REVERSE_MAPPING.put(new IdAndData(BlockList1_6.CLOTH, 12), BROWN_WOOL);
        REVERSE_MAPPING.put(new IdAndData(BlockList1_6.ICE, 0), ICE);
        REVERSE_MAPPING.put(new IdAndData(BlockList1_6.BLOCK_NETHER_QUARTZ, 1), CERAMIC_TILE);
        REVERSE_MAPPING.put(new IdAndData(BlockList1_6.ORE_NETHER_QUARTZ, 0), MAGMA);
        REVERSE_MAPPING.put(new IdAndData(BlockList1_6.BLOCK_NETHER_QUARTZ, 2), PILLAR);
        REVERSE_MAPPING.put(new IdAndData(BlockList1_6.JUKEBOX, 0), CRATE);
        REVERSE_MAPPING.put(new IdAndData(BlockList1_6.STONE_BRICK, 0), STONE_BRICK);
    }

    private ExtendedClassicBlocks() {
    }

}
