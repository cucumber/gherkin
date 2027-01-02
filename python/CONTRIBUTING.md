# Contributing

Thank you for your interest in contributing to `gherkin-official`, the official Python parser implementation for Gherkin! This guide will help you get set up and understand our development workflow. Make sure to read the [language-agnostic contributing guidelines](../CONTRIBUTING.md) before proceeding.

## 🚀 Quick Start

Install [`uv`](https://docs.astral.sh/uv/), then set up the project and its pre-commit hooks. Run all commands in this guide from the `python` directory.

```console
cd python
uv sync
uv run pre-commit install
```

The hooks lint, format and type check your Python changes on every commit.

## 🧪 Testing

The unit tests can be run through `pytest`.

```console
uv run pytest
```

The acceptance tests - which compare the output with the shared `testdata` - can be run through `make` and require `jq`.

```console
make acceptance
```

Continuous integration tests the oldest and newest supported Python versions. Specific Python versions can be tested locally using `uv`.

```console
uv run --isolated --python 3.12 pytest
```

Measure test coverage by using `pycoverage` with `pytest`.

```console
uv run coverage run -m pytest
uv run coverage combine
uv run coverage report
```

## 🧹 Linting, formatting and type checking

Run all the hooks on-demand without committing.

```console
uv run pre-commit run --all-files
```

## ⚙️ Changing the parser

`src/gherkin/parser.py` is generated, so do not edit it directly. Edit `gherkin-python.razor`, or `gherkin.berp` in the repository root for grammar changes, then regenerate it. This requires `berp`; see [generating parsers](../CONTRIBUTING.md#generating-parsers) to install it or otherwise use the Docker image.

```console
make generate
```
