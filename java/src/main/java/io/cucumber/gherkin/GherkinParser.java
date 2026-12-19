package io.cucumber.gherkin;

import io.cucumber.messages.types.Envelope;
import io.cucumber.messages.types.GherkinDocument;
import io.cucumber.messages.types.Pickle;
import io.cucumber.messages.types.Source;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.stream.Stream;

import static io.cucumber.gherkin.EncodingParser.readWithEncodingFromSource;
import static io.cucumber.messages.types.SourceMediaType.TEXT_X_CUCUMBER_GHERKIN_PLAIN;
import static java.util.Objects.requireNonNull;

/**
 * Parser for Gherkin documents.
 *
 * <p>Unlike the {@link GherkinDocumentParser} the methods of this parser return
 * a stream of messages rather return than a {@link GherkinDocument} or throwing
 * a {@link ParserException}. It may for some use cases be easier to use.
 *
 * @deprecated use the {@link SourceParser}, {@link GherkinDocumentParser}
 * and/or {@link PickleCompiler} instead.
 */
@Deprecated
public final class GherkinParser {

    private final boolean includeSource;
    private final boolean includeGherkinDocument;
    private final boolean includePickles;
    private final IdGenerator idGenerator;
    private final PickleCompiler pickleCompiler;

    private GherkinParser(boolean includeSource, boolean includeGherkinDocument, boolean includePickles,
                          IdGenerator idGenerator) {
        this.includeSource = includeSource;
        this.includeGherkinDocument = includeGherkinDocument;
        this.includePickles = includePickles;
        this.idGenerator = requireNonNull(idGenerator);
        this.pickleCompiler = PickleCompiler.builder().idGenerator(idGenerator).build();
    }

    public static Builder builder() {
        return new Builder();
    }

    public Stream<Envelope> parse(Path source) throws IOException {
        requireNonNull(source);
        return parse(source.toUri().toString(), Files.readAllBytes(source));
    }

    public Stream<Envelope> parse(String uri, InputStream source) throws IOException {
        requireNonNull(uri);
        requireNonNull(source);
        return parse(uri, source.readAllBytes());
    }

    public Stream<Envelope> parse(String uri, byte[] source) {
        requireNonNull(uri);
        requireNonNull(source);
        String withEncodingFromSource = readWithEncodingFromSource(source);
        // .feature.md files are not supported
        return parse(Envelope.of(new Source(uri, withEncodingFromSource, TEXT_X_CUCUMBER_GHERKIN_PLAIN)));
    }

    public Stream<Envelope> parse(Envelope envelope) {
        requireNonNull(envelope);

        List<Envelope> messages = new ArrayList<>();

        if (includeSource) {
            messages.add(envelope);
        }


        // Lambda is faster than method reference because if avoids a call to
        // Objects.requiresNonNull(messages)
        //noinspection Convert2MethodRef
        envelope.getSource()
                .map(this::parse)
                .ifPresent(envelopes -> messages.addAll(envelopes));

        return messages.stream();
    }

    private List<Envelope> parse(Source source) {
        return parse(source.getUri(), source.getData());
    }

    @SuppressWarnings("ForLoopReplaceableByForEach")
    private List<Envelope> parse(String uri, String data) {
        List<Envelope> messages = new ArrayList<>();
        Parser<GherkinDocument> parser = new Parser<>();

        try {
            var gherkinDocument = parser.parse(
                    new TokenScanner(uri, data),
                    new GherkinTokenMatcher(),
                    new GherkinDocumentBuilder(idGenerator, uri)
            );
            if (includeGherkinDocument) {
                messages.add(Envelope.of(gherkinDocument));
            }
            if (includePickles) {
                List<Pickle> compile = pickleCompiler.compile(gherkinDocument);
                // classic 'for' loop is ~2x faster than 'for-each'
                for (int i = 0, compileSize = compile.size(); i < compileSize; i++) {
                    Pickle pickle = compile.get(i);
                    messages.add(Envelope.of(pickle));
                }
            }
        } catch (ParserException parserException) {
            parserException.getParseErrors().stream()
                    .map(Envelope::of)
                    .forEach(messages::add);
        }
        return messages;
    }

    public static final class Builder {
        private boolean includeSource = true;
        private boolean includeGherkinDocument = true;
        private boolean includePickles = true;
        private IdGenerator idGenerator = () -> UUID.randomUUID().toString();

        private Builder() {

        }

        public Builder includeSource(boolean includeSource) {
            this.includeSource = includeSource;
            return this;
        }

        public Builder includeGherkinDocument(boolean includeGherkinDocument) {
            this.includeGherkinDocument = includeGherkinDocument;
            return this;
        }

        public Builder includePickles(boolean includePickles) {
            this.includePickles = includePickles;
            return this;
        }

        @Deprecated
        public Builder idGenerator(io.cucumber.messages.IdGenerator idGenerator) {
            requireNonNull(idGenerator);
            this.idGenerator = idGenerator::newId;
            return this;
        }

        public Builder idGenerator(IdGenerator idGenerator) {
            this.idGenerator = requireNonNull(idGenerator);
            return this;
        }

        public GherkinParser build() {
            return new GherkinParser(includeSource, includeGherkinDocument, includePickles, idGenerator);
        }

    }

    public interface IdGenerator extends io.cucumber.gherkin.IdGenerator {

        @Override
        String newId();
    }
}
