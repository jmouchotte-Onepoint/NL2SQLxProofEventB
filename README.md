# NL2SQLxProofEventB
Formal Security and Privacy Validation of Generated SQL with Data Centric Access Control and Event-B Refinement

## Project Overview

This repository contains an anonymized benchmark and backend scaffold used to study NL2SQL generation, SQL safety constraints, and formal validation workflows.

The current benchmark content is intentionally small but executable:
- multiple schemas
- several representative tables
- one code/reference table for realistic filtering patterns
- low-complexity SQL examples (few joins)

## How Anonymization Was Performed

The anonymization process was assisted by AI and then manually validated.

What was anonymized:
- project and package identifiers
- domain and organization-specific naming
- environment-level identifiers (DB names, realm/client names)
- benchmark schema metadata and SQL samples

How realism was preserved:
- schema topology kept representative (facts + dimensions + reference codes)
- relational shape preserved with simple join paths
- realistic technical columns retained (IDs, code fields, soft-delete marker)

## Important Limitation

This dataset is a partial expression of reality.

It is designed to preserve structural and technical behavior for experimentation, not to replicate full production semantics, complete data coverage, or business edge cases.

## Repository Structure (Anonymized Benchmark)

- Benchmark dictionary and examples: benchmark/analyse
- Benchmark schema descriptors: benchmark/analyse/dico/schema
- Backend DB seed and changelog: back/src/main/resources/db

## Prerequisites

To run the prototype end to end, make sure the following tools are available locally:

- Docker with Docker Compose support
- Python 3
- `PyYAML` for the benchmark pipeline (`python3 -m pip install pyyaml`)

Additional prerequisites for optional backend checks:

- Java 21
- Maven 3.9+

Environment expectations:

- the local ports `5433` (PostgreSQL) and `9080` (Keycloak) must be available
- `./run.sh` is intended to be launched from the repository root in a Unix-like shell

Optional for formal work on the Event-B models:

- an Event-B toolchain such as Rodin if you want to inspect or discharge proof obligations from the `eventB` folder

## How To Run

### 1. Run the backend stack

From the repository root:

```bash
./run.sh
```

This initializes PostgreSQL and Keycloak, and applies the minimal anonymized database setup.

### 2. Run the benchmark pipeline

```bash
cd benchmark
python3 main.py
```

Expected outputs include:
- table_score.csv
- columns_score.csv
- table_details.csv
- columns_details.csv

### 3. Compile backend only (optional quick check)

```bash
cd back
mvn -q -DskipTests compile
```

## Formal Proof Roadmap

A formal proof layer will be added incrementally to this project.

Planned direction:
- formalization of SQL safety/security invariants
- refinement-style linking between NL intent, SQL generation constraints, and executable checks
- proof artifacts integrated alongside benchmark scenarios

This section will evolve as proof models and machine-checkable artifacts are introduced.

## Event-B Folder

The Event-B assets are located in [eventB](eventB).

This folder contains the formal modeling and proof artifacts used to represent SQL safety and authorization reasoning as a refinement chain.

### Current Event-B Scope

The model is organized in incremental levels, for example:
- M0: initialization context
- M1: query-level abstractions
- M2: database-level abstractions
- M3: condition/filter constraints
- M4: join constraints
- M5: authorization constraints

You will also find dedicated test contexts (for valid and invalid cases), such as dangerous patterns, missing metadata, or unauthorized data access scenarios.

### Event-B File Types (high level)

Common files in this repository include:
- context files (`.bcc`, `.buc`)
- machine files (`.bcm`, `.bum`)
- proof obligation and project metadata files (`.bpo`, `.bpr`, `.bps`)

These are generated/managed by Event-B tooling (typically Rodin platform workflows).

### Recommended Workflow

1. Use benchmark and SQL scenarios in [benchmark/analyse](benchmark/analyse) to define expected query behavior.
2. Encode or refine the corresponding invariants/events in [eventB](eventB).
3. Discharge proof obligations in your Event-B toolchain.
4. Cross-check executable behavior with backend/benchmark runs to ensure model-to-runtime consistency.

### Note About Reality and Modeling

The Event-B assets, like the anonymized data, represent a controlled and partial abstraction of production reality.
They are intended for formal reasoning and safety validation, not as a full one-to-one business model.
