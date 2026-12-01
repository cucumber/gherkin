package io.cucumber.gherkin;

import io.cucumber.messages.types.GherkinDocument;
import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.Test;
import org.openjdk.jmh.annotations.Benchmark;
import org.openjdk.jmh.runner.Runner;
import org.openjdk.jmh.runner.RunnerException;
import org.openjdk.jmh.runner.options.Options;
import org.openjdk.jmh.runner.options.OptionsBuilder;

import java.io.IOException;
import java.nio.file.Paths;

public final class GherkinParserBenchmarkTest {
    
    @Benchmark
    @SuppressWarnings("UnusedReturnValue")
    public GherkinDocument benchmark() throws IOException, ParserException {
        GherkinDocumentParser gherkinParser = GherkinDocumentParser.builder()
                .idGenerator(new IncrementingIdGenerator())
                .build();
        return gherkinParser.parse(Paths.get("../testdata/good/very_long.feature"));
    }

    /**
     * Entry point for JMH
     */
    public static void main(String[] args) throws RunnerException {
        Options opt = new OptionsBuilder()
                .include(GherkinParserBenchmarkTest.class.getSimpleName())
                .forks(1)
                .build();

        new Runner(opt).run();
    }

    /**
     * Ensures we don't break the parse method in CI.
     */
    @Test
    public void testBenchmark() throws IOException, ParserException {
        benchmark();
    }

    /**
     * Convenience method to run the profiler on.
     */
    @Test
    @Disabled
    public void profileBenchmark() throws IOException, ParserException {
        for (int i = 0; i < 10_000; i++) {
            benchmark();
        }
    }
}
