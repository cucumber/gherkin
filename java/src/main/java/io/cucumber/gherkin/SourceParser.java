package io.cucumber.gherkin;

import io.cucumber.messages.types.Source;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;

import static io.cucumber.gherkin.EncodingParser.readWithEncodingFromSource;
import static io.cucumber.messages.types.SourceMediaType.TEXT_X_CUCUMBER_GHERKIN_PLAIN;
import static java.util.Objects.requireNonNull;

/**
 * Parses a feature file into a {@link Source} message.
 *
 * <p>This parser intentionally does not support parsing strings. Gherkin
 * documents may use an encoding pragma to indicate that they're not UTF-8
 * encoded and should thus be read as raw unencoded bytes first.
 *
 * <p>Note: Gherkin documents are assumed to be UTF-8 encoded by default. The
 * use of this pragma is discouraged.
 *
 * @see GherkinDocumentParser
 * @see PickleCompiler
 */
public final class SourceParser {

    private SourceParser() {
        /* no-op */
    }

    public static Builder builder() {
        return new Builder();
    }

    public Source parse(Path source) throws IOException {
        requireNonNull(source);
        return parse(source.toUri().toString(), Files.readAllBytes(source));
    }

    public Source parse(String uri, InputStream source) throws IOException {
        requireNonNull(uri);
        requireNonNull(source);
        return parse(uri, source.readAllBytes());
    }

    public Source parse(String uri, byte[] source) {
        requireNonNull(uri);
        requireNonNull(source);
        return parse(uri, readWithEncodingFromSource(source));
    }

    private Source parse(String uri, String data) {
        // .feature.md files are not supported
        return new Source(uri, data, TEXT_X_CUCUMBER_GHERKIN_PLAIN);
    }

    public static final class Builder {

        private Builder() {

        }

        public SourceParser build() {
            return new SourceParser();
        }

    }
}
