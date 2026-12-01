package io.cucumber.gherkin;

import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

import static java.nio.charset.StandardCharsets.UTF_8;
import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;

class GherkinDocumentParserTest {

    final GherkinDocumentParser parser = GherkinDocumentParser.builder().build();

    @Test
    void use_this_in_readme() throws IOException {
        try {
            var path = Path.of("../testdata/good/minimal.feature");
            var sourceParser = SourceParser.builder().build();
            var source = sourceParser.parse(path);

            var gherkinDocumentParser = GherkinDocumentParser.builder().build();
            var gherkinDocument = gherkinDocumentParser.parse(source);

            var pickleCompiler = PickleCompiler.builder().build();
            var pickles = pickleCompiler.compile(gherkinDocument);

            assertThat(pickles).isNotEmpty();
        } catch (ParserException e) {
            var parseErrors = e.getParseErrors();
            assertThat(parseErrors).isEmpty();
        }
    }

    @Test
    void can_parse_file() throws IOException, ParserException {
        var path = Path.of("../testdata/good/minimal.feature");
        var document = parser.parse(path);
        assertThat(document.getFeature()).isPresent();
        assertThat(document.getUri().get()).endsWith("minimal.feature");
    }

    @Test
    void can_parse_streams_with_uri() throws IOException, ParserException {
        var path = Path.of("../testdata/good/minimal.feature");
        var in = Files.newInputStream(path);
        var document = parser.parse("minimal.feature", in);
        assertThat(document.getFeature()).isPresent();
        assertThat(document.getUri()).contains("minimal.feature");
    }

    @Test
    void can_parse_bytes_with_uri() throws ParserException, IOException {
        var path = Path.of("../testdata/good/minimal.feature");
        var bytes = Files.readAllBytes(path);
        var document = parser.parse("minimal.feature", bytes);
        assertThat(document.getFeature()).isPresent();
        assertThat(document.getUri()).contains("minimal.feature");
    }

    @Test
    void can_parse_source() throws ParserException, IOException {
        var path = Path.of("../testdata/good/minimal.feature");
        var sourceParser = SourceParser.builder().build();
        var source = sourceParser.parse(path);
        var document = parser.parse(source);
        assertThat(document.getFeature()).isPresent();
        assertThat(document.getUri().get()).endsWith("minimal.feature");
    }

    @Test
    void uses_id_generator() throws ParserException, IOException {
        var path = Path.of("../testdata/good/minimal.feature");
        var parser = GherkinDocumentParser.builder().idGenerator(() -> "id").build();
        var document = parser.parse(path);
        var scenario = document.getFeature().get().getChildren().get(0).getScenario().get();
        assertThat(scenario.getId()).isEqualTo("id");
    }

    @Test
    void parser_always_includes_errors() {
        var feature = """
                invalid line here
                
                Feature: Single parser error
                
                  Scenario: minimalistic
                    Given the minimalism
                """;

        var exception = assertThrows(
                ParserException.class,
                () -> parser.parse("minimal.feature", feature.getBytes(UTF_8))
        );
        assertThat(exception.getParseErrors()).isNotEmpty();
    }
}
