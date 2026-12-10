Feature: Scenario Outline with parentheses in an Examples header

  Scenario Outline: Upload <size (MB)> MB
    Given I upload <size (MB)> megabytes
    Then <size MB> is left unchanged

    Examples:
      | size (MB) |
      | 5         |
