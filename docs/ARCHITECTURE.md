# ViewOwl architecture

ViewOwl is a modular Android app. The main flow uses the accessibility button
and inspector overlay; an optional floating lens is off by default. A dedicated
activity displays the full report.

| Layer | Modules | Responsibilities |
| --- | --- | --- |
| Domain | `:core:model` | Models, geometry, hit testing, layout analysis, and accessibility rules in pure Kotlin |
| Android adapters | `:core:data`, `:core:inspection` | Contracts, inspection state, package metadata, view capture, and export |
| Presentation | `:feature:home`, `:feature:inspector`, `:core:designsystem` | Compose, ViewModels, screen state, and shared components |
| Application entry points | `:app`, `:service` | Hilt, activities, the accessibility service, overlay lifecycle, and screenshots |

```mermaid
flowchart TD
    Entry["app and service"] --> Feature["feature:home / feature:inspector"]
    Entry --> Platform["core:data / core:inspection"]
    Feature --> Platform
    Feature --> Design["core:designsystem"]
    Feature --> Model["core:model"]
    Platform --> Model
```

The accessibility service captures the view tree and screenshot. Android
data is converted into an `InspectionSnapshot`. The overlay and full
report share these models. Layout inference and dp calculations belong to
the domain model. The inspection adapter handles JSON and ZIP export.

Repository contracts and implementations live in `:core:data`. Hilt
provides these contracts to the ViewModels, and the inspector uses the
export adapter directly. Consider splitting the contracts or adding use
cases when another adapter or workflow needs to share the logic.

The debug variant provides protected ADB entry points. The release variant
contains the production inspector and Android sharing flow. [GitHub
Actions](../.github/workflows/release.yml) builds releases. See the
[release guide](RELEASING.md) for the process.
