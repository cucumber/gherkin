package io.cucumber.gherkin;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertTrue;

class GherkinTokenMatcherTest {

    @Test
    void match_Language_change_the_language() throws Exception{
        // Given
        GherkinTokenMatcher matcher = new GherkinTokenMatcher("en");
        matcher.match_Language(Token.createGherkinLine("# language: ht", null, Locations.atLine(1)));

        // When
        boolean isStepLine = matcher.match_StepLine(Token.createGherkinLine("    Le sa a there should be agent J", null,Locations.atLine(2)));

        // Then
        assertTrue(isStepLine, "Expected step line to match with language 'ht'");
    }
}
