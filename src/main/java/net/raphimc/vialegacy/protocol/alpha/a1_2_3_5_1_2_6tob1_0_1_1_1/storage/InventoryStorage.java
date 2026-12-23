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
package net.raphimc.vialegacy.protocol.alpha.a1_2_3_5_1_2_6tob1_0_1_1_1.storage;

import com.viaversion.viaversion.api.connection.StorableObject;
import com.viaversion.viaversion.api.minecraft.BlockPosition;
import com.viaversion.viaversion.api.minecraft.item.Item;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;

public class InventoryStorage implements StorableObject {

    public static final byte WORKBENCH_WID = 33;
    public static final byte FURNACE_WID = 44;
    public static final byte CHEST_WID = 55;

    public static final int FURNACE_SLOTS = 3;
    public static final int CHEST_SLOTS = 3 * 9;

    private Item handItem = null;
    private Item[] mainInventory = null;
    private Item[] craftingInventory = null;
    private Item[] armorInventory = null;

    private final Map<BlockPosition, Item[]> containers = new HashMap<>();

    private List<BlockPosition> openContainerPositions = Collections.emptyList();
    private short selectedHotbarSlot = 0;

    public InventoryStorage() {
        this.resetPlayerInventory();
    }

    public void unload(final int chunkX, final int chunkZ) {
        final Iterator<BlockPosition> it = this.containers.keySet().iterator();
        while (it.hasNext()) {
            final BlockPosition entry = it.next();
            final int x = entry.x() >> 4;
            final int z = entry.z() >> 4;

            if (chunkX == x && chunkZ == z) {
                it.remove();
            }
        }
    }

    public void resetPlayerInventory() {
        // alpha keeps handItem value after respawn
        this.mainInventory = new Item[37];
        this.craftingInventory = new Item[4];
        this.armorInventory = new Item[4];
        this.openContainerPositions = Collections.emptyList();
    }

    public Item getHandItem() {
        return this.handItem;
    }

    public void setHandItem(final Item handItem) {
        this.handItem = handItem;
    }

    public Item[] getMainInventory() {
        return this.mainInventory;
    }

    public void setMainInventory(final Item[] mainInventory) {
        this.mainInventory = mainInventory;
    }

    public Item[] getCraftingInventory() {
        return this.craftingInventory;
    }

    public void setCraftingInventory(final Item[] craftingInventory) {
        this.craftingInventory = craftingInventory;
    }

    public Item[] getArmorInventory() {
        return this.armorInventory;
    }

    public void setArmorInventory(final Item[] armorInventory) {
        this.armorInventory = armorInventory;
    }

    public Map<BlockPosition, Item[]> getContainers() {
        return this.containers;
    }

    /**
     * @return the positions of the blocks which make up the open container (two for a double chest) in slot order
     */
    public List<BlockPosition> getOpenContainerPositions() {
        return this.openContainerPositions;
    }

    public void setOpenContainerPositions(final List<BlockPosition> openContainerPositions) {
        this.openContainerPositions = openContainerPositions;
    }

    /**
     * @return the items of the open container or null if no container is open or its contents are not known
     */
    public Item[] getOpenContainerItems() {
        if (this.openContainerPositions.isEmpty()) {
            return null;
        }

        final List<Item> items = new ArrayList<>();
        for (BlockPosition pos : this.openContainerPositions) {
            final Item[] containerItems = this.containers.get(pos);
            if (containerItems == null) {
                return null;
            }
            Collections.addAll(items, containerItems);
        }
        return items.toArray(new Item[0]);
    }

    public short getSelectedHotbarSlot() {
        return this.selectedHotbarSlot;
    }

    public void setSelectedHotbarSlot(final short selectedHotbarSlot) {
        this.selectedHotbarSlot = selectedHotbarSlot;
    }

}
