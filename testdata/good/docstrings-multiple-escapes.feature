Feature: DocStrings with multiple escaped delimiters on one line

  Scenario: two escaped triple quotes in one DocString line
    Given a DocString with two escaped delimiters on one line
      """
      \"\"\"A\"\"\" B \"\"\"C
      """
    And a DocString with one escaped delimiter for comparison
      """
      \"\"\"D
      """

  Scenario: two escaped backticks in one DocString line
    Given a DocString with two escaped backticks on one line
      ```
      \`\`\`E \`\`\`F
      ```
