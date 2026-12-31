/*
 * Copyright 2019 Miroslav Pokorny (github.com/mP1)
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *     http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 *
 */

package walkingkooka.text.cursor.parser.ebnf;

import walkingkooka.InvalidCharacterException;
import walkingkooka.text.cursor.TextCursor;
import walkingkooka.text.cursor.TextCursorLineInfo;
import walkingkooka.text.cursor.TextCursorSavePoint;
import walkingkooka.text.cursor.parser.Parser;
import walkingkooka.text.cursor.parser.ParserToken;
import walkingkooka.text.cursor.parser.RequiredParser;

import java.util.Optional;

/**
 * Handles parsing a terminal literal, including support for backslash escape sequence and unicode sequences.
 */
final class TerminalEbnfParser implements Parser<EbnfParserContext>,
        RequiredParser<EbnfParserContext> {

    /**
     * Singleton instance
     */
    final static Parser<EbnfParserContext> INSTANCE = new TerminalEbnfParser().cast();

    private TerminalEbnfParser() {
        super();
    }

    @Override
    public Optional<ParserToken> parse(final TextCursor cursor, final EbnfParserContext context) {
        TerminalEbnfParserToken result = null;

        for (; ; ) {
            if (cursor.isEmpty()) {
                break;
            }
            final TextCursorSavePoint start = cursor.save();
            final StringBuilder raw = new StringBuilder();

            final char open = cursor.at();
            if (open != '\'' && open != '"') {
                break;
            }

            cursor.next();
            boolean backslash = false;
            char unicodeChar = 0;
            int unicodeIndex = -1;

            for (; ; ) {
                if (cursor.isEmpty()) {
                    break;
                }
                final char c = cursor.at();
                cursor.next();

                if (backslash) {
                    switch (c) {
                        case '0':
                            raw.append('\0');
                            break;
                        case 'f':
                            raw.append('\f');
                            break;
                        case 't':
                            raw.append('\t');
                            break;
                        case 'n':
                            raw.append('\n');
                            break;
                        case 'r':
                            raw.append('\r');
                            break;
                        case '\'':
                            raw.append('\'');
                            break;
                        case '"':
                            raw.append('"');
                            break;
                        case 'u':
                            unicodeChar = 0;
                            unicodeIndex = 0;
                            break;
                        default:
                            throw invalidSequence(cursor, "Escape sequence");
                    }
                    backslash = false;
                    continue;
                }
                if (unicodeIndex >= 0) {
                    final int digit = Character.digit(c, 16);
                    if (-1 == digit) {
                        throw invalidSequence(cursor, "Unicode sequence");
                    }
                    unicodeChar = (char) (unicodeChar * 16 + digit);
                    unicodeIndex++;
                    if (unicodeIndex == 4) {
                        unicodeIndex = -1;
                        raw.append(unicodeChar);
                    }
                    continue;
                }

                // closing quote character...
                if (open == c) {
                    result = TerminalEbnfParserToken.with(
                            raw.toString(),
                            start.textBetween().toString());
                    break;
                }
                if ('\\' == c) {
                    backslash = true;
                } else {
                    raw.append(c);
                }
            }
            break;
        }

        return Optional.ofNullable(result);
    }

    private static InvalidCharacterException invalidSequence(final TextCursor cursor,
                                                             final String label) {
        final TextCursorLineInfo lineInfo = cursor.lineInfo();
        // If the line has no next character to report, use the one just consumed at its absolute offset.
        return lineInfo.invalidCharacterException()
                .orElseGet(() -> new InvalidCharacterException(
                        cursor.text(),
                        lineInfo.textOffset() - 1
                )).setLabel(Optional.of(label));
    }

    public String toString() {
        return "terminal";
    }
}
