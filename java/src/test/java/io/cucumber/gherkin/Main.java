package io.cucumber.gherkin;

import io.cucumber.messages.ndjson.Json;
import io.cucumber.messages.types.Envelope;
import io.cucumber.messages.MessageToNdjsonWriter;

import java.io.IOException;
import java.io.OutputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.UUID;

import static java.util.Arrays.asList;

public final class Main {

    private Main() {
        // main class
    }

    public static void main(String[] argv) throws IOException {
        var args = new ArrayList<>(asList(argv));
        var paths = new ArrayList<String>();

        boolean includeSource = true;
        boolean includeGherkinDocument = true;
        boolean includePickles = true;
        IdGenerator idGenerator = () -> UUID.randomUUID().toString();

        while (!args.isEmpty()) {
            var arg = args.remove(0).trim();

            switch (arg) {
                case "--no-source" -> includeSource = false;
                case "--no-ast" -> includeGherkinDocument = false;
                case "--no-pickles" -> includePickles = false;
                case "--predictable-ids" -> idGenerator = new IncrementingIdGenerator();
                default -> paths.add(arg);
            }
        }

        var sourceParser = SourceParser.builder().build();
        var gherkinDocumentParser = GherkinDocumentParser.builder().idGenerator(idGenerator).build();
        var pickleCompiler = PickleCompiler.builder().idGenerator(idGenerator).build();
        var serializer = Json.instance()
                .map(json -> json.serializer(Envelope.class))
                .orElseThrow();

        var out = new NonClosableOutputStream(System.out);
        try (var writer = new MessageToNdjsonWriter(out, serializer::writeValue)) {
            for (var path : paths) {
                try {
                    var bytes = Files.readAllBytes(Path.of(path));
                    var source = sourceParser.parse(path, bytes);
                    if (includeSource) {
                        printMessage(writer, Envelope.of(source));
                    }
                    var document = gherkinDocumentParser.parse(source);
                    if (includeGherkinDocument) {
                        printMessage(writer, Envelope.of(document));
                    }
                    if (includePickles) {
                        pickleCompiler.compile(document)
                                .forEach(pickle -> printMessage(writer, Envelope.of(pickle)));
                    }
                } catch (ParserException exception) {
                    exception.getParseErrors()
                            .forEach(parseError -> printMessage(writer, Envelope.of(parseError)));
                }
            }
        }
    }

    private static void printMessage(MessageToNdjsonWriter writer, Envelope envelope) {
        try {
            writer.write(envelope);
        } catch (IOException e) {
            throw new RuntimeException("Couldn't print messages", e);
        }
    }

    private static final class NonClosableOutputStream extends OutputStream {
        private final OutputStream delegate;

        private NonClosableOutputStream(OutputStream delegate) {
            this.delegate = delegate;
        }

        @Override
        public void write(int b) throws IOException {
            delegate.write(b);
        }

        @Override
        public void write(byte[] b, int off, int len) throws IOException {
            delegate.write(b, off, len);
        }
    }
}
