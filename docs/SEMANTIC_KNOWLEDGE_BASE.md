# Semantic Knowledge Base — Design and Rollout

**Status:** Approved design; implementation is incremental and remains subject to PR review, CI, and real-device validation.
**Scope:** Phase 2 semantic understanding only. This does not authorize task execution, clicking, ad interaction, account changes, purchases, or external navigation.

## 1. Goal

Replace scattered, hard-coded vocabulary as the sole source of meaning with a versioned, local-first semantic knowledge base (SKB). The SKB helps interpret labels and phrases across Arabic, French, and English. It is evidence for classification, not proof that an element is interactive or that a task can be executed.

## 2. Architecture

1. **Curated MiniApp domain lexicon (authoritative for supported task concepts):** reviewed concepts, labels, inflections, aliases, language, domain, intent, risk, ambiguity notes, and provenance.
2. **External lexical resources (advisory):** selected, license-audited extracts from Open Multilingual Wordnet (OMW) and, only if needed, ConceptNet. External resources may suggest synonyms or concept relations; they never directly authorize an action or override reviewed domain rules.
3. **Runtime resolver (offline):** normalizes text and looks up exact phrases/aliases and concept IDs locally. No network request is required during inspection.
4. **Evidence and review queue:** unknown or ambiguous phrases remain UNKNOWN/AMBIGUOUS and may be proposed for review; they are not silently promoted into the trusted lexicon.
5. **Versioned data pipeline:** source/version/license manifest, reproducible extraction, deterministic output, checksums, and rollback to the previous dictionary version.

## 3. Concept record contract

Each curated concept must include:
- stable `concept_id`;
- canonical meaning and supported intent;
- language-tagged labels, variants, inflections, and phrase aliases;
- domain and context constraints;
- risk classification and required approval level;
- ambiguity/negative examples where a phrase has multiple meanings;
- provenance (source, source version, source license, retrieval date, review status);
- confidence policy. Confidence is an explainable heuristic score, never described as a calibrated probability unless separately validated.

A surface form may map to multiple candidate concepts. The resolver must preserve ambiguity rather than force a single meaning.

## 4. Separation of evidence

The classifier must keep these dimensions independent:
- **Lexical meaning:** what a phrase may mean.
- **Semantic intent:** the likely task/action concept.
- **UI role:** button, link, text, input, checkable, or unknown, based on Android metadata.
- **Interactivity:** Android's explicit clickable/focusable/action evidence; a word or role name alone is insufficient.
- **Context relation:** title, description, card/container, and action association must be structurally supported. Proximity alone is weak evidence and must not silently establish parent-child relationships.
- **Execution capability and outcome:** out of scope for this Phase 2 increment.

## 5. Initial concept coverage

The first reviewed domain set should cover:
- navigation and destinations;
- watch-ad / advertisement / completion / close terminology;
- Telegram channel join / subscribe;
- daily check-in / attendance;
- claim / collect reward;
- activation and promo-code actions;
- search, submit, continue, cancel, back, close;
- purchase, exchange, transfer/withdrawal, delete, share, and authentication as sensitive or review-required concepts.

Terms such as French `Pointer`, `Activer`, `Récupérer`, `Échanger`, `Commander`, and `Tirage au sort` require phrase- and context-aware entries. A matching phrase must never be enough to mark Android clickability.

## 6. External resource selection and licensing

### Open Multilingual Wordnet (OMW)

OMW is the preferred candidate for multilingual lexical relations. Its project overview describes 60 wordnets across 49 languages and explicitly says that individual wordnet projects have their own licenses; the index must be checked per package. Arabic WordNet and French/English resources must be assessed separately before extraction or redistribution. Do not assume one umbrella license covers every constituent dataset.

### ConceptNet

ConceptNet is a possible later source for broad commonsense relations, not a primary verb/intent dictionary. Before use, audit the exact data/API terms, attribution, share-alike obligations, version, and whether the required subset is suitable for redistribution in an Android APK.

### Policy

No external dataset is bundled until its exact source package, version, license, attribution, size, and redistribution terms are recorded and reviewed. Do not ship a full multi-language corpus by default. Prefer a small reviewed extraction relevant to Mini App task language.

## 7. Offline, privacy, and performance

- Runtime lookup is local and deterministic.
- No screen text, accessibility tree, account information, or user content is uploaded to a lexical provider.
- No runtime dependency on an external API or internet connectivity.
- Bound dictionary size, phrase length, candidate count, and lookup work.
- Keep dictionary data separate from application code so it can be updated and rolled back safely.
- Reject malformed, duplicate-conflicting, unversioned, or checksum-invalid data.

## 8. Rollout increments

1. **Foundation:** define schema, provenance/license manifest, normalization contract, resolver API, and tests; do not alter inspection or action behavior.
2. **Curated lexicon:** add a small reviewed Arabic/French/English set based on observed samples and simple-task vocabulary; test aliases, ambiguity, negatives, and language detection.
3. **OMW audit and extraction:** choose exact Arabic/French/English packages only after per-package license review; import only useful concepts with attribution.
4. **Classifier integration:** use SKB candidates as lexical evidence while retaining independent Android role/clickability and structural-context checks.
5. **Validation:** run regression corpus, measure false-positive/false-negative rates, verify deterministic offline behavior, inspect APK size/startup, and conduct Android Telegram Mini App tests.

Each increment is a separate minimal PR or a clearly isolated commit series, with ODRCA-Plus risk analysis and CI on the exact final PR head. No phase is marked complete without evidence and user approval.

## 9. Acceptance criteria

- Identical normalized input and dictionary version produce identical candidates.
- Arabic, French, and English labels have language-aware tests, including short/ambiguous phrases.
- Polysemous labels return multiple candidates or UNKNOWN when context is insufficient.
- Lexical matches never set `clickable=true`.
- Context cannot be inferred solely from adjacency when structure is unavailable.
- Sensitive concepts remain review-required regardless of a high lexical score.
- Runtime works offline and does not send inspection content externally.
- Every bundled third-party dataset has exact provenance, license, attribution, version, checksum, and reproducible extraction record.
- Regression tests cover all observed user samples and counterexamples.
- CI passes on the exact final SHA; Android device validation is separately recorded.

## 10. Explicit non-goals

This work does not implement ad viewing, automatic closing, Telegram subscriptions, task execution, multiple-primary-app orchestration, YouTube/browser automation, OCR, screenshots, or network-based semantic inference.
