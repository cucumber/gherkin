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
    private final Parser<GherkinDocument> parser = new Parser<>();

    @Test
    void parses_rules() throws Exception {
        var doc = parse("hello.feature", """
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
        GherkinDocument doc = parse("test.feature", "# Just a comment");
        List<Comment> children = doc.getComments();
        assertEquals(1, children.size());
    }

    @Test
    void sets_empty_table_cells() throws Exception {
        GherkinDocument doc = parse("test.feature", """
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
        // When
        ParserException compositeParserException = assertThrows(ParserException.class, () -> parse("test.feature", """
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

    private GherkinDocument parse(String uri, String source) throws ParserException {
        return parser.parse(
                new TokenScanner(uri, source),
                new GherkinTokenMatcher(),
                new GherkinDocumentBuilder(idGenerator, uri)
        );
    }

}
