package io.cucumber.gherkin;

import java.util.List;

import io.cucumber.messages.types.Location;
import io.cucumber.messages.types.ParseError;
import io.cucumber.messages.types.SourceReference;
import org.jspecify.annotations.Nullable;

import static io.cucumber.gherkin.Locations.COLUMN_OFFSET;
import static io.cucumber.gherkin.Locations.atColumn;
import static java.util.Objects.requireNonNull;

final class ParseErrors {

    static ParseError createTagMayNotContainWhitespace(@Nullable String uri, Location location) {
        var sourceReference = createSourceReference(uri, location);
        var message = createMessage("A tag may not contain whitespace", location);
        return new ParseError(sourceReference, message);
    }

    static ParseError createInConsistentCellCount(@Nullable String uri, Location location) {
        var sourceReference = createSourceReference(uri, location);
        var message = createMessage("inconsistent cell count within the table", location);
        return new ParseError(sourceReference, message);
    }

    static ParseError createNoSuchLanguage(String language, @Nullable String uri, @Nullable Location location) {
        var sourceReference = createSourceReference(uri, location);
        var message = createMessage("Language not supported: " + language, location);
        return new ParseError(sourceReference, message);
    }

    private static SourceReference createSourceReference(@Nullable String uri, @Nullable Location location) {
        return new SourceReference(uri, null, null, location);
    }

    static ParseError createUnexpectedToken(Token receivedToken, List<String> expectedTokenTypes, String stateComment) {
        var location = createLocation(receivedToken);
        var sourceReference = createSourceReference(receivedToken.uri, location);
        var message = createMessage("expected: %s, got '%s'"
                .formatted(String.join(", ", expectedTokenTypes), receivedToken.getTokenValue()), location);
        return new ParseError(sourceReference, message);
    }

    static ParseError createUnexpectedEOF(Token receivedToken, List<String> expectedTokenTypes, String stateComment) {
        var location = createLocation(receivedToken);
        var sourceReference = createSourceReference(receivedToken.uri, location);
        var message = createMessage("unexpected end of file, expected: %s"
                .formatted(String.join(", ", expectedTokenTypes)), location);
        return new ParseError(sourceReference, message);
    }

    private static Location createLocation(Token receivedToken) {
        if (receivedToken.location.getColumn().isPresent()) {
            return receivedToken.location;
        }
        if (receivedToken.line == null) {
            return receivedToken.location;
        }
        int column = COLUMN_OFFSET + requireNonNull(receivedToken.line).getIndent();
        return atColumn(receivedToken.location, column);
    }

    private static String createMessage(String message, @Nullable Location location) {
        if (location == null) {
            return "(-1,0): %s".formatted(message);
        }
        Integer line = location.getLine();
        Integer column = location.getColumn().orElse(0);
        return "(%s:%s): %s".formatted(line, column, message);
    }

    private ParseErrors() {
        /* no-op */
    }
}
