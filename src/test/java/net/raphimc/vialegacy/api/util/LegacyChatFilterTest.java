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
package net.raphimc.vialegacy.api.util;

import com.viaversion.viaversion.api.protocol.version.ProtocolVersion;
import net.raphimc.vialegacy.api.LegacyProtocolVersion;
import net.raphimc.vialegacy.protocol.release.r1_0_0_1tor1_1.rewriter.ChatFilter;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class LegacyChatFilterTest {

    private static final ProtocolVersion BETA_1_7_3 = LegacyProtocolVersion.b1_7tob1_7_3;
    private static final ProtocolVersion BETA_1_8 = LegacyProtocolVersion.b1_8tob1_8_1;

    @Test
    public void testChatRulesByTargetVersion() {
        assertTrue(LegacyChatFilter.usesFontOnlyChat(LegacyProtocolVersion.c0_28toc0_30));
        assertTrue(LegacyChatFilter.usesFontOnlyChat(LegacyProtocolVersion.a1_2_3_5toa1_2_6));
        assertTrue(LegacyChatFilter.usesFontOnlyChat(BETA_1_7_3));
        assertTrue(LegacyChatFilter.usesFontOnlyChat(BETA_1_8));
        assertTrue(LegacyChatFilter.usesFontOnlyChat(LegacyProtocolVersion.r1_0_0tor1_0_1));
        assertFalse(LegacyChatFilter.usesFontOnlyChat(LegacyProtocolVersion.r1_1));
        assertFalse(LegacyChatFilter.usesFontOnlyChat(LegacyProtocolVersion.r1_2_1tor1_2_3));
        assertFalse(LegacyChatFilter.usesFontOnlyChat(LegacyProtocolVersion.r1_4_2));
        assertFalse(LegacyChatFilter.usesFontOnlyChat(LegacyProtocolVersion.r1_6_4));
        assertFalse(LegacyChatFilter.usesFontOnlyChat(ProtocolVersion.v1_7_2));
        assertFalse(LegacyChatFilter.usesFontOnlyChat(ProtocolVersion.v1_7_6));
        assertFalse(LegacyChatFilter.usesFontOnlyChat(ProtocolVersion.v1_8));
    }

    @Test
    public void testSectionSignRulesByTargetVersion() {
        assertTrue(LegacyChatFilter.allowsSectionSignInChat(LegacyProtocolVersion.r1_1));
        assertFalse(LegacyChatFilter.allowsSectionSignInChat(LegacyProtocolVersion.c0_28toc0_30));
        assertFalse(LegacyChatFilter.allowsSectionSignInChat(BETA_1_7_3));
        assertFalse(LegacyChatFilter.allowsSectionSignInChat(LegacyProtocolVersion.r1_0_0tor1_0_1));
        assertFalse(LegacyChatFilter.allowsSectionSignInChat(LegacyProtocolVersion.r1_2_1tor1_2_3));
        assertFalse(LegacyChatFilter.allowsSectionSignInChat(LegacyProtocolVersion.r1_6_4));
        assertFalse(LegacyChatFilter.allowsSectionSignInChat(ProtocolVersion.v1_7_2));
    }

    @Test
    public void testSignRulesByTargetVersion() {
        assertTrue(LegacyChatFilter.usesFontOnlySign(LegacyProtocolVersion.c0_28toc0_30));
        assertTrue(LegacyChatFilter.usesFontOnlySign(BETA_1_7_3));
        assertTrue(LegacyChatFilter.usesFontOnlySign(BETA_1_8));
        assertTrue(LegacyChatFilter.usesFontOnlySign(LegacyProtocolVersion.r1_0_0tor1_0_1));
        assertTrue(LegacyChatFilter.usesFontOnlySign(LegacyProtocolVersion.r1_1));
        assertTrue(LegacyChatFilter.usesFontOnlySign(LegacyProtocolVersion.r1_2_1tor1_2_3));
        assertTrue(LegacyChatFilter.usesFontOnlySign(LegacyProtocolVersion.r1_6_4));
        assertFalse(LegacyChatFilter.usesFontOnlySign(ProtocolVersion.v1_7_2));
        assertFalse(LegacyChatFilter.usesFontOnlySign(ProtocolVersion.v1_7_6));
        assertFalse(LegacyChatFilter.usesFontOnlySign(ProtocolVersion.v1_8));
    }

    @Test
    public void testFontChatFilterReplacesEmojiAndNonLatinText() {
        assertEquals("privet ******", LegacyChatFilter.filterChat("privet привет", BETA_1_7_3));
        assertEquals("emoji *", LegacyChatFilter.filterChat("emoji 😀", BETA_1_7_3));
        assertEquals("emoji **", LegacyChatFilter.filterChat("emoji 😀🚀", BETA_1_7_3));
        assertEquals("*cRed", LegacyChatFilter.filterChat("§cRed", BETA_1_7_3));
    }

    @Test
    public void testFontChatFilterKeepsAllowedCharacters() {
        final String allowed = " !\"#$%&'()*+,-./0123456789:;<=>?@ABCDEFGHIJKLMNOPQRSTUVWXYZ[\\]^_'abcdefghijklmnopqrstuvwxyz{|}~⌂ÇüéâäàåçêëèïîìÄÅÉæÆôöòûùÿÖÜø£Ø×ƒáíóúñÑªº¿®¬½¼¡«»";
        assertEquals(allowed, LegacyChatFilter.filterFontCharacters(allowed));
    }

    @Test
    public void testLegacyChatFilterKeepsEmojiAndCyrillic() {
        final String message = "privet привет emoji 😀";
        assertEquals(message, LegacyChatFilter.filterChat(message, LegacyProtocolVersion.r1_6_4));
        assertEquals(message, LegacyChatFilter.filterChat(message, ProtocolVersion.v1_7_2));
        assertEquals(message, LegacyChatFilter.filterChat(message, LegacyProtocolVersion.r1_1));
        assertEquals("*cRed", LegacyChatFilter.filterChat("§cRed", LegacyProtocolVersion.r1_6_4));
        assertEquals("§cRed", LegacyChatFilter.filterChat("§cRed", LegacyProtocolVersion.r1_1));
        assertEquals("*cRed", LegacyChatFilter.filterChat("§cRed", LegacyProtocolVersion.r1_2_1tor1_2_3));
        assertEquals("a*b*c", LegacyChatFilter.filterChat("a\u0000b\nc", LegacyProtocolVersion.r1_6_4));
        assertEquals("a*b*c", LegacyChatFilter.filterChat("a\u0000b\nc", LegacyProtocolVersion.r1_1));
        assertEquals("a*b", LegacyChatFilter.filterChat("a\u007fb", ProtocolVersion.v1_7_2));
    }

    @Test
    public void testChatLengthLimit() {
        final String hundred = "x".repeat(100);
        final String hundredAndOne = "x".repeat(101);

        assertEquals(hundred, LegacyChatFilter.filterChat(hundred, BETA_1_7_3));
        assertEquals(hundred, LegacyChatFilter.filterChat(hundredAndOne, BETA_1_7_3));
        assertEquals(hundred, LegacyChatFilter.filterChat(hundredAndOne, LegacyProtocolVersion.r1_6_4));
        assertEquals(hundred, LegacyChatFilter.filterChat(hundredAndOne, LegacyProtocolVersion.r1_1));
        assertEquals(hundred, LegacyChatFilter.filterChat(hundredAndOne, ProtocolVersion.v1_7_2));
        // 100 characters with a trailing emoji: the emoji must not be split in half.
        assertEquals("x".repeat(99), LegacyChatFilter.filterChat("x".repeat(99) + "😀", LegacyProtocolVersion.r1_6_4));
    }

    @Test
    public void testSignFilterByTargetVersion() {
        assertEquals("Hello", LegacyChatFilter.filterSignLine("Hello", BETA_1_7_3));
        assertEquals("*", LegacyChatFilter.filterSignLine("😀", BETA_1_7_3));
        assertEquals("******", LegacyChatFilter.filterSignLine("привет", BETA_1_7_3));
        assertEquals("******", LegacyChatFilter.filterSignLine("привет", LegacyProtocolVersion.r1_6_4));
        assertEquals("😀", LegacyChatFilter.filterSignLine("😀", ProtocolVersion.v1_7_2));
        assertEquals("*cRed", LegacyChatFilter.filterSignLine("§cRed", ProtocolVersion.v1_7_2));
        assertEquals("abcdefghijklmno", LegacyChatFilter.filterSignLine("abcdefghijklmno", BETA_1_7_3));
        assertEquals("abcdefghijklmno", LegacyChatFilter.filterSignLine("abcdefghijklmnop", BETA_1_7_3));
        assertEquals("abcdefghijklmno", LegacyChatFilter.filterSignLine("abcdefghijklmno😀", BETA_1_7_3));
        assertEquals("abcdefghijklmno", LegacyChatFilter.filterSignLine("abcdefghijklmno😀", ProtocolVersion.v1_7_2));
        assertEquals("😀" + "x".repeat(13), LegacyChatFilter.filterSignLine("😀" + "x".repeat(20), ProtocolVersion.v1_7_2));
    }

    @Test
    public void testTruncateDoesNotSplitSurrogatePairs() {
        final String message = "a😀b";
        assertEquals("", LegacyChatFilter.truncate(message, 0));
        assertEquals("a", LegacyChatFilter.truncate(message, 1));
        assertEquals("a", LegacyChatFilter.truncate(message, 2));
        assertEquals("a😀", LegacyChatFilter.truncate(message, 3));
        assertEquals("a😀b", LegacyChatFilter.truncate(message, 4));
        assertEquals("a😀b", LegacyChatFilter.truncate(message, 5));
        assertThrows(IllegalArgumentException.class, () -> LegacyChatFilter.truncate(message, -1));
    }

    @Test
    public void testLegacyChatFilterDelegatesToFontFilter() {
        assertEquals("******", ChatFilter.filter("привет"));
        assertEquals("emoji *", ChatFilter.filter("emoji 😀"));
        assertEquals("x".repeat(100), ChatFilter.filter("x".repeat(101)));
    }

}
