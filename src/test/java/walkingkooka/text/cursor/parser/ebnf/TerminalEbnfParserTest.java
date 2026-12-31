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

import org.junit.jupiter.api.Test;
import walkingkooka.InvalidCharacterException;
import walkingkooka.collect.list.Lists;
import walkingkooka.reflect.ThrowableTesting;
import walkingkooka.text.cursor.TextCursor;
import walkingkooka.text.cursor.TextCursors;
import walkingkooka.text.cursor.parser.Parser;

import static org.junit.jupiter.api.Assertions.assertThrows;

public final class TerminalEbnfParserTest extends EbnfParserTestCase3<TerminalEbnfParserToken>
        implements ThrowableTesting {

    @Test
    public void testParseIncompleteFails() {
        this.parseFailAndCheck("'incomplete");
    }

    @Test
    public void testParseIncompleteFails2() {
        this.parseFailAndCheck("\"incomplete");
    }

    @Test
    public void testParseInvalidBackslashFails() {
        this.getMessageAndCheck(
                assertThrows(
                        InvalidCharacterException.class,
                        () -> this.parseFailAndCheck("'\\x'")
                ),
                "Invalid \"Escape sequence\" character '\\'' at 3"
        );
    }

    @Test
    public void testParseInvalidBackslashAtEndOfTextFails() {
        this.parseInvalidSequenceAndCheck(
                TextCursors.charSequence("'\\x"),
                "Invalid \"Escape sequence\" character 'x' at 2"
        );
    }

    @Test
    public void testParseInvalidBackslashAtEndOfLineFails() {
        this.parseInvalidSequenceAndCheck(
                TextCursors.charSequence("'\\x\nmore'"),
                "Invalid \"Escape sequence\" character 'x' at 2"
        );
    }

    @Test
    public void testParseInvalidBackslashAtEndOfChunkFails() {
        final TextCursor cursor = TextCursors.chunking(
                Lists.of("'\\x", "Y'").iterator()
        );
        this.parseInvalidSequenceAndCheck(
                cursor,
                "Invalid \"Escape sequence\" character 'x' at 2"
        );
        this.checkEquals('Y', cursor.at());
    }

    @Test
    public void testParseSingleQuoteLiteral() {
        final String text = "hello";

        this.parseAndCheck2(
                singleQuote(text),
                text
        );
    }

    @Test
    public void testParseDoubleQuoteLiteral() {
        final String text = "hello";

        this.parseAndCheck2(
                doubleQuote(text),
                text
        );
    }

    @Test
    public void testParseBackslashNul() {
        this.parseAndCheck2(
                singleQuote("hel\\0lo"),
                "hel\0lo"
        );
    }

    @Test
    public void testParseBackslashForm() {
        this.parseAndCheck2(
                singleQuote("hel\\flo"),
                "hel\flo"
        );
    }

    @Test
    public void testParseBackslashTab() {
        this.parseAndCheck2(
                singleQuote("hel\\tlo"),
                "hel\tlo"
        );
    }

    @Test
    public void testParseBackslashCr() {
        this.parseAndCheck2(
                singleQuote("hel\\rlo"),
                "hel\rlo"
        );
    }

    @Test
    public void testParseBackslashNl() {
        this.parseAndCheck2(
                singleQuote("hel\\nlo"),
                "hel\nlo"
        );
    }

    @Test
    public void testParseBackslashSingleQuote() {
        this.parseAndCheck2(
                singleQuote("hel\\'lo"),
                "hel'lo"
        );
    }

    @Test
    public void testParseBackslashDoubleQuote() {
        this.parseAndCheck2(
                singleQuote("hel\\\"lo"),
                "hel\"lo"
        );
    }

    @Test
    public void testParseInvalidUnicodeFails() {
        this.parseThrows(
                "'\\u0XYZ1",
                "Invalid \"Unicode sequence\" character 'Y' at 5"
        );
    }

    @Test
    public void testParseInvalidUnicodeAtEndOfTextFails() {
        this.parseInvalidSequenceAndCheck(
                TextCursors.charSequence("\"\\u0X"),
                "Invalid \"Unicode sequence\" character 'X' at 4"
        );
    }

    @Test
    public void testParseInvalidUnicodeOnSecondLineFails() {
        this.parseInvalidSequenceAndCheck(
                TextCursors.charSequence("\"a\n\\u0X\""),
                "Invalid \"Unicode sequence\" character 'X' at 6"
        );
    }

    private void parseInvalidSequenceAndCheck(final TextCursor cursor,
                                              final String message) {
        this.getMessageAndCheck(
                assertThrows(
                        InvalidCharacterException.class,
                        () -> this.parseFailAndCheck(cursor)
                ),
                message
        );
    }

    @Test
    public void testParseUnicode() {
        this.parseAndCheck2(
                singleQuote("hel\\u1234lo"),
                "hel\u1234lo"
        );
    }

    @Test
    public void testParseUnicode2() {
        this.parseAndCheck2(
                singleQuote("hel\\u12345lo"),
                "hel\u12345lo"
        );
    }

    @Test
    public void testParseUnicode3() {
        this.parseAndCheck2(
                singleQuote("h\tel\\u12345lo"),
                "h\tel\u12345lo",
                "after"
        );
    }

    private void parseAndCheck2(final String quoted,
                                final String text) {
        this.parseAndCheck2(
                quoted,
                text,
                ""
        );
    }

    private void parseAndCheck2(final String quoted,
                                final String text,
                                final String after) {
        this.parseAndCheck(
                quoted + after,
                TerminalEbnfParserToken.with(text, quoted),
                quoted,
                after
        );
    }

    private static String singleQuote(final String text) {
        return '\'' + text + '\'';
    }

    private static String doubleQuote(final String text) {
        return '"' + text + '"';
    }

    @Override
    public Parser<EbnfParserContext> createParser() {
        return EbnfGrammarParser.TERMINAL;
    }

    @Override
    String text() {
        return singleQuote("hello");
    }

    @Override
    TerminalEbnfParserToken token(final String text) {
        final String quotedText = this.text();
        return TerminalEbnfParserToken.with(
                quotedText.substring(1, quotedText.length() - 1),
                text);
    }
}
