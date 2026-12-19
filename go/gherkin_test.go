package gherkin

import (
	"bufio"
	"errors"
	"io"
	"strings"
	"testing"
	"testing/iotest"

	messages "github.com/cucumber/messages/go/v35"
	"github.com/stretchr/testify/require"
)

func TestParseGherkinDocumentLongScenarioName(t *testing.T) {
	for _, tt := range []struct {
		name         string
		text         string
		newline      string
		finalNewline bool
	}{
		{"issue_788", strings.Repeat("x", 70000), "\n", true},
		{"normal", "a scenario", "\n", true},
		{"below_limit", strings.Repeat("x", bufio.MaxScanTokenSize-len("  Scenario: ")-1), "\n", true},
		{"at_limit", strings.Repeat("x", bufio.MaxScanTokenSize-len("  Scenario: ")), "\n", true},
		{"above_limit", strings.Repeat("x", bufio.MaxScanTokenSize-len("  Scenario: ")+1), "\n", true},
		{"one_MiB", strings.Repeat("x", 1<<20), "\n", true},
		{"unicode", strings.Repeat("界🙂", 20000), "\n", true},
		{"CRLF", strings.Repeat("x", 70000), "\r\n", true},
		{"no_final_newline", strings.Repeat("x", 70000), "\n", false},
	} {
		t.Run(tt.name, func(t *testing.T) {
			input := "Feature: Long" + tt.newline + "  Scenario: " + tt.text + tt.newline + "    Given a step"
			if tt.finalNewline {
				input += tt.newline
			}
			newID := (&messages.Incrementing{}).NewId
			doc, err := ParseGherkinDocument(strings.NewReader(input), newID)
			require.NoError(t, err)
			require.NotNil(t, doc.Feature)
			require.Equal(t, "Long", doc.Feature.Name)
			require.Len(t, doc.Feature.Children, 1)
			scenario := doc.Feature.Children[0].Scenario
			require.NotNil(t, scenario)
			require.True(t, scenario.Name == tt.text, "scenario name must be preserved")
			require.EqualValues(t, 2, scenario.Location.Line)
			require.EqualValues(t, 3, scenario.Location.Column)
			require.Len(t, scenario.Steps, 1)
			require.Equal(t, "a step", scenario.Steps[0].Text)
			require.EqualValues(t, 3, scenario.Steps[0].Location.Line)
			pickles := Pickles(*doc, "long.feature", newID)
			require.Len(t, pickles, 1)
			require.True(t, pickles[0].Name == tt.text, "pickle name must be preserved")
			require.Equal(t, "long.feature", pickles[0].Uri)
			require.Len(t, pickles[0].Steps, 1)
			require.Equal(t, "a step", pickles[0].Steps[0].Text)
		})
	}
}

func TestScannerLineEndings(t *testing.T) {
	for _, input := range []string{"", "\n", "\r\n", "\r", "one", "one\n", "one\r\n", "one\r", "one\n\n", "one\r\ntwo\r\nlast"} {
		t.Run(input, func(t *testing.T) {
			// ScanLines defines the existing newline and final-line behaviour.
			want := bufio.NewScanner(strings.NewReader(input))
			scanner := NewScanner(strings.NewReader(input))
			lineNumber := 0
			for want.Scan() {
				lineNumber++
				line, eof, err := scanner.Scan()
				require.NoError(t, err)
				require.False(t, eof)
				require.Equal(t, &Line{want.Text(), lineNumber, want.Text(), false}, line)
			}
			require.NoError(t, want.Err())
			for i := 0; i < 2; i++ {
				lineNumber++
				line, eof, err := scanner.Scan()
				require.NoError(t, err)
				require.True(t, eof)
				require.Equal(t, &Line{"", lineNumber, "", true}, line)
			}
		})
	}
}

func TestScannerLongFinalLine(t *testing.T) {
	text := strings.Repeat("x", 70000)
	scanner := NewScanner(strings.NewReader("  " + text))
	line, eof, err := scanner.Scan()
	require.NoError(t, err)
	require.False(t, eof)
	require.Equal(t, &Line{"  " + text, 1, text, false}, line)
	line, eof, err = scanner.Scan()
	require.NoError(t, err)
	require.True(t, eof)
	require.Equal(t, &Line{"", 2, "", true}, line)
}

type failingReader struct {
	err error
}

func (r failingReader) Read([]byte) (int, error) {
	return 0, r.err
}

func TestParseGherkinDocumentReaderError(t *testing.T) {
	readError := errors.New("reader failed")
	for _, input := range []string{
		"",
		"Feature: Long\n",
		"Feature: Long\n  Scenario: partial",
		"Feature: Long\n  @scenario\n",
		"Feature: Long\n  Scenario Outline: outline\n    Given a step\n    @examples\n",
	} {
		t.Run(input, func(t *testing.T) {
			reader := io.MultiReader(strings.NewReader(input), failingReader{readError})
			_, err := ParseGherkinDocument(reader, (&messages.Incrementing{}).NewId)
			require.ErrorIs(t, err, readError)
		})
	}
	// Readers may return data and an error in the same Read call.
	for _, readError := range []error{readError, io.EOF} {
		t.Run(readError.Error(), func(t *testing.T) {
			reader := iotest.DataErrReader(io.MultiReader(strings.NewReader("Feature: Long\n  Scenario: final\n    Given a step"), failingReader{readError}))
			doc, err := ParseGherkinDocument(reader, (&messages.Incrementing{}).NewId)
			if readError == io.EOF {
				require.NoError(t, err)
				require.Equal(t, "a step", doc.Feature.Children[0].Scenario.Steps[0].Text)
			} else {
				require.ErrorIs(t, err, readError)
			}
		})
	}
}

type failingScanner struct {
	err error
}

func (s failingScanner) Scan() (*Line, bool, error) {
	return nil, false, s.err
}

func TestParserScannerError(t *testing.T) {
	scanError := errors.New("scanner failed")
	for _, stopAtFirstError := range []bool{false, true} {
		parser := NewParser(NewAstBuilder((&messages.Incrementing{}).NewId))
		parser.StopAtFirstError(stopAtFirstError)
		err := parser.Parse(failingScanner{scanError}, NewMatcher(DialectsBuiltin()))
		require.ErrorIs(t, err, scanError)
	}
}

func TestParserReuseAfterReaderError(t *testing.T) {
	readError := errors.New("reader failed")
	for _, tt := range []struct {
		name  string
		input string
	}{
		{"main_loop", "# old comment\nFeature: Old\n  Scenario: old\n    Given an old step\n"},
		{"scenario_lookahead", "Feature: Old\n  @scenario\n"},
		{"examples_lookahead", "Feature: Old\n  Scenario Outline: old\n    Given an old step\n    @examples\n"},
		{"language_and_docstring", "# language: fr\n# old comment\nFonctionnalité: Ancienne\n  Scénario: interrompu\n    Soit une étape\n      \"\"\"\n      unfinished\n"},
	} {
		t.Run(tt.name, func(t *testing.T) {
			for _, stopAtFirstError := range []bool{false, true} {
				name := "collect_errors"
				if stopAtFirstError {
					name = "stop_first"
				}
				t.Run(name, func(t *testing.T) {
					newID := (&messages.Incrementing{}).NewId
					builder := NewAstBuilder(newID)
					parser := NewParser(builder)
					parser.StopAtFirstError(stopAtFirstError)
					matcher := NewMatcher(DialectsBuiltin())
					reader := io.MultiReader(strings.NewReader(tt.input), failingReader{readError})
					require.ErrorIs(t, parser.Parse(NewScanner(reader), matcher), readError)

					input := "Feature: Fresh\n  Scenario: fresh\n    Given a fresh step\n      ```\n      fresh content\n      ```\n"
					require.NoError(t, parser.Parse(NewScanner(strings.NewReader(input)), matcher))
					doc := builder.GetGherkinDocument()
					require.NotNil(t, doc)
					require.Empty(t, doc.Comments)
					require.NotNil(t, doc.Feature)
					require.Equal(t, "Fresh", doc.Feature.Name)
					require.Equal(t, "en", doc.Feature.Language)
					require.Len(t, doc.Feature.Children, 1)
					scenario := doc.Feature.Children[0].Scenario
					require.NotNil(t, scenario)
					require.Equal(t, "fresh", scenario.Name)
					require.Len(t, scenario.Steps, 1)
					require.Equal(t, "a fresh step", scenario.Steps[0].Text)
					require.NotNil(t, scenario.Steps[0].DocString)
					require.Equal(t, "fresh content", scenario.Steps[0].DocString.Content)
					pickles := Pickles(*doc, "fresh.feature", newID)
					require.Len(t, pickles, 1)
					require.Equal(t, "fresh", pickles[0].Name)
				})
			}
		})
	}
}

type errorCountingScanner struct {
	Scanner
	errors int
}

func (s *errorCountingScanner) Scan() (*Line, bool, error) {
	line, eof, err := s.Scanner.Scan()
	if err != nil {
		s.errors++
	}
	return line, eof, err
}

func TestParserSyntaxErrorBeforeReaderError(t *testing.T) {
	readError := errors.New("reader failed")
	for _, stopAtFirstError := range []bool{false, true} {
		builder := NewAstBuilder((&messages.Incrementing{}).NewId)
		parser := NewParser(builder)
		parser.StopAtFirstError(stopAtFirstError)
		input := "Feature: Bad\n  Background: first\n    Given a step\n  Background: second\n"
		reader := io.MultiReader(strings.NewReader(input), failingReader{readError})
		scanner := &errorCountingScanner{Scanner: NewScanner(reader)}
		matcher := NewMatcher(DialectsBuiltin())
		err := parser.Parse(scanner, matcher)
		if stopAtFirstError {
			var syntaxErrors parseErrors
			require.ErrorAs(t, err, &syntaxErrors)
			require.Contains(t, err.Error(), "Background: second")
			require.Zero(t, scanner.errors)
		} else {
			require.ErrorIs(t, err, readError)
			require.Equal(t, 1, scanner.errors)
		}
		require.NoError(t, parser.Parse(NewScanner(strings.NewReader("Feature: Fresh\n")), matcher))
		require.Equal(t, "Fresh", builder.GetGherkinDocument().Feature.Name)
	}
}
