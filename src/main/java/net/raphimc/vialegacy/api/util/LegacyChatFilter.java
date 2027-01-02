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

/**
 * Filters serverbound chat messages and sign lines so that legacy servers do not kick the player
 * for illegal characters or too long strings.
 * <p>
 * The affected servers validate chat messages and sign lines with different rules:
 * <ul>
 * <li>Beta (and older) servers, as well as 1.0.0-1.0.1 servers, only allow the characters listed
 * in their {@code font.txt}. Anything else (including section signs, emoji and non Latin scripts)
 * is rejected.</li>
 * <li>1.1 servers allow any character above space, including section signs, but still limit chat
 * messages to 100 characters.</li>
 * <li>1.2.1-1.7.10 servers allow any character above space except the section sign, but still
 * limit chat messages to 100 characters.</li>
 * <li>Sign lines are limited to 15 characters. Up to 1.6.4 they additionally only accept
 * {@code font.txt} characters; vanilla replaces a line that violates either rule with
 * {@code "!?"}.</li>
 * </ul>
 * Unsupported characters are replaced with a single {@code *} so that the visible intent of the
 * message is preserved. Surrogate pairs (emoji) are replaced as one character, and truncation never
 * splits a surrogate pair.
 */
public final class LegacyChatFilter {

    public static final int MAX_CHAT_LENGTH = 100;
    public static final int MAX_SIGN_LINE_LENGTH = 15;

    private static final char REPLACEMENT = '*';

    /**
     * The characters of the vanilla {@code font.txt}, in the order used by
     * {@code ChatAllowedCharacters#allowedCharacters}. This intentionally has the duplicates and
     * omissions (such as the backtick) of the vanilla file.
     */
    private static final String FONT_CHARACTERS =
        " !\"#$%&'()*+,-./"
            + "0123456789:;<=>?"
            + "@ABCDEFGHIJKLMNO"
            + "PQRSTUVWXYZ[\\]^_"
            + "'abcdefghijklmno"
            + "pqrstuvwxyz{|}~⌂"
            + "ÇüéâäàåçêëèïîìÄÅ"
            + "ÉæÆôöòûùÿÖÜø£Ø×ƒ"
            + "áíóúñÑªº¿®¬½¼¡«»";

    private static final boolean[] FONT_CHARACTER_LOOKUP = new boolean[Character.MAX_VALUE + 1];

    static {
        for (int i = 0; i < FONT_CHARACTERS.length(); i++) {
            FONT_CHARACTER_LOOKUP[FONT_CHARACTERS.charAt(i)] = true;
        }
    }

    private LegacyChatFilter() {
    }

    /**
     * Returns whether the given server version rejects chat characters that are not in its
     * {@code font.txt}.
     *
     * @param serverVersion the protocol version of the server the message is sent to
     * @return whether the server only accepts {@code font.txt} characters in chat messages
     */
    public static boolean usesFontOnlyChat(final ProtocolVersion serverVersion) {
        return serverVersion.olderThanOrEqualTo(LegacyProtocolVersion.r1_0_0tor1_0_1);
    }

    /**
     * Returns whether the given server version accepts the section sign in chat messages. 1.1 is the
     * only release version supported by ViaLegacy that does so; 1.2.1 removed colored chat input.
     *
     * @param serverVersion the protocol version of the server the message is sent to
     * @return whether the server accepts the section sign in chat messages
     */
    public static boolean allowsSectionSignInChat(final ProtocolVersion serverVersion) {
        return serverVersion.equals(LegacyProtocolVersion.r1_1);
    }

    /**
     * Returns whether the given server version replaces sign lines containing characters that are
     * not in its {@code font.txt} with {@code "!?"}.
     *
     * @param serverVersion the protocol version of the server the sign is placed on
     * @return whether the server only accepts {@code font.txt} characters on signs
     */
    public static boolean usesFontOnlySign(final ProtocolVersion serverVersion) {
        return serverVersion.olderThanOrEqualTo(LegacyProtocolVersion.r1_6_4);
    }

    /**
     * Filters a chat message for the given server version and truncates it to the maximum chat
     * length.
     *
     * @param message the chat message
     * @param serverVersion the protocol version of the server the message is sent to
     * @return the filtered message
     */
    public static String filterChat(final String message, final ProtocolVersion serverVersion) {
        if (usesFontOnlyChat(serverVersion)) {
            return filterFontChat(message);
        }
        if (allowsSectionSignInChat(serverVersion)) {
            return truncate(filterLegacyCharacters(message, true), MAX_CHAT_LENGTH);
        }
        return filterLegacyChat(message);
    }

    /**
     * Filters a sign line for the given server version and truncates it to the maximum sign line
     * length.
     *
     * @param line the sign line
     * @param serverVersion the protocol version of the server the sign is placed on
     * @return the filtered line
     */
    public static String filterSignLine(final String line, final ProtocolVersion serverVersion) {
        return usesFontOnlySign(serverVersion) ? filterFontSignLine(line) : filterLegacySignLine(line);
    }

    /**
     * Filters a chat message using the {@code font.txt} character set and truncates it to the
     * maximum chat length.
     *
     * @param message the chat message
     * @return the filtered message
     */
    public static String filterFontChat(final String message) {
        return truncate(filterFontCharacters(message), MAX_CHAT_LENGTH);
    }

    /**
     * Filters a chat message using the character rules of 1.2.1-1.7.10 servers and truncates it to
     * the maximum chat length.
     *
     * @param message the chat message
     * @return the filtered message
     */
    public static String filterLegacyChat(final String message) {
        return truncate(filterLegacyCharacters(message, false), MAX_CHAT_LENGTH);
    }

    /**
     * Filters a sign line using the {@code font.txt} character set and truncates it to the maximum
     * sign line length.
     *
     * @param line the sign line
     * @return the filtered line
     */
    public static String filterFontSignLine(final String line) {
        return truncate(filterFontCharacters(line), MAX_SIGN_LINE_LENGTH);
    }

    /**
     * Filters a sign line using the character rules of 1.7.2-1.7.10 servers and truncates it to the
     * maximum sign line length.
     *
     * @param line the sign line
     * @return the filtered line
     */
    public static String filterLegacySignLine(final String line) {
        return truncate(filterLegacyCharacters(line, false), MAX_SIGN_LINE_LENGTH);
    }

    /**
     * Replaces every character that is not part of the vanilla {@code font.txt} with a single
     * {@code *}. Surrogate pairs are replaced as a single character.
     *
     * @param message the message to filter
     * @return the filtered message
     */
    public static String filterFontCharacters(final String message) {
        final StringBuilder builder = new StringBuilder(message.length());
        for (int i = 0; i < message.length(); ) {
            final int codePoint = message.codePointAt(i);
            final int charCount = Character.charCount(codePoint);
            if (codePoint <= Character.MAX_VALUE && FONT_CHARACTER_LOOKUP[codePoint]) {
                builder.appendCodePoint(codePoint);
            } else {
                builder.append(REPLACEMENT);
            }
            i += charCount;
        }
        return builder.toString();
    }

    /**
     * Replaces the characters rejected by 1.2.1-1.7.10 servers (the section sign, control
     * characters, DEL and unpaired surrogates) with a single {@code *}. All other characters,
     * including emoji and non Latin scripts, are kept.
     *
     * @param message the message to filter
     * @return the filtered message
     */
    public static String filterLegacyCharacters(final String message) {
        return filterLegacyCharacters(message, false);
    }

    /**
     * Replaces the characters rejected by legacy servers that allow any character above space
     * (control characters, DEL and unpaired surrogates) with a single {@code *}. All other
     * characters, including emoji and non Latin scripts, are kept.
     *
     * @param message the message to filter
     * @param allowSectionSign whether the section sign is accepted by the target server
     * @return the filtered message
     */
    public static String filterLegacyCharacters(final String message, final boolean allowSectionSign) {
        final StringBuilder builder = new StringBuilder(message.length());
        for (int i = 0; i < message.length(); ) {
            final int codePoint = message.codePointAt(i);
            final int charCount = Character.charCount(codePoint);
            if ((!allowSectionSign && codePoint == '§') || codePoint < ' ' || codePoint == 127 || (codePoint >= Character.MIN_SURROGATE && codePoint <= Character.MAX_SURROGATE)) {
                builder.append(REPLACEMENT);
            } else {
                builder.appendCodePoint(codePoint);
            }
            i += charCount;
        }
        return builder.toString();
    }

    /**
     * Truncates a string to the given length without splitting a surrogate pair. The returned string
     * never has more than {@code maxLength} UTF-16 code units.
     *
     * @param message the message to truncate
     * @param maxLength the maximum length in UTF-16 code units
     * @return the truncated message
     */
    public static String truncate(final String message, final int maxLength) {
        if (maxLength < 0) {
            throw new IllegalArgumentException("maxLength must not be negative");
        }
        if (message.length() <= maxLength) {
            return message;
        }
        int end = maxLength;
        if (end > 0 && Character.isHighSurrogate(message.charAt(end - 1)) && Character.isLowSurrogate(message.charAt(end))) {
            end--;
        }
        return message.substring(0, end);
    }

}
