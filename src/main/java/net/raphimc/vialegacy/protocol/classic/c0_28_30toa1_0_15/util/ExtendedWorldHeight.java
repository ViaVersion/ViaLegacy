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
package net.raphimc.vialegacy.protocol.classic.c0_28_30toa1_0_15.util;

import com.viaversion.nbt.tag.CompoundTag;
import com.viaversion.viaversion.api.Via;
import com.viaversion.viaversion.api.connection.UserConnection;
import com.viaversion.viaversion.api.minecraft.chunks.Chunk;
import com.viaversion.viaversion.api.minecraft.chunks.ChunkSection;
import com.viaversion.viaversion.api.protocol.Protocol;
import com.viaversion.viaversion.api.protocol.ProtocolManager;
import com.viaversion.viaversion.api.protocol.packet.PacketWrapper;
import com.viaversion.viaversion.api.protocol.version.ProtocolVersion;
import com.viaversion.viaversion.api.type.Types;
import com.viaversion.viaversion.api.type.types.chunk.ChunkType1_17;
import com.viaversion.viaversion.protocols.v1_15_2to1_16.packet.ClientboundPackets1_16;
import com.viaversion.viaversion.protocols.v1_16_1to1_16_2.Protocol1_16_1To1_16_2;
import com.viaversion.viaversion.protocols.v1_16_1to1_16_2.packet.ClientboundPackets1_16_2;
import com.viaversion.viaversion.protocols.v1_16_1to1_16_2.rewriter.WorldPacketRewriter1_16_2;
import com.viaversion.viaversion.protocols.v1_16_4to1_17.Protocol1_16_4To1_17;
import com.viaversion.viaversion.util.TagUtil;
import net.raphimc.vialegacy.ViaLegacy;
import net.raphimc.vialegacy.api.LegacyProtocolVersion;
import net.raphimc.vialegacy.protocol.classic.c0_28_30toa1_0_15.model.ClassicLevel;
import net.raphimc.vialegacy.protocol.classic.c0_28_30toa1_0_15.storage.ClassicLevelStorage;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.BitSet;
import java.util.List;
import java.util.function.Consumer;

public final class ExtendedWorldHeight {

    private ExtendedWorldHeight() {
    }

    public static int getMaxChunkSectionCount(final UserConnection user) {
        if (user.getProtocolInfo().protocolVersion().newerThanOrEqualTo(ProtocolVersion.v1_17) && ViaLegacy.getConfig().extendedClassicWorldHeight()) {
            return 64;
        } else if (user.getProtocolInfo().protocolVersion().newerThanOrEqualTo(LegacyProtocolVersion.r1_2_1tor1_2_3)) {
            return 16;
        } else {
            return 8;
        }
    }

    public static void registerPacketHandlers() {
        registerAfterMappings(Protocol1_16_1To1_16_2.class, protocol -> {
            protocol.replaceClientbound(ClientboundPackets1_16.CHUNK_BLOCKS_UPDATE, WorldPacketRewriter1_16_2.sectionBlocksUpdateHandler(protocol, 64));
        });
        registerAfterMappings(Protocol1_16_4To1_17.class, protocol -> {
            protocol.appendClientbound(ClientboundPackets1_16_2.LOGIN, ExtendedWorldHeight::loginHandler);
            protocol.appendClientbound(ClientboundPackets1_16_2.RESPAWN, ExtendedWorldHeight::respawnHandler);
            protocol.appendClientbound(ClientboundPackets1_16_2.LEVEL_CHUNK, ExtendedWorldHeight::levelChunkHandler);
            protocol.appendClientbound(ClientboundPackets1_16_2.LIGHT_UPDATE, ExtendedWorldHeight::lightUpdateHandler);
        });
    }

    private static void loginHandler(final PacketWrapper wrapper) {
        if (wrapper.isCancelled() || !wrapper.user().getProtocolInfo().serverProtocolVersion().olderThanOrEqualTo(LegacyProtocolVersion.c0_28toc0_30)) {
            return;
        }

        final int maxHeight = getMaxChunkSectionCount(wrapper.user()) << 4;
        final CompoundTag registry = wrapper.get(Types.NAMED_COMPOUND_TAG, 0);
        for (CompoundTag dimension : TagUtil.getRegistryEntries(registry, "dimension_type")) {
            dimension.getCompoundTag("element").putInt("height", maxHeight);
        }
        wrapper.get(Types.NAMED_COMPOUND_TAG, 1).putInt("height", maxHeight);
    }

    private static void respawnHandler(final PacketWrapper wrapper) {
        if (wrapper.isCancelled() || !wrapper.user().getProtocolInfo().serverProtocolVersion().olderThanOrEqualTo(LegacyProtocolVersion.c0_28toc0_30)) {
            return;
        }

        wrapper.get(Types.NAMED_COMPOUND_TAG, 0).putInt("height", getMaxChunkSectionCount(wrapper.user()) << 4);
    }

    private static void levelChunkHandler(final PacketWrapper wrapper) {
        if (wrapper.isCancelled() || !wrapper.user().getProtocolInfo().serverProtocolVersion().olderThanOrEqualTo(LegacyProtocolVersion.c0_28toc0_30)) {
            return;
        }
        wrapper.resetReader();

        final int maxSections = getMaxChunkSectionCount(wrapper.user());
        final Chunk chunk = wrapper.passthrough(new ChunkType1_17(maxSections));
        if (chunk.getSections().length < maxSections) {
            chunk.setSections(Arrays.copyOf(chunk.getSections(), maxSections));
        }

        final BitSet chunkMask = new BitSet();
        for (int i = 0; i < chunk.getSections().length; i++) {
            if (chunk.getSections()[i] != null) {
                chunkMask.set(i);
            }
        }
        chunk.setChunkMask(chunkMask);

        final int[] biomeData = chunk.getBiomeData();
        final int[] newBiomeData = Arrays.copyOf(biomeData, chunk.getSections().length * ChunkSection.BIOME_SIZE);
        for (int i = biomeData.length; i < newBiomeData.length; i += 16) {
            System.arraycopy(biomeData, biomeData.length - 16, newBiomeData, i, 16);
        }
        chunk.setBiomeData(newBiomeData);

        chunk.setHeightMap(new CompoundTag()); // rip heightmap :(
    }

    private static void lightUpdateHandler(final PacketWrapper wrapper) {
        if (wrapper.isCancelled() || !wrapper.user().getProtocolInfo().serverProtocolVersion().olderThanOrEqualTo(LegacyProtocolVersion.c0_28toc0_30)) {
            return;
        }
        if (!wrapper.isReadable(Types.BYTE_ARRAY_PRIMITIVE, 0)) { // ViaVersion already consumed all light arrays
            return;
        }
        wrapper.resetReader();

        final ClassicLevel level = wrapper.user().get(ClassicLevelStorage.class).getClassicLevel();
        final int sectionCount = Math.min((level.getSizeY() + 15) >> 4, getMaxChunkSectionCount(wrapper.user()));

        wrapper.passthrough(Types.VAR_INT); // Chunk X
        wrapper.passthrough(Types.VAR_INT); // Chunk Z
        wrapper.passthrough(Types.BOOLEAN); // Trust edges
        wrapper.read(Types.LONG_ARRAY_PRIMITIVE); // Sky light mask
        final boolean hasBlockLight = !BitSet.valueOf(wrapper.read(Types.LONG_ARRAY_PRIMITIVE)).isEmpty();
        final BitSet emptySkyLightMask = BitSet.valueOf(wrapper.read(Types.LONG_ARRAY_PRIMITIVE));
        final BitSet emptyBlockLightMask = BitSet.valueOf(wrapper.read(Types.LONG_ARRAY_PRIMITIVE));

        // ViaVersion groups only the arrays covered by the 18-bit masks. The remaining
        // Classic arrays follow both groups, still in their original order.
        final List<byte[]> lightArrays = new ArrayList<>();
        for (int group = 0; group < 2; group++) {
            final int count = wrapper.read(Types.VAR_INT);
            for (int i = 0; i < count; i++) {
                lightArrays.add(wrapper.read(Types.BYTE_ARRAY_PRIMITIVE));
            }
        }
        while (wrapper.isReadable(Types.BYTE_ARRAY_PRIMITIVE, 0)) {
            lightArrays.add(wrapper.read(Types.BYTE_ARRAY_PRIMITIVE));
        }

        // Full Classic chunks have one block light array per section after the sky light arrays.
        final int blockLightCount = hasBlockLight ? sectionCount : 0;
        final int skyLightCount = lightArrays.size() - blockLightCount;

        final BitSet skyLightMask = new BitSet();
        final BitSet blockLightMask = new BitSet();
        skyLightMask.set(0, skyLightCount);
        // Bit 0 is below the world. Only sky light includes that extra array.
        blockLightMask.set(1, blockLightCount + 1);

        wrapper.write(Types.LONG_ARRAY_PRIMITIVE, skyLightMask.toLongArray());
        wrapper.write(Types.LONG_ARRAY_PRIMITIVE, blockLightMask.toLongArray());
        wrapper.write(Types.LONG_ARRAY_PRIMITIVE, emptySkyLightMask.toLongArray());
        wrapper.write(Types.LONG_ARRAY_PRIMITIVE, emptyBlockLightMask.toLongArray());

        wrapper.write(Types.VAR_INT, skyLightCount);
        for (int i = 0; i < skyLightCount; i++) {
            wrapper.write(Types.BYTE_ARRAY_PRIMITIVE, lightArrays.get(i));
        }
        wrapper.write(Types.VAR_INT, blockLightCount);
        for (int i = 0; i < blockLightCount; i++) {
            wrapper.write(Types.BYTE_ARRAY_PRIMITIVE, lightArrays.get(skyLightCount + i));
        }
    }

    private static <P extends Protocol<?, ?, ?, ?>> void registerAfterMappings(final Class<P> protocolClass, final Consumer<P> registration) {
        final ProtocolManager protocolManager = Via.getManager().getProtocolManager();
        final P protocol = protocolManager.getProtocol(protocolClass);
        if (protocolManager.getMappingLoaderFuture(protocolClass) == null) {
            registration.accept(protocol);
        } else {
            protocolManager.addMappingLoaderFuture(protocolClass, protocolClass, () -> registration.accept(protocol));
        }
    }

}
