from .gherkin_line import GherkinLine
from .parser_types import Location


class Token:
    def __init__(self, gherkin_line: GherkinLine, location: Location) -> None:
        self.line = gherkin_line
        self.location = location

    def eof(self) -> bool:
        return not self.line

    def token_value(self) -> str:
        return "EOF" if self.eof() else self.line.get_line_text()
