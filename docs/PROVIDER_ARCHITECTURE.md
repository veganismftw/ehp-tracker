# Future EHP Provider Architecture

Status: research and design note only. Nothing in this document is connected to
the running plugin.

Research date: 15 August 2026.

## Recommendation

Do not make TempleOSRS, EHP.gg, or a scraped web page the plugin's live source
of truth. The professional design is a **local-first calculation engine backed
by immutable, versioned model snapshots**, with provider-specific adapters and
an optional asynchronous solver service for calculations that genuinely need a
global optimization model.

This preserves the current plugin's strongest privacy property: during normal
use, XP, playtime, account mode, RuneScape name, and IP-derived metadata do not
leave the computer.

TempleOSRS and EHP.gg should not be treated as interchangeable rate providers:

| Source model | Natural output | Important semantics |
| --- | --- | --- |
| TempleOSRS-style EHP table | Piecewise skill rate snapshot and traditional EHP evaluation | Breakpoints, interpolation, banked-XP attribution, zero-time rows, game-mode-specific rules |
| EHP.gg-style global solver | Account-specific optimal plan | Methods, resource flows, travel, multiskilling, preferences, time gates, Slayer task probabilities, and reconciliation |

A global optimum from a linear program is optimal **for the encoded model and
inputs**. It does not prove that the method data, attribution rules, drop data,
or real-world execution assumptions are correct. Solver optimality and model
validity therefore need separate reporting and tests.

## Target architecture

```mermaid
flowchart TD
    A["Provider adapters"] --> B["Normalize and validate"]
    B --> C["Immutable model registry"]
    C --> D["Pure local calculator"]
    C --> E["Optional async solver"]
    D --> F["RuneLite UI"]
    E --> F
```

### 1. Provider adapters

Each upstream source gets a narrow adapter. The rest of the system never
depends directly on Temple page markup or an EHP.gg response shape.

An adapter declares its capabilities, for example:

- `RATE_TABLE_SNAPSHOT`
- `TRADITIONAL_EHP_EVALUATION`
- `OPTIMAL_PLAN_SOLVE`
- `BANKED_XP_MODEL`
- `METHOD_EXPLANATIONS`

The adapter also identifies the provider, methodology, upstream revision,
retrieval time, licence/permission basis, and known limitations. A provider
must not silently gain a capability just because an undocumented endpoint
happens to return useful data.

As of the research date, TempleOSRS publishes its EHP pages and documents an
EHB rate API, but its public API documentation does not document an EHP
rate-table endpoint. EHP.gg publicly describes a method-based engine, but no
stable, versioned public API contract was found. Integration should therefore
wait for an explicit provider contract or permission rather than depend on
runtime HTML scraping or internal application endpoints.

### 2. Canonical model, not a lowest-common-denominator rate

Use separate versioned document types:

- `RateTableSnapshot`: skill, game mode, XP interval, XP/hour, interpolation
  rule, method description, special attribution rule, and source reference.
- `MethodCatalogueSnapshot`: method prerequisites, duration, XP outputs,
  resource inputs/outputs, travel, stochastic outputs, compatible concurrent
  methods, and time-gate pools.
- `AccountState`: XP, account mode, optional bank/resources, unlocks, and
  explicitly supplied preferences.
- `TraditionalEhpResult`: EHP by skill, total EHP, rate-table snapshot ID, and
  warnings.
- `OptimalPlanResult`: objective value, selected methods, resource flows,
  shadow/constraint information where useful, solver status, reconciliation
  result, and warnings.

Every result carries a `methodology` field. A UI must never label an optimized
plan value and a traditional rate-table value as the same undifferentiated
"EHP" metric.

### 3. Immutable model registry

Every accepted model snapshot should be append-only and addressable by a
cryptographic digest. Recommended metadata:

| Field | Purpose |
| --- | --- |
| `snapshotId` | Stable internal identifier |
| `provider` and `methodology` | Defines whose rules and which EHP concept apply |
| `schemaVersion` | Allows safe migrations |
| `upstreamRevision` and `effectiveAt` | Identifies the source state |
| `retrievedAt` | Records ingestion time without pretending it is the effective date |
| `contentSha256` | Detects modification and enables reproducibility |
| `generatorVersion` | Reproduces normalization |
| `solverVersion` and parameters | Reproduces optimized plans |
| `validationReportId` | Links the accepted artifact to its evidence |
| `supersedes` | Makes change history explicit |

This follows the information-systems idea of provenance: record the entities,
activities, and agents involved in producing an artifact so its reliability can
be assessed. The W3C PROV model is an appropriate vocabulary for this lineage.
The FAIR principles are also useful here: model data and the workflows that
produce it should be findable, accessible under a stated policy,
interoperable, and reusable.

Each snapshot should ship with a short **model card** and **data sheet** that
state intended use, source data, evaluation coverage, known omissions,
assumptions, change history, and maintainer. This adapts the transparent
reporting patterns proposed by Mitchell et al. and Gebru et al.; it does not
imply that the optimization model is machine learning.

### 4. Pure deterministic local core

The RuneLite plugin should contain a pure calculation boundary:

`ModelSnapshot + AccountState + Preferences -> CalculationResult`

The calculation layer should have no HTTP client and no UI dependencies. Given
the same canonical input, snapshot digest, solver version, and parameters, it
must return the same result. Results should expose their full provenance rather
than just a floating-point total.

Bundle the latest reviewed snapshot in each Plugin Hub release. The plugin
must fall back to that last-known-good snapshot if any optional update path
fails. A bad or unavailable provider must never prevent session tracking.

### 5. Controlled ingestion and publication

Fetching and normalization belong in a maintainer pipeline, not the RuneLite
runtime:

1. Retrieve an upstream revision in a controlled job.
2. Preserve the raw input and its digest where the provider permits it.
3. Normalize into the canonical schema.
4. Validate JSON structure and domain invariants.
5. Compare against the previous snapshot and produce a human-readable diff.
6. Run golden-account, boundary, resource-conservation, and regression tests.
7. Require review for material method or attribution changes.
8. Sign/attest the accepted artifact and publish it immutably.
9. Update the plugin's bundled snapshot through the ordinary reviewed release.

Use JSON Schema for data validation and OpenAPI for any HTTP boundary. Attach
software-supply-chain provenance to published artifacts; SLSA defines
provenance as verifiable information about where, when, and how an artifact was
produced.

### 6. Optional solver service

A complete EHP.gg-style global model may be too large and computationally
expensive for a RuneLite sidebar. If remote solving is later justified, make it
an explicit, optional job service rather than a synchronous "get rate" call:

```text
POST /v1/solve-jobs
GET  /v1/solve-jobs/{jobId}
DELETE /v1/solve-jobs/{jobId}
GET  /v1/model-snapshots/{snapshotId}
```

`POST` should accept a pinned `snapshotId`, account state, preferences, and an
idempotency key. The response should immediately return a job ID and input
digest. The completed result should include:

- objective and units;
- feasibility/optimality status and numerical tolerances;
- solver name, version, algorithm, and deterministic parameters;
- method/resource plan;
- Markov/Slayer evaluation output and reconciliation delta;
- source/model snapshot digest;
- warnings and unsupported inputs;
- expiry/deletion time.

HiGHS is a credible open-source implementation candidate for LP/MIP work, but
the architecture should not bind the domain model to one solver. Keep Slayer's
Markov-chain evaluator and reconciliation as separately versioned components.
This makes it possible to distinguish a change in method data from a change in
optimization or simulation behaviour.

### 7. Validation strategy

Validation needs more than "the solver returned optimal":

- **Schema tests:** all documents validate; units and enum values are explicit.
- **Domain invariants:** non-negative time/XP, valid intervals, no unexplained
  resource creation, and no overlapping contradictory rate segments.
- **Boundary tests:** exact XP before, at, and after every breakpoint.
- **Golden accounts:** reviewed fixtures for every supported game mode.
- **Metamorphic tests:** more starting XP cannot increase remaining XP;
  removing a permissible method cannot improve the optimum.
- **Conservation tests:** inputs, outputs, drops, and bank balances reconcile.
- **Differential tests:** compare new and previous snapshots and, when terms
  are genuinely equivalent, compare providers.
- **Sensitivity tests:** report when tiny rate changes cause a different but
  near-tied method plan.
- **Reconciliation tests:** publish the LP-to-Slayer-engine delta rather than
  hiding it.
- **Manual review:** method descriptions, attribution rules, and large
  objective changes require domain review.

### 8. Privacy modes

| Mode | Network from RuneLite | Privacy position | Recommendation |
| --- | --- | --- | --- |
| Bundled snapshot | None | No provider sees IP, RSN, XP, bank, or playtime | Default |
| Manual snapshot import | None | User obtains/imports a signed file separately | Best optional update path for strict privacy |
| Explicit snapshot download | Provider/CDN sees connection metadata | No account state needs to be sent | Optional, clearly disclosed |
| Remote personalized solve | Service sees connection metadata and submitted state | Highest privacy cost | Opt-in only; minimize and delete data |
| Oblivious HTTP solve | Relay sees connection; gateway sees encrypted request content | Reduces linkability under its trust model, but adds major complexity | Future research, not an initial feature |

Any normal HTTPS request reveals the user's public IP and timing metadata to
the destination or its hosting/CDN providers. A proxy merely changes who is
trusted. Oblivious HTTP (RFC 9458) separates a relay from a gateway to limit
linkage, but it does not make the entire system trustless and is disproportionate
for an initial RuneLite feature.

If the plugin ever contacts a third-party service, RuneLite currently requires
a warning on the plugin or the configuration option explaining what data is
sent. The privacy design should go further:

- keep offline calculation as the default;
- require a deliberate opt-in before the first request;
- do not send a RuneScape name when XP/resource state is sufficient;
- never log request bodies;
- retain inputs only for the running job, then delete them;
- publish the retention policy and subprocessors/CDN exposure;
- allow an export-only/manual-import workflow;
- show the exact provider, snapshot, and data categories before submission.

The NIST Privacy Framework is a suitable process framework for identifying and
managing these risks across the full data lifecycle.

## Staged roadmap

1. **Current local trial:** keep lifetime EHP explicitly estimated and entirely
   offline.
2. **Canonical schema:** model all Temple breakpoints, interpolation, BXP, and
   special functions; add provenance and golden fixtures.
3. **Reproducible snapshots:** build a reviewed ingestion pipeline and signed,
   immutable artifacts. Continue bundling snapshots with plugin releases.
4. **Provider interface:** publish adapter capability and result contracts.
   Integrate only through documented, permitted provider APIs.
5. **Local comparison UI:** let a user deliberately select a methodology and
   show the snapshot/method version and limitations.
6. **Optional remote solver:** only after a privacy threat model, provider
   agreement, retention design, RuneLite warning/review, and independent
   validation are complete.

## Key decisions to preserve

- Offline remains the default and always works.
- "Live" does not mean unversioned; every calculation pins an immutable model.
- Provider attribution and methodology are visible in every result.
- Traditional EHP and global optimal-plan hours are separate metric types.
- Solver optimality, simulation reconciliation, and real-world model accuracy
  are reported separately.
- No runtime scraping.
- No silent collection of RuneScape names, bank state, playtime, or telemetry.

## Sources

- [TempleOSRS API documentation](https://templeosrs.com/api_doc.php)
- [TempleOSRS EHP rate pages](https://www.templeosrs.com/efficiency/skilling.php)
- [TempleOSRS EHP explanation](https://templeosrs.com/faq.php)
- [EHP.gg planner](https://ehp.gg/)
- [RuneLite: Information about the Plugin Hub](https://github.com/runelite/runelite/wiki/Information-about-the-Plugin-Hub)
- [W3C PROV overview](https://www.w3.org/TR/prov-overview/)
- [FAIR Guiding Principles](https://www.nature.com/articles/sdata201618)
- [JSON Schema 2020-12](https://json-schema.org/specification)
- [OpenAPI Specification](https://spec.openapis.org/oas/latest.html)
- [NIST Privacy Framework](https://www.nist.gov/privacy-framework)
- [RFC 9458: Oblivious HTTP](https://www.rfc-editor.org/rfc/rfc9458.html)
- [SLSA provenance](https://slsa.dev/provenance)
- [HiGHS linear optimization software](https://highs.dev/)
- [Datasheets for Datasets](https://dl.acm.org/doi/10.1145/3458723)
- [Model Cards for Model Reporting](https://dl.acm.org/doi/10.1145/3287560.3287596)
