# Feedback for the Vaadin teams: 25.4

Everything found while moving this application to 25.4.0-rc1, and while adopting what 25.4 adds, that a Vaadin team could act on. Same rules as `FEEDBACK-25.3.md`: one row per finding, what was expected, what happened, what we did instead, and where the workaround lives. A fixed row is marked fixed, never deleted. **What happens to these** in `FEEDBACK-25.3.md` applies here unchanged: one issue per finding, in the repository that owns the thing, with the smallest reproduction.

A row from `FEEDBACK-25.3.md` that is still true on 25.4.0-rc1 stays there, with a note that it was rechecked. This file is for what is new.

The first three rows were found while writing the migration specification, by comparing the rc1 release notes and the documentation, indexed from 25.4.0-beta3, with the rc1 artifacts on Maven Central.

## Missing or absent APIs

| Finding | Expected | Actual in 25.4.0-rc1 | What we did | Where |
| --- | --- | --- | --- | --- |
| A menu group cannot be a label | `@Menu(parent = ...)` able to name a group that is not a view, or a way to declare one, so that a side navigation with headings such as Operations and Administration comes from the route tree like the rest | `parent` is a `Class<? extends Component>` naming a view with a menu entry. A group with no landing page cannot be expressed, so its children become root entries | The labels stay hand built and the tree is placed under them | `base/ui/MainLayout.java`, feature 18 |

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

## Tooling

| Finding | Detail | Workaround |
| --- | --- | --- |
