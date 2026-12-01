package io.cucumber.gherkin;

final class Constants {

    /**
     * Estimate of the average line length in a feature file.
     */
    static final int FEATURE_FILE_AVERAGE_LINE_LENGTH = 100;

    /**
     * Estimate of the average number of scenarios and examples in a feature file.
     */
    static final int FEATURE_FILE_AVERAGE_PICKLES = 100;

    static final char TAG_PREFIX_CHAR = '@';
    static final char COMMENT_PREFIX_CHAR = '#';
    static final char TITLE_KEYWORD_SEPARATOR = ':';
    /**
     * Size of TITLE_KEYWORD_SEPARATOR = 1 char.
     */
    static final int TITLE_KEYWORD_SEPARATOR_LENGTH = 1;
    static final char TABLE_CELL_SEPARATOR = '|';
    static final String DOCSTRING_SEPARATOR = "\"\"\"";
    static final String DOCSTRING_ALTERNATIVE_SEPARATOR = "```";
    static final String DEFAULT_LANGUAGE = "en";

    private Constants(){
        /* no-op */
    }
}
