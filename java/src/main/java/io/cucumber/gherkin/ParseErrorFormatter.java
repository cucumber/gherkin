package io.cucumber.gherkin;

import io.cucumber.messages.types.ParseError;
import io.cucumber.messages.types.SourceReference;
import org.jspecify.annotations.NullMarked;

final class ParseErrorFormatter {
    @NullMarked
    public static String format(ParseError parseError) {
        return formatSourceReference(parseError, parseError.getSource());
    }

    private static String formatSourceReference(ParseError parseError, SourceReference source) {
        // TODO: Find the other SourceReferenceFormatters and extract to gherkin-utils
        if (source.getUri().isEmpty() && source.getLocation().isEmpty()) {
            return parseError.getMessage();
        }

        var builder = new StringBuilder();
        source.getUri().ifPresent(builder::append);
        builder.append(":");
        source.getLocation()
                .map(location -> ":[%s,%s]".formatted(location.getLine(), location.getColumn().orElse(-1)))
                .ifPresent(builder::append);

        var message = parseError.getMessage();
        if (!message.isEmpty()) {
            builder.append(" ");
        }
        builder.append(message);
        return builder.toString();
    }

    private ParseErrorFormatter() {
        /* no-op */
    }
}
