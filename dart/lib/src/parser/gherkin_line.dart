import 'package:cucumber_gherkin/src/exceptions/exceptions.dart';
import 'package:cucumber_gherkin/src/language/gherkin_language_constants.dart';
import 'package:cucumber_messages/cucumber_messages.dart' as messages;

/// One line of Gherkin source.
class GherkinLine {
  /// Creates a line from its text and 1-based line number.
  GherkinLine(this._lineText, this._lineNumber)
    : _trimmedLineText = _lineText.trimLeft();

  static const int _pipe = 0x7c;
  static const int _backslash = 0x5c;

  static final RegExp _commentSuffix = RegExp(r'\s' + commentPrefix);

  static final RegExp _nonWhitespaceToken = RegExp(r'^\S+$');

  static final RegExp _trailingWhitespace = RegExp(
    r'[ \t\n\x0B\f\r\x85\xA0]+$',
  );

  final String _lineText;
  final int _lineNumber;
  final String _trimmedLineText;

  /// The line text with [indentToRemove] leading characters removed.
  ///
  /// Returns the left-trimmed line when [indentToRemove] is negative or
  /// greater than [indent].
  String getLineText([int indentToRemove = 0]) {
    if (indentToRemove < 0 || indentToRemove > indent) {
      return _trimmedLineText;
    }
    return _lineText.substring(indentToRemove);
  }

  /// The remainder of the trimmed line after skipping [length] characters.
  String getRestTrimmed(int length) =>
      _trimmedLineText.substring(length).trim();

  /// The number of leading whitespace characters on this line.
  int get indent => _lineText.length - _trimmedLineText.length;

  /// Whether this line contains only whitespace.
  bool get isEmptyLine => _trimmedLineText.isEmpty;

  /// Whether the trimmed line starts with [prefix].
  bool startsWith(String prefix) => _trimmedLineText.startsWith(prefix);

  /// Whether the trimmed line starts with [text] followed by `:`.
  bool startsWithTitleKeyword(String text) =>
      startsWith('$text$titleKeywordSeparator');

  /// The tags on this line, ignoring a trailing comment.
  ///
  /// Throws a [ParserException] when a tag contains whitespace.
  Iterable<GherkinLineSpan> get tags {
    final tags = <GherkinLineSpan>[];
    final commentMatch = _commentSuffix.firstMatch(_trimmedLineText);
    final uncommentedLine = commentMatch == null
        ? _trimmedLineText
        : _trimmedLineText.substring(0, commentMatch.start);

    var indexInUncommentedLine = 0;
    final elements = uncommentedLine.split(tagPrefix);

    for (final element in elements) {
      final token = element.replaceAll(_trailingWhitespace, '');
      if (token.isEmpty) {
        continue;
      }
      final symbolLength = uncommentedLine
          .substring(0, indexInUncommentedLine)
          .length;
      final column = indent + symbolLength + 1;
      if (!_nonWhitespaceToken.hasMatch(token)) {
        throw ParserException.create(
          'A tag may not contain whitespace',
          messages.Location(line: _lineNumber, column: column),
        );
      }
      tags.add(GherkinLineSpan(column, tagPrefix + token));
      indexInUncommentedLine += element.length + 1;
    }

    return tags;
  }

  /// The cells in this table row.
  ///
  /// Cells are split on unescaped `|` characters. `\n`, `\\`, and `\|` are
  /// unescaped inside a cell. Surrounding horizontal whitespace is removed.
  Iterable<GherkinLineSpan> get tableCells {
    final lineSpans = <GherkinLineSpan>[];
    // Substrings use UTF-16 offsets; source columns count Unicode runes.
    final runes = _lineText.runes.iterator;
    var column = 0;
    var cellStart = -1;
    var cellColumn = 0;
    var hasEscape = false;
    while (runes.moveNext()) {
      column++;
      if (runes.current == _backslash) {
        hasEscape = true;
        if (runes.moveNext()) column++;
        continue;
      }
      if (runes.current != _pipe) continue;

      if (cellStart >= 0) {
        var start = cellStart;
        var end = runes.rawIndex;
        while (start < end && _isCellWhitespace(_lineText.codeUnitAt(start))) {
          start++;
        }
        while (end > start &&
            _isCellWhitespace(_lineText.codeUnitAt(end - 1))) {
          end--;
        }
        final text = _lineText.substring(start, end);
        lineSpans.add(
          GherkinLineSpan(
            cellColumn + (start - cellStart),
            hasEscape
                ? text.replaceAllMapped(_cellEscape, _unescapeCell)
                : text,
          ),
        );
      }
      cellStart = runes.rawIndex + 1;
      cellColumn = column + 1;
      hasEscape = false;
    }
    return lineSpans;
  }

  static bool _isCellWhitespace(int code) =>
      code == 0x20 ||
      code == 0x09 ||
      (code >= 0x0b && code <= 0x0d) ||
      code == 0x85 ||
      code == 0xa0;

  static final RegExp _cellEscape = RegExp(r'\\([n\\|])');

  static String _unescapeCell(Match match) =>
      match[1] == 'n' ? '\n' : match[1]!;
}

/// A text span on a [GherkinLine], located by column.
class GherkinLineSpan {
  /// Creates a span at [column] containing [text].
  const GherkinLineSpan(this.column, this.text);

  /// The 1-based column where [text] begins.
  final int column;

  /// The span text.
  final String text;
}
