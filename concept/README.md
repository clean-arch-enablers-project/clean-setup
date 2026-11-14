<p align="center">CAE Concept</p>

---

<br>

### Clean Setup

An application needs shared settings for its autofeatures: logging parameters, log writers, metric subscribers, notification criteria, and other autofeature integrations.

**Clean Setup** provides a place to supply and organize that autofeature configuration. The registered autofeature components, parameters, and integrations define the operational behavior available to the application's workflows.

For example, an application can register a log writer, supply metric subscribers, and choose the conditions that generate operational notifications. Those settings support workflow execution without being repeated inside each business operation.

<br>

#### Autofeature Setup and Workflow Assembly

Clean Setup and use-case assemblers have different responsibilities:

- **Clean Setup** supplies autofeature registrations, shared autofeature parameters, and autofeature integrations.
- **Use-case assemblers**, described by [Clean Use Cases](https://github.com/clean-arch-enablers-project/clean-use-cases/blob/feature/hello-world/concept/README.md), construct use cases and wire their dependency ports to selected adapters.

A **port** declares an operation a workflow needs, and an **adapter** implements that operation using a concrete technology. Choosing which adapter fulfills a particular port belongs to the assembler. Configuring the autofeatures that accompany workflow execution belongs to Clean Setup.

Taken together, setup and assembly keep shared autofeature configuration distinct from the construction of individual workflows. A workflow receives its business dependencies through assembly and its configured autofeature registry through Clean Setup.

```mermaid
%%{init: {'theme': 'dark', 'themeVariables': {'lineColor': '#ffffff', 'edgeLabelBackground': '#000000', 'primaryTextColor': '#ffffff'}}}%%
flowchart TD
    components["<b>Clean Autofeatures</b><br/>Reusable autofeature components"] -->|Provides components for registration| setup["<b>Clean Setup</b><br/>Registers and configures autofeatures"]
    parameters["<b>Autofeature parameters</b><br/>Formats, thresholds, and processing settings"] --> setup
    integrations["<b>Autofeature integrations</b><br/>Writers, subscribers, and retrieval clients"] --> setup
    setup -->|Composes| registry["<b>Autofeatures registry</b><br/>Configured autofeature components"]
    workflow["<b>Workflow lifecycle</b><br/>Invokes selected operational behavior"] -->|Uses| registry

    classDef default fill:#000000,stroke:#ffffff,color:#ffffff
```

<br>

#### Direct Configuration

Application code supplies the autofeature settings and integrations through the setup APIs. A script, command-line application, or web application can establish this configuration without requiring a dependency injection container.

A hosting framework or container may provide the autofeature values or integrations registered with setup. Clean Setup gives the application an explicit autofeature configuration surface independently of that hosting mechanism.

Autofeature setup is normally established before workflows begin accepting work. A workflow then uses the configured operational behavior rather than repeatedly registering writers, subscribers, or shared autofeature settings for each request.

<br>

#### Autofeature Parameters and Profiles

An **autofeature parameter** controls an autofeature's operational behavior, such as the log format, notification threshold, or synchronous processing mode. Business input instead describes the work requested by one caller.

A **configuration profile** selects environment-specific autofeature values. Profiles named ***Local*** and ***Production***, for example, may use different notification thresholds or logging settings. An autofeature parameter can have one value shared across profiles or different values for the selected profile. The active profile determines which configured value the autofeature uses.

Autofeature parameter values can be resolved through the separate [Clean Env Vars](https://github.com/clean-arch-enablers-project/clean-env-vars/blob/feature/hello-world/concept/README.md) concept. Its provider chain determines where a named value is found and how that value is converted. Clean Setup applies the resolved value to the selected autofeature's configuration.

<br>

#### Autofeature Registry

The separate [Clean Autofeatures](https://github.com/clean-arch-enablers-project/clean-autofeatures/blob/feature/hello-world/concept/README.md) concept provides reusable components for verification, authorization, caching, retry, logging, metrics, notifications, and documentation. Clean Setup selects the autofeature components to include, supplies their parameters and integrations, and composes the **autofeatures registry**.

The autofeatures registry is the collection of configured autofeature components available to workflow concepts such as [Clean Use Cases](https://github.com/clean-arch-enablers-project/clean-use-cases/blob/feature/hello-world/concept/README.md). The workflow lifecycle invokes the registered components at their participation phases:

| Phase | Autofeature components | Setup responsibility |
| --- | --- | --- |
| **Pre-run** | Autoverify, autoauth, autocache | Register the selected components and their validation, authorization, or cache integrations. |
| **During-run** | Autoretry | Make the retry component and its configuration available to interpret declared retry policies. |
| **Post-run** | Autolog, autometrics, autonotify | Supply output parameters, writers, subscribers, and notification criteria. |
| **During-delivery** | Autodoc | Supply documentation-generation configuration for software delivery. |

During-delivery refers to building and delivering the application. The other phases participate in individual workflow executions. Clean Setup provides the configuration; the workflow or delivery process invokes the corresponding autofeature components.

A **use-case registry**, described by [Clean Use Cases](https://github.com/clean-arch-enablers-project/clean-use-cases/blob/feature/hello-world/concept/README.md), instead identifies available application capabilities. Registering operational behavior with Clean Setup does not construct or register every use case that might use that behavior.

<br>

#### Parameters, Writers, and Subscribers

Autofeature configuration includes both behavior parameters and the integrations that carry out external work:

- **Autolog configuration** supplies a log writer and settings for log format, input/output inclusion, sensitive-field handling, and stack traces.
- **Autometrics configuration** supplies metric subscribers that receive generated measurements and forward them to monitoring destinations.
- **Autonotify configuration** supplies notification conditions, such as latency thresholds or selected failures, and subscribers that deliver generated notifications.
- **Autoauth configuration** supplies integrations that retrieve authorization information, including a default role retriever or an action-specific retriever.
- **Autocache configuration** supplies the cache-storage client and shared cache parameters. A registered client may use local storage or a remote service.

A **writer** sends generated content to a destination. A **subscriber** receives generated objects, such as measurements or notifications, and handles their delivery or storage. Autofeature implementations produce the content or objects; the registered integrations handle the destination-specific work.

Writers, subscribers, and other operational integrations can be supplied directly or through [lazy initialization](https://github.com/clean-arch-enablers-project/clean-initializers/blob/feature/hello-world/concept/README.md). Clean Setup records the configured integration; lazy initialization controls when that integration is created.

<br>

#### Shared Autofeature Settings and Capability Declarations

Shared autofeature settings and declarations on individual capabilities provide complementary information. Clean Setup supplies the registered autofeature components and their shared configuration. Input models, use cases, and ports declare the requirements that those autofeature components interpret.

Registering autoauth does not specify which permissions a capability requires. Registering a cache-storage client does not define the cache key for every operation. Supplying the autoretry component does not decide whether a particular port or use case should be retried.

[Clean Ontology](https://github.com/clean-arch-enablers-project/clean-ontology/blob/feature/hello-world/concept/README.md) defines capability meaning and authorization-related declarations. [Clean Autofeatures](https://github.com/clean-arch-enablers-project/clean-autofeatures/blob/feature/hello-world/concept/README.md) defines how the autofeature components interpret their relevant declarations. Clean Setup supplies the shared autofeature parameters and integrations used in that interpretation.

<br>

#### Operational Execution Settings

Clean Setup also supplies execution settings for registered autofeature components, including component ordering, synchronous or asynchronous processing, and operational failure handling. The workflow lifecycle applies those settings when invoking autofeatures.

For example, log writing or metric delivery may run in the caller's execution or be submitted as background work. The configured processing mode determines whether the workflow waits for that operational work. Background processing needs an execution mechanism, such as a worker pool, with defined ownership and shutdown behavior.

These settings describe operational execution. The use-case implementation still determines its business operation order, and the assembler still supplies the use case's dependency adapters.

<br>

#### Configuration Scope and Resource Ownership

Autofeature configuration is shared within the application. Registered log writers and metric subscribers can serve many workflow invocations. Execution-specific information belongs to each invocation and is carried by the separate [Clean Execution Context](https://github.com/clean-arch-enablers-project/clean-execution-context/blob/feature/hello-world/concept/README.md) concept.

A shared log writer and the log content generated for one execution have different lifetimes. Clean Setup registers the writer and its settings; autolog generates execution-specific content from the completed execution context.

Registering a client or writer does not automatically transfer ownership of that resource to setup. The application must define which component closes each registered resource and how pending background work is handled during shutdown. Resetting configuration clears settings or registrations; it does not itself close resources or stop work already using them.

<br>

#### Configuration Readiness

Before workflows use the setup, the application checks that the selected profile provides the required values and that enabled autofeatures have their required integrations. A missing profile value or a selected logging component without a writer is a configuration problem.

A configuration failure should preserve its cause through an appropriate [mapped exception](https://github.com/clean-arch-enablers-project/clean-mapped-exceptions/blob/feature/hello-world/concept/README.md). Successful configuration establishes that the required settings and registrations are available; actual connections and lazily created resources may still fail when their consumers initialize them.

Once autofeature configuration is established, workflows use those settings consistently. Replacing shared autofeature settings while workflows are running requires an explicit reconfiguration policy so existing consumers and new invocations do not accidentally use incompatible configurations.

<br>

#### A Shared Operational Setup

Together, autofeature registrations, shared parameters, and registered integrations define the operational behavior available to workflows. Assemblers independently construct use cases and connect their port adapters, while workflow lifecycles invoke the configured autofeature components.

Clean Setup therefore gives autofeature configuration a clear home, allowing workflows to use consistent operational settings without embedding those settings in each business operation.

<br>
<br>

---

<p align="center">clean software, made easy.</p>
