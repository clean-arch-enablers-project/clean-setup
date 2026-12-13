<p align="center">CAE Concept</p>

---

<br>

### Clean Setup

An application often needs the same operational behavior around many business operations: checking input, evaluating access, reusing results, recording logs, collecting measurements, and reporting failures. Those behaviors need configuration, such as a log format, a destination for measurements, or a threshold for reporting slow operations.

The separate [Clean Autofeatures](https://github.com/clean-arch-enablers-project/clean-autofeatures/blob/feature/hello-world/concept/README.md) concept provides reusable components for those behaviors. **Clean Setup** defines how an application selects those autofeature components, supplies their settings and integrations, and makes the configured autofeatures available to workflows.

A **workflow** is a sequence of work performed toward an outcome. For example, a ***View Product*** workflow may record how long it took and whether it succeeded. Clean Setup lets the application configure that logging and measurement behavior once, then reuse the configuration across participating workflows.

<br>

#### Shared Configuration Sources

Clean Setup also lets an application configure the provider chain used by [Clean Env Vars](https://github.com/clean-arch-enablers-project/clean-env-vars/blob/feature/hello-world/concept/README.md). The process environment always comes first. At startup, the application registers the additional sources it needs in fallback order. Finishing this setup section automatically locks registration for the lifetime of the chain.

Configure the chain before reading values that determine other startup settings. For example, an application can register a secrets manager and a properties file, then read a logging flag to configure Autolog. Clean Env Vars handles lookup and conversion. Locking the chain fixes which providers participate while allowing their values to change.

Configuring providers enables no workflow hooks. The same chain serves application code and autofeature setup.

<br>

#### What an Autofeature Needs

Configuring an autofeature involves three choices:

- **Autofeature component:** the reusable behavior to include, such as autolog for generating log content.
- **Autofeature parameters:** the values controlling that behavior, such as whether the log content uses plain text or a structured format.
- **Autofeature integrations:** the application-supplied components used to retrieve information or send generated outputs, such as a writer that sends log content to a logging destination.

For example, selecting autolog makes log generation available, choosing a structured format determines the log content's representation, and registering a log writer determines where that content goes. Clean Setup brings those choices together into a configured autofeature component.

<br>

#### Parameters and Integrations

Each autofeature needs settings appropriate to its responsibility. Common setup choices include:

- **Autolog:** log format, input/output inclusion, sensitive-field handling, stack-trace settings, and the writer that receives generated log content.
- **Autometrics:** subscribers that receive generated measurements and forward them to monitoring systems.
- **Autonotify:** the conditions that generate notifications, such as slow execution or selected failures, and the subscribers that deliver those notifications.
- **Autoauth:** integrations that retrieve the authorization information needed to evaluate access.
- **Autocache:** a cache-storage client that retrieves and stores reusable results, using local storage or a remote cache service.

A **writer** sends generated content to a destination. A **subscriber** receives generated objects, such as measurements or notifications, and performs the application's chosen handling. The autofeature component produces the output; its registered integration handles the destination-specific work.

Application code can supply autofeature parameter values directly or obtain them through [Clean Env Vars](https://github.com/clean-arch-enablers-project/clean-env-vars/blob/feature/hello-world/concept/README.md), the separate concept for resolving named configuration values. Registered integrations can also use [lazy initialization](https://github.com/clean-arch-enablers-project/clean-initializers/blob/feature/hello-world/concept/README.md), which defers their creation until first access.

Together, autofeature parameters describe the selected behavior, and autofeature integrations connect that behavior to the application's chosen information sources and destinations.

<br>

#### Autofeature Registry

Clean Setup makes selected global hooks available through an **autofeature registry**. These hooks accept the workflow's execution context and run at the appropriate workflow boundary. Clean Setup can also supply shared integrations for features whose participation is declared by individual units.

A **use case** expresses an application capability as a workflow. Its execution lifecycle invokes the global hooks and applies per-unit autofeatures where the current unit declares them. A **unit** is an execution boundary such as the use case itself or a port call made within it. [Clean Use Cases](https://github.com/clean-arch-enablers-project/clean-use-cases/blob/feature/hello-world/concept/README.md)

```mermaid
%%{init: {'theme': 'dark', 'themeVariables': {'lineColor': '#ffffff', 'edgeLabelBackground': '#000000', 'primaryTextColor': '#ffffff'}}}%%
flowchart TD
    components["<b>Selected autofeature components</b><br/>Reusable operational behaviors"] --> setup["<b>Clean Setup</b><br/>Registers and configures autofeatures"]
    parameters["<b>Autofeature parameters</b><br/>Formats, thresholds, and processing settings"] --> setup
    integrations["<b>Autofeature integrations</b><br/>Writers, subscribers, and retrieval clients"] --> setup
    setup -->|Enables global hooks| registry["<b>Autofeature registry</b><br/>Execution-context hooks"]
    setup -->|Supplies shared settings| workflow["<b>Workflow lifecycle</b><br/>Invokes hooks and applies unit declarations"]
    workflow -->|Uses| registry

    classDef default fill:#000000,stroke:#ffffff,color:#ffffff
```

<br>

#### When Autofeatures Participate

An autofeature's timing is relative to the boundary where it runs. A cache lookup before a port call happens during the enclosing use case.

| Autofeature | Timing | Execution boundary | Enablement |
| --- | --- | --- | --- |
| Autoverify | Before the action | Use case | Global |
| Autoauth | Before the action | Use case | Per use case |
| Autocache | Look up before the action and store a successful result after a miss | Use case or port | Per unit |
| Autoretry | Run the action again after an eligible failure | Use case or port | Per unit |
| Autolog, autometrics, autonotify | After recording the outcome | Use case | Global |

The Java setup area for Autocache is a placeholder. [Java implementation](../implementations/java/README.md)

<br>

#### Shared Settings and Workflow Requirements

Some autofeature information is shared by the application, while other information describes the requirements of a particular workflow. Clean Setup provides the shared components, parameters, and integrations. Declarations on application operations specify the requirements those autofeature components interpret.

For example, setup can supply Autoauth with a role retriever, while a particular use case declares its authorization requirements. Setup can also register an Autoretry subscriber, while each unit declares the conditions under which it retries.

The separate [Clean Ontology](https://github.com/clean-arch-enablers-project/clean-ontology/blob/feature/hello-world/concept/README.md) concept describes capability meaning and authorization-related declarations. [Clean Autofeatures](https://github.com/clean-arch-enablers-project/clean-autofeatures/blob/feature/hello-world/concept/README.md) describes how autofeature components interpret their relevant declarations. Clean Setup supplies the shared configuration those components use.

<br>

#### Execution Information and Processing Settings

When a workflow runs, its [execution context](https://github.com/clean-arch-enablers-project/clean-execution-context/blob/feature/hello-world/concept/README.md) records information about that particular execution, including timing, outcome, and participating operations. Post-run autofeatures use the completed execution information to generate their outputs.

The log writer registered through setup can serve many workflow executions, while each execution produces its own log content. Shared autofeature configuration and execution-specific information therefore have different lifetimes.

Clean Setup can select synchronous or asynchronous delivery. For example, synchronous log writing keeps the workflow waiting until the write completes. Asynchronous log writing submits that work to an executor. The Java repository returns the post-execution hooks in a fixed order, and the workflow lifecycle determines how hook failures affect completion.

The application defines who closes registered integrations and how pending background work is handled during shutdown.

<br>

#### Direct Configuration and Readiness

Application code can register autofeatures and supply their parameters and integrations directly through the setup APIs. A script, command-line application, or web application can establish autofeature configuration without requiring a dependency injection container.

Before workflows use the configured registry, the application checks that the selected autofeatures have their required parameters and integrations. A selected logging component without its required writer is a configuration problem. Configuration failures preserve their causes through appropriate [mapped exceptions](https://github.com/clean-arch-enablers-project/clean-mapped-exceptions/blob/feature/hello-world/concept/README.md).

Establishing the autofeature configuration before workflows begin using it gives participating workflows a consistent setup. If the application supports changing that configuration during execution, it must define when those changes become visible to the workflows already running.

<br>

#### A Shared Autofeature Setup

Together, global hooks, shared integrations, and unit declarations determine the operational behavior applied around business work.

Clean Setup therefore gives autofeature configuration a clear home, allowing workflows to reuse consistent operational settings while keeping each workflow's business work and execution information separate.

<br>
<br>

---

<p align="center">clean software, made easy.</p>
