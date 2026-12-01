package io.cucumber.gherkin;

import io.cucumber.messages.types.Comment;
import io.cucumber.messages.types.FeatureChild;
import io.cucumber.messages.types.GherkinDocument;
import io.cucumber.messages.types.Location;
import io.cucumber.messages.types.ParseError;
import io.cucumber.messages.types.Pickle;
import io.cucumber.messages.types.SourceReference;
import io.cucumber.messages.types.TableRow;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class GherkinDocumentBuilderTest {
    private final IdGenerator idGenerator = new IncrementingIdGenerator();

    @Test
    void is_reusable() throws Exception {
        var parser = new Parser<>(new GherkinDocumentBuilder(idGenerator));

        GherkinDocument d1 = parser.parse("1.feature", "Feature: 1");
        GherkinDocument d2 = parser.parse("2.feature", "Feature: 2");

        assertEquals("1", d1.getFeature().get().getName());
        assertEquals("2", d2.getFeature().get().getName());
    }

    @Test
    void parses_rules() throws Exception {
        var parser = new Parser<>(new GherkinDocumentBuilder(idGenerator));
        var doc = parser.parse("hello.feature", """
                Feature: Some rules
                
                  Background:
                    Given fb
                
                  Rule: A
                    The rule A description
                
                    Background:
                      Given ab
                
                    Example: Example A
                      Given a
                
                  Rule: B
                    The rule B description
                
                    Example: Example B
                      Given b
                """);

        List<FeatureChild> children = doc.getFeature().get().getChildren();
        assertEquals(3, children.size());

        var idGenerator = new IncrementingIdGenerator();
        PickleCompiler pickleCompiler = PickleCompiler.builder().idGenerator(idGenerator).build();
        List<Pickle> pickles = pickleCompiler.compile(doc);
        assertEquals(2, pickles.size());

        assertEquals(3, pickles.get(0).getSteps().size());

        assertEquals(2, pickles.get(1).getSteps().size());

    }

    @Test
    void parses_just_comments() throws Exception {
        var parser = new Parser<>(new GherkinDocumentBuilder(idGenerator));
        GherkinDocument doc = parser.parse("test.feature", "# Just a comment");
        List<Comment> children = doc.getComments();
        assertEquals(1, children.size());
    }

    @Test
    void sets_empty_table_cells() throws Exception {
        var parser = new Parser<>(new GherkinDocumentBuilder(idGenerator));
        GherkinDocument doc = parser.parse("test.feature", """
                Feature:
                  Scenario:
                    Given a table
                      |a||b|
                """
        );
        List<FeatureChild> children = doc.getFeature().get().getChildren();
        assertEquals(1, children.size());
        TableRow row = children.get(0).getScenario().get().getSteps().get(0).getDataTable().get().getRows().get(0);
        assertEquals("a", row.getCells().get(0).getValue());
        assertEquals("", row.getCells().get(1).getValue());
        assertEquals("b", row.getCells().get(2).getValue());
    }

    @Test
    void table_cells_with_different_size_throws_exception() {
        // Given
        var parser = new Parser<>(new GherkinDocumentBuilder(idGenerator));

        // When
        ParserException compositeParserException = assertThrows(ParserException.class, () -> parser.parse("test.feature", """
                Feature:
                  Scenario:
                    Given a table
                      |a|b|
                      |c|d|e|
                """
        ));

        // Then
        assertThat(compositeParserException).hasMessageContaining("inconsistent cell count within the table");
        assertThat(compositeParserException.getParseErrors())
                .singleElement()
                .extracting(ParseError::getSource)
                .extracting(SourceReference::getLocation)
                .extracting(Optional::get)
                .isEqualTo(new Location(5, 7));
    }

}
