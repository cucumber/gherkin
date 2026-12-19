package io.cucumber.gherkin;

import io.cucumber.messages.types.GherkinDocument;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class ParserTest {

    final IdGenerator idGenerator = new IncrementingIdGenerator();
    final Parser<GherkinDocument> parser = new Parser<>();

    @Test
    void change_default_language() throws Exception {

        var gherkinDocumentEn = parse("i18n-en.feature", """
                # language: en
                Feature: i18n support
                """);
        assertEquals("en", gherkinDocumentEn.getFeature().get().getLanguage());

        var gherkinDocumentNo = parse("i18n-no.feature", """
                # language: no
                Egenskap: i18n support
                """);
        assertEquals("no", gherkinDocumentNo.getFeature().get().getLanguage());
    }

    private GherkinDocument parse(String uri, String source) throws ParserException {
        return parser.parse(
                new TokenScanner(uri, source),
                new GherkinTokenMatcher(),
                new GherkinDocumentBuilder(idGenerator, uri)
        );
    }
}
