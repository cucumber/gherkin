package io.cucumber.gherkin;

/**
 * @param column Index-1 based position in codepoints.
 * @param text   Text part of the line
 * @param type   Is this span a comment.
 */
record LineSpan(int column, String text, Type type) {

    enum Type {OTHER, COMMENT}

    LineSpan(int column, String text) {
        this(column, text, Type.OTHER);
    }

}
