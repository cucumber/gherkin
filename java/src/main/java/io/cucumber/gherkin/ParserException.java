package io.cucumber.gherkin;

import io.cucumber.messages.types.ParseError;

import java.util.Collection;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * Thrown when a Gherkin document could not be parsed.
 *
 * <p>Details can be found by using {@link #getParseErrors()}.
 */
public final class ParserException extends Exception {
    private final List<ParseError> parseErrors;

    ParserException(ParseError parseError) {
        this(List.of(parseError));
    }

    ParserException(Set<ParseError> parseErrors) {
        super(getMessage(parseErrors));
        this.parseErrors = List.copyOf(parseErrors);
    }

    ParserException(List<ParseError> parseErrors) {
        super(getMessage(parseErrors));
        this.parseErrors = List.copyOf(parseErrors);
    }

    public List<ParseError> getParseErrors() {
        return parseErrors;
    }

    private static String getMessage(Collection<ParseError> errors) {
        if (errors.size() == 1) {
            return errors.iterator().next().getMessage();
        }
        return "Parser errors:\n" + errors.stream()
                .map(ParseErrorFormatter::format)
                .collect(Collectors.joining("\n"));
    }
}
