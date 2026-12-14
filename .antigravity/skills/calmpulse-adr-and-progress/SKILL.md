---
name: calmpulse-adr-and-progress
description: >-
  Maintains CalmPulse project documentation (docs/DECISIONS.md, docs/PROGRESS.md,
  and docs/design/figma-reference.md) after significant changes or feature work.
  Use this skill at the end of every non-trivial implementation, architecture
  change, or bugfix task in CalmPulse.
---

# CalmPulse ADR & Progress Sync

Per `CLAUDE.md`, after any significant code change, feature implementation, or architectural decision in CalmPulse, automatically update `docs/DECISIONS.md` and `docs/PROGRESS.md` in the repository root (`../docs/` when working inside `CalmPulseApp/`).

## Steps

1. **Append a New ADR to `docs/DECISIONS.md`**:
   - Read the tail of `docs/DECISIONS.md` to find the highest existing `ADR-NNN` number and increment by 1.
   - Write the new entry in **Polish** using the exact project format:
     ```markdown
     ## ADR-NNN: <Krótki tytuł decyzji>
     - **Status:** Zaakceptowana
     - **Data:** YYYY-MM-DD
     - **Kontekst:** <Dlaczego podjęto decyzję / jaki problem rozwiązuje>
     - **Decyzja:** <Konkretne rozwiązanie, nazwy kluczowych klas/komponentów>
     - **Konsekwencje:** <Kompromisy, ograniczenia, co zostaje na później>
     ```
   - If tests uncovered and fixed bugs, record them clearly (as in ADR-012).
   - If the new ADR supersedes or modifies an earlier ADR, state that in `Status` (e.g., `Zaakceptowana (zastępuje część ADR-004...)`).

2. **Update `docs/PROGRESS.md`**:
   - Update `**Aktualny stan:**` and `**Następny krok:**` at the top of the file.
   - Mark completed MVP checklist items `[x]`, add sub-items if scope changed, and update the `## Testy` section if test counts or coverage changed.

3. **Sync Visual Reference (When UI/Flow Changes)**:
   - Check `docs/design/figma-reference.md` ("Różnice względem obecnego kodu") and update if a previously missing screen, flow, or control (e.g., `Before breathing`, `Sensitivity`, `Breathing`) is now implemented or intentionally changed.

4. **Check Conventions**:
   - Documentation and user responses in Polish; code identifiers and code comments in English.
   - Verify no unverified claims or unexecuted test counts are written into the docs.
