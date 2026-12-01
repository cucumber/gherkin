package io.cucumber.gherkin;

/**
 * @param column Index-1 based position in codepoints.
 * @param text   Text part of the line
 */
record LineSpan(int column, String text) {

}
