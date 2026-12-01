package io.cucumber.gherkin;

import io.cucumber.messages.types.GherkinDocument;
import io.cucumber.messages.types.Source;
import org.jspecify.annotations.Nullable;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.UUID;

import static io.cucumber.gherkin.EncodingParser.readWithEncodingFromSource;
import static java.util.Objects.requireNonNull;

/**
 * Parser for Gherkin documents.
 *
 * @see SourceParser
 * @see PickleCompiler
 */
public final class GherkinDocumentParser {

    private final Parser<GherkinDocument> parser;

    private GherkinDocumentParser(IdGenerator idGenerator) {
        this.parser = new Parser<>(new GherkinDocumentBuilder(idGenerator));
    }

    public static Builder builder() {
        return new Builder();
    }

    public GherkinDocument parse(Path source) throws IOException, ParserException {
        requireNonNull(source);
        return parse(source.toUri().toString(), Files.readAllBytes(source));
    }

    public GherkinDocument parse(String uri, InputStream source) throws IOException, ParserException {
        requireNonNull(uri);
        requireNonNull(source);
        return parse(uri, source.readAllBytes());
    }

    public GherkinDocument parse(Source source) throws ParserException {
        requireNonNull(source);
        return parse(source.getUri(), source.getData());
    }

    public GherkinDocument parse(String uri, byte[] source) throws ParserException {
        requireNonNull(uri);
        requireNonNull(source);
        String withEncodingFromSource = readWithEncodingFromSource(source);
        return parse(uri, withEncodingFromSource);
    }

    private GherkinDocument parse(@Nullable String uri, String data) throws ParserException {
        return parser.parse(uri, data);
    }

    public static final class Builder {
        private IdGenerator idGenerator = () -> UUID.randomUUID().toString();

        private Builder() {

        }

        public Builder idGenerator(IdGenerator idGenerator) {
            this.idGenerator = requireNonNull(idGenerator);
            return this;
        }

        public GherkinDocumentParser build() {
            return new GherkinDocumentParser(idGenerator);
        }

    }

}
