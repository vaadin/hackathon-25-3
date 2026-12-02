# Epic 17: Upgrade to Vaadin 25.4.0-rc1

**Goal:** the same application on 25.4.0-rc1, with every workaround that 25.4 makes unnecessary gone and every one that is still needed rechecked.
**Feature spec:** `specs/features/17-upgrade-25-4.md`
**Dependencies:** none. Epic 18 depends on this one.

---

### US-17.1: Versions and build

**Tasks:**
- [ ] `vaadin.version` 25.4.0-rc1, Spring Boot parent 4.2.0
- [ ] Remove `flow-maven-plugin`, install the dev loop with `mvn vaadin:install-dev-cli`
- [ ] Build the `observability`, `postgres` and `production` profiles once each
- [ ] `./mvnw verify` green on the default profile, offline, with no licence and no OpenAI key

**25.4 APIs:** none. Platform versions only.
**Verified by:** `StartupReportTest`, `SpecConsistencyTest`

---

### US-17.2: Feature flags

**Tasks:**
- [ ] Remove `breadcrumbsComponent` and `switchComponent` from `vaadin-featureflags.properties`, `RequiredFeatures` and the startup report
- [ ] Startup lists `aiComponents` and `copilotExperimentalFeatures` and nothing 25.4 removed

**Verified by:** `StartupReportTest`

---

### US-17.3: AI renames

**Tasks:**
- [ ] Rename every `AI` and `LLM` platform type to `Ai` and `Llm` in main, `src/ai/java` and tests
- [ ] `BakeryDatabase` implements `QueryExecutor` with the same guard rails
- [ ] Rename `LLMProviderFactory` and `SpringAIAssistantConfiguration` to follow the platform spelling
- [ ] Replace `AiOrchestrator.Builder#withTools(Object...)` if used, or record the deprecation in `FEEDBACK-25.4.md`
- [ ] `live-ai` tests pass against a real model once

**25.4 APIs:** `AiOrchestrator`, `LlmProvider`, `SpringAiLlmProvider`, `QueryExecutor`, `FormAiController`, `GridAiController`, `ChartAiController`.
**Verified by:** `BakeryDatabaseTest`, `FormFillingBrowserlessTest`, `GridAssistantBrowserlessTest`, `ChartAssistantBrowserlessTest`, `LiveAssistantTest`

---

### US-17.4: Deprecations and changed behaviour

**Tasks:**
- [ ] `ColumnChooser` on `setDynamicContentProvider`
- [ ] Invoice CSV export off the deprecated `DownloadEvent#setFileName` and `inline()`
- [ ] Grep proves no two way signal binding is missing a write callback
- [ ] Retest `SmokeIT` and `OrderDetailsBandIT` against Lit rendered grid cells
- [ ] Check the date part CSS against the new Date Picker parts
- [ ] Look at every `FormLayout` screen in both themes at 390 and 1280 pixels, wrap any button that moved into the label column

**Verified by:** `ColumnVisibilityBrowserlessTest`, `InvoiceExportBrowserlessTest`, `SmokeIT`, `OrderDetailsBandIT`

---

### US-17.5: Workarounds rechecked

**Tasks:**
- [ ] Every row of the recheck table in the feature document has its answer
- [ ] Delete the badge text CSS and run `BadgeTextIT`
- [ ] Mark every row that 25.4 fixed in `FEEDBACK-25.3.md` and `FEEDBACK-PLATFORM.md` as fixed in 25.4.0-rc1
- [ ] Every new finding is a row in `FEEDBACK-25.4.md`

**Verified by:** `BadgeTextIT`

---

### US-17.6: Words and tools

**Tasks:**
- [ ] Version strings in `CLAUDE.md`, `README.md`, `REPORT.md`, `DEMO.md`
- [ ] Documentation queries pinned to `vaadin_version: "25.4"` in `CLAUDE.md` and `.claude/commands/story/implement.md`
- [ ] Regenerate the dev loop skill files with the 25.4 install and measure `10-dev-loop.md` again
- [ ] `python3 vherd.py check`, push, and the v-herd build is up to date

**Verified by:** `SpecConsistencyTest`

---

## Left undone

Nothing has been started.

## Definition of Done

- [ ] Every acceptance criterion in `features/17-upgrade-25-4.md` is checked
- [ ] The suite that passed on 25.3.0-beta1 passes on 25.4.0-rc1 with no test weakened to get there
