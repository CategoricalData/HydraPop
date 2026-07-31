# LLM quickstart guide for HydraPop

HydraPop is closely related to [Hydra](https://github.com/CategoricalData/hydra) and inherits its LLM workflows.
See [Hydra's CLAUDE.md](https://github.com/CategoricalData/hydra/blob/main/CLAUDE.md)
for the session startup procedure, branch plan conventions, and general Hydra architecture.

## What is HydraPop?

HydraPop connects [Apache TinkerPop](https://tinkerpop.apache.org/) (Gremlin) with
[Hydra](https://github.com/CategoricalData/hydra). It demonstrates translingual
property graph validation: the same Hydra-generated validation logic runs in both
Java and Python against the same data.

## Project structure

```
HydraPop/
  src/
    main/
      java/net/fortytwo/hydra/hydrapop/
        ExampleGraphs.java          # Source of truth: Modern graph schema + data
        GenerateExampleData.java    # Encodes Java data as JSON for Python
      python/hydrapop/
        decode.py                   # JSON -> Hydra PG model decoders
    test/
      java/net/fortytwo/hydra/hydrapop/
        HydraGremlinBridgeTest.java   # Overlay bridge tests (conversion + round-trips)
        TinkerGraphValidationTest.java # Validation tests via TinkerPop
      python/
        conftest.py                   # Shared pytest fixtures (Gremlin Server skip guard)
        hydrapop/
          test_validation.py          # Validation tests via JSON interchange
          test_gremlin_bridge_roundtrip.py # Round-trip tests (needs Gremlin Server)
  gen/
    json/                           # Generated: schema + graph JSON files
  notebooks/
    validation.ipynb                # Interactive walkthrough (JSON + live server)
  build.gradle                      # Java build (Gradle)
  settings.gradle                   # Gradle settings (project name only)
  pyproject.toml                    # Python build (pip + hatchling + pytest)
```

### Generated vs hand-written

Following Hydra's convention:

- **`src/`** -- Hand-written code. Edit freely.
- **`gen/<lang>/`** -- Generated artifacts, one directory per target language.
  Regenerate with `./gradlew generateExampleData`. Do not edit by hand.

The JSON files in `gen/json/` are produced by `GenerateExampleData`, which
encodes the Java-defined schema and graphs as Hydra Terms and serializes them to JSON.

Hydra itself uses `dist/<lang>/<pkg>/` for generated artifacts, but those are
publishable distribution packages (each a real Maven or PyPI build root).
HydraPop publishes nothing, so `gen/` names the property that actually applies
here -- generated, not hand-written -- while keeping Hydra's language-first shape.

`gen/` is kept flat because everything generated here is main-side. If generated
*test* fixtures are ever added, insert the `src/`-style split at that point
(`gen/main/json/`, `gen/test/json/`) rather than in advance.

## Key classes

### Java

- **`ExampleGraphs`** -- Source of truth for all example data. Builds the
  TinkerPop Modern graph schema (`GraphSchema<LiteralType>`) and graph
  (`Graph<Literal>`) using Hydra's generated PG overlay DSL.

- **`hydra.overlay.java.tinkerpop.coder.HydraGremlinBridge`** -- Published
  Hydra bridge for bidirectional conversion between Hydra and TinkerPop
  property graphs.

- **`hydra.overlay.java.tinkerpop.coder.Validate`** -- Published Hydra
  convenience method for validating a TinkerPop graph against a Hydra
  `GraphSchema`.

- **`GenerateExampleData`** -- Encodes example data as JSON via Hydra's term
  encoder (`hydra.encode.pg.model.Model`) and JSON serializer
  (`hydra.json.encode.Encode`). Produces `gen/json/*.json`.

### Python

- **`hydrapop.decode`** -- Decodes JSON into `hydra.pg.model` objects
  (`GraphSchema`, `Graph`, `Vertex`, `Edge`, `Literal`, etc.). Adapted from
  the Hydra validatepg demo.

- **`hydra.overlay.python.tinkerpop.coder`** -- Published Hydra bridge and
  validation helpers for Python: `hydra_to_gremlin`, `gremlin_to_hydra`,
  `validate`, `check_literal`, and literal mapping helpers.

## Build and test

### Java

```bash
./gradlew build                    # Compile + test
./gradlew test                     # Tests only
./gradlew generateExampleData      # Regenerate JSON from Java data
./gradlew consoleLibs              # Package JARs for Gremlin Console
```

Requires: **Java 17+**, Gradle 8.12.1 (wrapper included)

### Python

```bash
python -m pip install -e '.[test]' # Install runtime + test dependencies
python -m pytest                   # Run pytest
python -m pip install -e '.[lint]' # Install lint dependencies
python -m ruff check               # Run ruff
```

Requires: Python 3.12+

## Dependencies

### Java

| Dependency | Version | Scope |
|------------|---------|-------|
| hydra-pg | 0.17.2  | api (group `net.fortytwo.hydra.java`; pulls in hydra-kernel + hydra-rdf transitively) |
| gremlin-core | 3.8.0 | api |
| tinkergraph-gremlin | 3.8.0 | test |
| JUnit 5 | 5.9.2 | test |

### Python

The `hydra-kernel` and `hydra-pg` packages provide core Hydra types, the PG
model, validation modules (`hydra.pg.model`, `hydra.validate.pg`), and the
Python overlays (`hydra.overlay.python.*`). HydraPop installs them from PyPI
through standard project dependencies in `pyproject.toml`.

The `gremlinpython` package (3.8.0) provides the Python Gremlin driver,
used by Hydra's Python TinkerPop overlay to connect to a Gremlin Server.

## Translingual data interchange

Java is the source of truth for example data. The interchange flow is:

1. `ExampleGraphs` (Java) defines schemas and graphs using Hydra's PG overlay DSL builders
2. `GenerateExampleData` (Java) encodes them as Hydra Terms, serializes to JSON
3. `hydrapop.decode` (Python) loads the JSON, decodes into `hydra.pg.model` objects
4. Both Java and Python tests validate the same data using the same Hydra
   validation logic (generated by Hydra for each language)

This approach ensures that validation results are identical across languages
without requiring a running TinkerPop server on the Python side.
