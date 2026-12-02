Feature: Example

  Scenario Outline: the variables are replaced by going through from left to right through the examples table
    Given <b<a>> and <a>

    Examples:
      | a      | b<a>    |
      | pickle | gherkin |

  Scenario Outline: variables are replaced once
    Given <a> and <b>

    Examples:
      | a   | b   |
      | <b> | pickle |
