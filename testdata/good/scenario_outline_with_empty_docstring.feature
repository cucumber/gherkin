Feature: Scenario Outline with an empty docstring

Scenario Outline: <what> without content
    Given an empty docstring:
    """
    """
    And an empty docstring with a media type:
    """<type>
    """

Examples:
  | what    | type |
  | Nothing | text |
