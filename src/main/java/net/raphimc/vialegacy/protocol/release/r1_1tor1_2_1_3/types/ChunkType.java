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
package net.raphimc.vialegacy.protocol.release.r1_1tor1_2_1_3.types;

import com.viaversion.viaversion.api.minecraft.BlockPosition;
import com.viaversion.viaversion.api.minecraft.chunks.BaseChunk;
import com.viaversion.viaversion.api.minecraft.chunks.Chunk;
import com.viaversion.viaversion.api.minecraft.chunks.ChunkSection;
import com.viaversion.viaversion.api.minecraft.chunks.ChunkSectionImpl;
import com.viaversion.viaversion.api.minecraft.chunks.PaletteType;
import com.viaversion.viaversion.api.type.Type;
import com.viaversion.viaversion.util.IdAndData;
import io.netty.buffer.ByteBuf;
import net.raphimc.vialegacy.protocol.release.r1_1tor1_2_1_3.model.LegacyNibbleArray;
import net.raphimc.vialegacy.protocol.release.r1_1tor1_2_1_3.model.NonFullChunk;

import java.util.ArrayList;
import java.util.zip.DataFormatException;
import java.util.zip.Inflater;

public class ChunkType extends Type<Chunk> {

    public ChunkType() {
        super(Chunk.class);
    }

    @Override
    public Chunk read(final ByteBuf byteBuf) {
        final int xPosition = byteBuf.readInt();
        final int yPosition = byteBuf.readShort();
        final int zPosition = byteBuf.readInt();
        final int xSize = byteBuf.readUnsignedByte() + 1;
        final int ySize = byteBuf.readUnsignedByte() + 1;
        final int zSize = byteBuf.readUnsignedByte() + 1;
        final int chunkSize = byteBuf.readInt();
        final byte[] compressedData = new byte[chunkSize];
        byteBuf.readBytes(compressedData);
        final byte[] uncompressedData = new byte[(xSize * ySize * zSize * 5) / 2];
        final Inflater inflater = new Inflater();
        inflater.setInput(compressedData);
        try {
            inflater.inflate(uncompressedData);
        } catch (final DataFormatException dataformatexception) {
            throw new RuntimeException("Bad compressed data format");
        } finally {
            inflater.end();
        }

        return deserialize(xPosition, yPosition, zPosition, xSize, ySize, zSize, uncompressedData);
    }

    @Override
    public void write(final ByteBuf byteBuf, final Chunk chunk) {
        throw new UnsupportedOperationException();
    }

    public static Chunk deserialize(final int xPosition, final int yPosition, final int zPosition, final int xSize, final int ySize, final int zSize, final byte[] chunkData) {
        final int chunkX = xPosition >> 4;
        final int chunkZ = zPosition >> 4;
        final int endChunkX = xPosition + xSize - 1 >> 4;
        final int endChunkZ = zPosition + zSize - 1 >> 4;
        final int startX = Math.max(xPosition - chunkX * 16, 0);
        final int endX = Math.min(xPosition + xSize - chunkX * 16, 16);
        final int startY = Math.max(yPosition, 0);
        final int endY = Math.min(yPosition + ySize, 128);
        final int startZ = Math.max(zPosition - chunkZ * 16, 0);
        final int endZ = Math.min(zPosition + zSize - chunkZ * 16, 16);
        final boolean fullChunk = (xPosition & 15) == 0 && yPosition == 0 && (zPosition & 15) == 0 && xSize == 16 && ySize == 128 && zSize == 16;

        final byte[] blockArray = new byte[16 * 128 * 16];
        final LegacyNibbleArray blockDataArray = new LegacyNibbleArray(blockArray.length);
        final LegacyNibbleArray blockLightArray = new LegacyNibbleArray(blockArray.length);
        final LegacyNibbleArray skyLightArray = new LegacyNibbleArray(blockArray.length);

        if (fullChunk) { // fast path for most common chunk size
            final int blockDataOffset = blockArray.length;
            final int blockLightOffset = blockArray.length + blockDataArray.getHandle().length;
            final int skyLightOffset = chunkData.length - blockLightArray.getHandle().length;

            System.arraycopy(chunkData, 0, blockArray, 0, blockArray.length);
            System.arraycopy(chunkData, blockDataOffset, blockDataArray.getHandle(), 0, blockDataArray.getHandle().length);
            System.arraycopy(chunkData, blockLightOffset, blockLightArray.getHandle(), 0, blockLightArray.getHandle().length);
            System.arraycopy(chunkData, skyLightOffset, skyLightArray.getHandle(), 0, skyLightArray.getHandle().length);
        } else {
            if (chunkX != endChunkX || chunkZ != endChunkZ) {
                throw new IllegalStateException("Can't decode 1.1 non full-chunk which spans over multiple chunks");
            }

            int offset = 0;
            for (int x = startX; x < endX; x++) {
                for (int z = startZ; z < endZ; z++) {
                    final int index = x << 11 | z << 7 | startY;
                    final int size = endY - startY;
                    System.arraycopy(chunkData, offset, blockArray, index, size);
                    offset += size;
                }
            }
            for (int x = startX; x < endX; x++) {
                for (int z = startZ; z < endZ; z++) {
                    final int index = (x << 11 | z << 7 | startY) >> 1;
                    final int size = (endY - startY) / 2;
                    System.arraycopy(chunkData, offset, blockDataArray.getHandle(), index, size);
                    offset += size;
                }
            }
            for (int x = startX; x < endX; x++) {
                for (int z = startZ; z < endZ; z++) {
                    final int index = (x << 11 | z << 7 | startY) >> 1;
                    final int size = (endY - startY) / 2;
                    System.arraycopy(chunkData, offset, blockLightArray.getHandle(), index, size);
                    offset += size;
                }
            }
            for (int x = startX; x < endX; x++) {
                for (int z = startZ; z < endZ; z++) {
                    final int index = (x << 11 | z << 7 | startY) >> 1;
                    final int size = (endY - startY) / 2;
                    System.arraycopy(chunkData, offset, skyLightArray.getHandle(), index, size);
                    offset += size;
                }
            }
        }

        final ChunkSection[] modernSections = new ChunkSection[8];

        int bitmask = 0;
        ChunkSection section = null;
        LegacyNibbleArray sectionSkyLight = null;
        LegacyNibbleArray sectionBlockLight = null;
        for (int y = startY; y < endY; y++) {
            if (section == null || y % 16 == 0) {
                final int sectionY = y >> 4;
                bitmask |= (1 << sectionY);
                section = modernSections[sectionY] = new ChunkSectionImpl(true);
                section.palette(PaletteType.BLOCKS).addId(0);
                sectionSkyLight = new LegacyNibbleArray(16 * 16 * 16, 4);
                sectionBlockLight = new LegacyNibbleArray(16 * 16 * 16, 4);
            }

            for (int x = startX; x < endX; x++) {
                for (int z = startZ; z < endZ; z++) {
                    section.palette(PaletteType.BLOCKS).setIdAt(x, y & 15, z, IdAndData.toRawData(blockArray[x << 11 | z << 7 | y] & 255, blockDataArray.get(x, y, z)));
                    sectionSkyLight.set(x, y & 15, z, skyLightArray.get(x, y, z));
                    sectionBlockLight.set(x, y & 15, z, blockLightArray.get(x, y, z));
                }
            }

            section.getLight().setBlockLight(sectionBlockLight.getHandle());
            section.getLight().setSkyLight(sectionSkyLight.getHandle());
        }

        if (fullChunk) {
            return new BaseChunk(chunkX, chunkZ, true, false, 255, modernSections, new int[256], new ArrayList<>());
        } else {
            return new NonFullChunk(chunkX, chunkZ, bitmask, modernSections, new BlockPosition(startX, startY, startZ), new BlockPosition(endX, endY, endZ));
        }
    }

}
