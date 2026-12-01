import 'package:cucumber_gherkin/src/parser/gherkin_line.dart';
import 'package:cucumber_gherkin/src/parser/token.dart';
import 'package:cucumber_messages/cucumber_messages.dart' as messages;

/// Reads [Token] values from a Gherkin source string, one per line.
class TokenScanner {
  /// Creates a scanner that yields one token per line of [source].
  ///
  /// A trailing newline does not produce an extra empty line. An empty
  /// [source] yields only an end-of-file token.
  TokenScanner(String source) : _source = source;

  final String _source;
  int _offset = 0;
  int _lineNumber = 0;

  /// The next token, including the end-of-file token after the last line.
  Token read() {
    final location = messages.Location(line: ++_lineNumber);
    if (_offset == _source.length) {
      return Token.eof(location);
    }
    final start = _offset;
    final newline = _source.indexOf('\n', start);
    var end = newline;
    if (newline == -1) {
      end = _source.length;
      _offset = end;
    } else {
      _offset = newline + 1;
      if (end > start && _source.codeUnitAt(end - 1) == 0x0d) {
        end--;
      }
    }
    return Token(
      GherkinLine(_source.substring(start, end), _lineNumber),
      location,
    );
  }
}
