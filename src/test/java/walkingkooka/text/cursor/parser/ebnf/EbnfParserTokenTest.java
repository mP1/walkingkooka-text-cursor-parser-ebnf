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
import walkingkooka.reflect.PublicClassTesting;
import walkingkooka.test.ParseStringTesting;
import walkingkooka.text.cursor.parser.ebnf.combinator.EbnfParserCombinatorException;
import walkingkooka.text.printer.TreePrintableTesting;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertThrows;

public final class EbnfParserTokenTest implements ParseStringTesting<EbnfParserToken>,
    PublicClassTesting<EbnfParserToken>,
        TreePrintableTesting {

    // parse............................................................................................................

    @Test
    public void testParseWithInvalidGrammarFails() {
        final String text = "Hello= \"text\"; Bad!";

        this.parseStringFails(
            text,
            new InvalidCharacterException(
                text,
                text.indexOf("!")
            ).appendToMessage("expected assign")
        );
    }

    @Test
    public void testParse() {
        final String text = "Hello=\"text\";";

        this.parseStringAndCheck(
            text,
            EbnfParserToken.grammar(
                Lists.of(
                    EbnfParserToken.rule(
                        Lists.of(
                            EbnfParserToken.identifier(
                                EbnfIdentifierName.with("Hello"),
                                "Hello"
                            ),
                            EbnfParserToken.symbol("=", "="),
                            EbnfParserToken.terminal(
                                "\"text\"",
                                "text"
                            ),
                            EbnfParserToken.symbol(";", ";")
                        ),
                        text
                    )
                ),
                text
            )
        );
    }

    @Override
    public GrammarEbnfParserToken parseString(final String text) {
        return EbnfParserToken.parse(text);
    }

    // removeComments...................................................................................................

    @Test
    public void testRemoveComments() {
        this.removeCommentsAndCheck(
            EbnfParserToken.parse("Hello=\"text\";(*comment*)\nGoodbye=\"text2\";"),
            EbnfParserToken.parse("Hello=\"text\";\nGoodbye=\"text2\";")
        );
    }

    @Test
    public void testRemoveCommentsWithCommentInsideRule() {
        this.removeCommentsAndCheck(
            EbnfParserToken.parse("Hello=(*comment*)\"text\";"),
            EbnfParserToken.parse("Hello=\"text\";")
        );
    }

    @Test
    public void testRemoveCommentsWithSeveralComments() {
        this.removeCommentsAndCheck(
            EbnfParserToken.parse("Hello=\"text\";(*c1*)(*c2*)\nGoodbye=\"text2\";"),
            EbnfParserToken.parse("Hello=\"text\";\nGoodbye=\"text2\";")
        );
    }

    @Test
    public void testRemoveCommentsWithoutComments() {
        final GrammarEbnfParserToken grammar = EbnfParserToken.parse("Hello=\"text\";");

        this.removeCommentsAndCheck(
            grammar,
            grammar
        );
    }

    @Test
    public void testRemoveCommentsCommentToken() {
        this.removeCommentsAndCheck(
            EbnfParserToken.comment("(*comment*)", "(*comment*)")
        );
    }

    private void removeCommentsAndCheck(final EbnfParserToken token) {
        this.removeCommentsAndCheck(
            token,
            Optional.empty()
        );
    }

    private void removeCommentsAndCheck(final EbnfParserToken token,
                                        final EbnfParserToken expected) {
        this.removeCommentsAndCheck(
            token,
            Optional.of(expected)
        );
    }

    private void removeCommentsAndCheck(final EbnfParserToken token,
                                        final Optional<EbnfParserToken> expected) {
        this.checkEquals(
            expected,
            token.removeComments(),
            token::toString
        );
    }

    // parseFile........................................................................................................

    private final static String FILENAME = "File123";

    @Test
    public void testParseFileWithNullTextFails() {
        assertThrows(
            NullPointerException.class,
            () -> EbnfParserToken.parseFile(
                null,
                FILENAME
            )
        );
    }

    @Test
    public void testParseFileWithNullFilenameFails() {
        assertThrows(
            NullPointerException.class,
            () -> EbnfParserToken.parseFile(
                "",
                null
            )
        );
    }

    @Test
    public void testParseFileWithEmptyFilenameFails() {
        assertThrows(
            IllegalArgumentException.class,
            () -> EbnfParserToken.parseFile(
                "",
                ""
            )
        );
    }

    @Test
    public void testParseFileWithBadGrammarFails() {
        final EbnfParserCombinatorException thrown = assertThrows(
            EbnfParserCombinatorException.class,
            () -> EbnfParserToken.parseFile(
                "Hello=\"123\";!",
                FILENAME
            )
        );

        this.checkEquals(
            "Unable to parse grammar in file \"File123\"",
            thrown.getMessage()
        );
    }

    @Test
    public void testParseFile() {
        final String text = "Hello=\"text\";";

        this.checkEquals(
            EbnfParserToken.grammar(
                Lists.of(
                    EbnfParserToken.rule(
                        Lists.of(
                            EbnfParserToken.identifier(
                                EbnfIdentifierName.with("Hello"),
                                "Hello"
                            ),
                            EbnfParserToken.symbol("=", "="),
                            EbnfParserToken.terminal(
                                "\"text\"",
                                "text"
                            ),
                            EbnfParserToken.symbol(";", ";")
                        ),
                        text
                    )
                ),
                text
            ),
            EbnfParserToken.parseFile(
                text,
                FILENAME
            )
        );
    }

    // class............................................................................................................

    @Override
    public Class<EbnfParserToken> type() {
        return EbnfParserToken.class;
    }
}
