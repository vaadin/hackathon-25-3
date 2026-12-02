# Feedback for the Vaadin teams: 25.4

Everything found while moving this application to 25.4.0-rc1, and while adopting what 25.4 adds, that a Vaadin team could act on. Same rules as `FEEDBACK-25.3.md`: one row per finding, what was expected, what happened, what we did instead, and where the workaround lives. A fixed row is marked fixed, never deleted. **What happens to these** in `FEEDBACK-25.3.md` applies here unchanged: one issue per finding, in the repository that owns the thing, with the smallest reproduction.

A row from `FEEDBACK-25.3.md` that is still true on 25.4.0-rc1 stays there, with a note that it was rechecked. This file is for what is new.

The first three rows were found while writing the migration specification, by comparing the rc1 release notes and the documentation, indexed from 25.4.0-beta3, with the rc1 artifacts on Maven Central.

## Missing or absent APIs

| Finding | Expected | Actual in 25.4.0-rc1 | What we did | Where |
| --- | --- | --- | --- | --- |
| A menu group cannot be a label | `@Menu(parent = ...)` able to name a group that is not a view, or a way to declare one, so that a side navigation with headings such as Operations and Administration comes from the route tree like the rest | `parent` is a `Class<? extends Component>` naming a view with a menu entry. A group with no landing page cannot be expressed, so its children become root entries | The labels stay hand built and the tree is placed under them | `base/ui/MainLayout.java`, feature 18 |
| A form filled partly by our own tools cannot mark those fields as the assistant's work | `FormAiController.restoreFieldSource(field, source)`, or something like it, so an application whose tools write fields the controller did not discover can say where a value came from | Removed in 25.4. The controller's public API has `getFieldSource` and no way to set one, and the 25.4 page says so: a form rebuilt from application data "starts without marks and sources. The controller has no API for putting them back". On 25.3 the call remembered the source and drew no marker, which is the row in `FEEDBACK-25.3.md` | The code that marked the order lines and the pickup slot, and the two tests that described what it did, are gone. Fields our tools write are not marked | `assistant/ui/PhoneOrderView.java`, `assistant/OrderLineTool.java` |

## Documentation and release notes that disagree with the release

| Topic | What is written | What rc1 has |
| --- | --- | --- |
| Spring Boot version | The upgrade guide and the primer say Spring Boot 4.1 or later | `flow-project-25.4.0-rc1.pom` sets `spring.boot.version` 4.2.0, and the rc1 release notes say 4.2 is the supported version |
| Content Security Policy property | The rc1 release notes say `vaadin.csp=warn` | The Spring configuration metadata in `vaadin-spring-25.4.0-rc1.jar` declares `vaadin.content-security-policy`, typed `ContentSecurityPolicyMode`, values `off`, `warn`, `strict`, default `off`. `vaadin.csp` is not a property. The servlet parameter is `contentSecurityPolicy` |
| Opening a download in a new tab | The rc1 release notes name `OpenInNewTab.onClick()` | No public class of that name. `com.vaadin.flow.component.trigger.internal.OpenInNewTabAction` is internal. The public API is `Download.onClick(component, handler, DownloadTarget.NEW_TAB)` |

## Bugs

| Finding | Expected | Actual | Workaround | Where |
| --- | --- | --- | --- | --- |

## Behaviour that surprised us

| Finding | Detail | What we did |
| --- | --- | --- |
| The `aiComponents` flag no longer exists | The upgrade guide and the feature flag page, indexed from beta3, still list `aiComponents` as the flag the AI components need. In rc1 no module contributes it and nothing in the AI jars reads it, so the components work without it. Browserless refuses it outright: `FeatureFlags.setEnabled("aiComponents", ...)` throws `Unknown Vaadin feature flag`, which is how we found out | Removed from `vaadin-featureflags.properties` and `RequiredFeatures`. The only flag left there is `copilotExperimentalFeatures` |
| `AiController.onRequest()` takes an event | It is `onRequest(RequestListener.RequestEvent)` in 25.4, with the user message, its id and the attachments. The upgrade guide lists the class renames and not this signature, so a controller of one's own stops compiling with "method does not override" | `assistant/Controllers.java` passes the event on |
| `ComponentQuery.atIndex` counts from one | `first()` is deprecated for removal, and its javadoc says to use `single()` or "`atIndex(int)` with an explicit index". The obvious replacement, `atIndex(0)`, throws `Index must be greater than zero, but was 0`: the index is one based, unlike every other index in Java and in the same library's `GridTester.getRow(int)` | Every `first()` became `atIndex(1)` in eleven tests |
| A persistent notification breaks the browserless teardown | From 25.4 the browserless teardown destroys the session and drains it. A `Notification` with duration 0 that is still open is detached as the UI is removed, and its `onDetach` calls `UI.beforeClientResponse`, which throws because the component is no longer attached. The test fails after it has passed. The same `onDetach` is in 25.3; what is new is that the teardown reaches it. A real session expiry with such a toast open probably logs the same exception, not verified | `CheckoutBrowserlessTest` takes the toast off in an `@AfterEach` |
| `CrudI18n.createDefault()` is deprecated and a fresh `CrudI18n` has no confirmations | The deprecation says to create an instance and set only what is customised. `new CrudI18n()` has `getConfirm()` null, so setting the delete confirmation's title means building `Confirmations`, `Confirmation` and `Confirmation.Button` by hand, three objects for four strings | Built by hand in `ordering/ui/ClosureAdminView.java` and `people/ui/UserAdminView.java` |
| The Kotlin grid helpers are gone and nothing reads a whole row | `GridKt._getFormattedRow` went with the Kotlin extension functions, which the upgrade guide says. `GridTester` reads one cell at a time with `getCellText(row, column)`, where the column index counts hidden columns too, so a row as the user sees it is a loop that has to skip the hidden ones | A `formattedRow` helper in `GridAssistantBrowserlessTest` and `LocaleSwitchDerivedTextBrowserlessTest` |
| Disable on click and a signal bound enabled state exclude each other | `Button.setDisableOnClick(DisableOnClickMode.UNTIL_RESPONSE)` on a button whose `bindEnabled` is set throws "Binding the enabled state to a signal is not supported when disable on click is active", in the constructor of the view. The one button where a double click does the most harm, placing an order, is exactly the kind a signals first application binds to its form's validity | Place order keeps its binding and is not disabled on click. Save, Fill the form and Mark paid, which are not bound, use `UNTIL_RESPONSE` |
| The AI orchestrator already disables submit while it works | Not a problem, a note: 25.4's orchestrator disables the submit of the input it is given while a turn is processing, through an internal `SubmitDisabler`. Nothing in the AI pages says so, and an application that adds `MessageInput#setSubmitDisabled` of its own, as our specification planned, would be duplicating it | Nothing added |

## Tooling

| Finding | Detail | Workaround |
| --- | --- | --- |
| `install-dev-cli` is back on `vaadin-maven-plugin` | Fixed. The 25.3.0-beta1 workaround, declaring `flow-maven-plugin`, is removed from `pom.xml` | None |
