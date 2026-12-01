package io.cucumber.gherkin;

import io.cucumber.gherkin.GherkinParser.IdGenerator;
import io.cucumber.messages.types.GherkinDocument;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class ParserTest {

    @Test
    void change_default_language() throws Exception {
        IdGenerator idGenerator = new IncrementingIdGenerator();
        Parser<GherkinDocument> parser = new Parser<>(new GherkinDocumentBuilder(idGenerator));
        var gherkinDocumentEn = parser.parse("i18n.feature", """
                # language: en
                Feature: i18n support
                """);
        assertEquals("en", gherkinDocumentEn.getFeature().get().getLanguage());

        var gherkinDocumentNo = parser.parse("i18n.feature", """
                # language: no
                Egenskap: i18n support
                """);
        assertEquals("no", gherkinDocumentNo.getFeature().get().getLanguage());
    }
}
