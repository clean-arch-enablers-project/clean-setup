<p align="center">CAE Implementation</p>

---

<br>

### Clean Setup for Java

Clean Setup for Java 25 configures environment variable providers and shared autofeature settings. It exposes globally enabled execution-context hooks through a [repository](../../concept/README.md#autofeature-registry).

Maven brings in Clean Env Vars and Clean Autofeatures automatically with this artifact.

<br>

#### Add to your Java application

Add `com.clean-arch-enablers:clean-setup:1.0.0-RC2` as a Maven dependency.

<br>

#### Configure environment variable providers

Use `envVars()` during startup to configure the [shared provider chain](../../concept/README.md#shared-configuration-sources) before reading settings. Every facade uses `EnvVarProviderChain.SINGLETON`, including facades with a custom hook repository. Opening this section leaves the hook repository unchanged.

```java
import com.cae.clean_autofeatures.autolog.LogWriter;
import com.cae.clean_env_vars.EnvVarProvider;
import com.cae.clean_env_vars.EnvVarRetriever;
import com.cae.clean_setup.CleanSetup;

class ApplicationConfig {
    static void configure(EnvVarProvider vaultProvider, EnvVarProvider propertiesProvider, LogWriter writer) {
        CleanSetup.SINGLETON
                .envVars()
                    .addProvider(vaultProvider)
                    .addProvider(propertiesProvider)
                .done()
                .autolog()
                    .logAsync(EnvVarRetriever.getOrDefault("LOG_ASYNC", Boolean.class, false))
                    .addWriter(writer)
                .done();
    }
}
```

The process environment has permanent first priority, followed here by the vault and then the properties provider. The first value found wins, including an empty string. At startup, register only the providers the application needs. Registering the same provider twice has no effect.

Calling `done()` on `envVars()` permanently locks the shared provider chain and returns `CleanSetup.SINGLETON`. Register all providers before that call. Reopening the section leaves the chain locked, so later calls to `addProvider()` throw `InternalMappedException`. Each lookup still reads current values.

<br>

#### Configure and enable autofeatures

Open a section and call its fluent settings during application startup. Opening `autoverify()`, `autolog()`, `autometrics()`, or `autonotify()` immediately enables its hook. Settings take effect as they are called. Use `done()` to return to `CleanSetup.SINGLETON` and continue the chain.

```java
import com.cae.clean_autofeatures.autoauth.retrievers.OwnershipRetriever;
import com.cae.clean_autofeatures.autoauth.retrievers.RoleRetriever;
import com.cae.clean_autofeatures.autolog.LogWriter;
import com.cae.clean_autofeatures.autoverify.VerificationMode;
import com.cae.clean_setup.CleanSetup;
import java.util.concurrent.Executor;

class ApplicationSetup {
    static void configure(
        LogWriter logWriter,
        Executor logExecutor,
        Executor metricExecutor,
        RoleRetriever roles,
        Class<?> resourceType,
        OwnershipRetriever owners) {
        CleanSetup.SINGLETON
                .autolog()
                    .logInStructuredFormat(true)
                    .logInnerFlowIO(true)
                    .addWriter(logWriter)
                    .logAsync(true)
                    .asyncExecutor(logExecutor)
                .done()
                .autometrics()
                    .includeInnerFlowIO(true)
                    .addWriter(System.out::println)
                    .sendMetricsAsync(true)
                    .setExecutor(metricExecutor)
                .done()
                .autoverify()
                    .verificationMode(VerificationMode.EAGER)
                .done()
                .autoauth()
                    .roleRetriever(roles)
                    .ownershipRetrieverPerResourceType(owners, resourceType)
                .done();
    }
}
```

#### Available setup sections

| Section | Configuration |
| --- | --- |
| `envVars()` | `addProvider` appends a provider. `done()` locks registration for the application. |
| `autolog()` | `addWriter`, `logInStructuredFormat`, `logInnerFlowIO`, `logInnerFlowStepsIO`, `logStackTrace`, `stackTraceLinesToLog`, `logAsync`, and `asyncExecutor`. |
| `autometrics()` | `addWriter`, `includeInnerFlowIO`, `includeInnerFlowStepsIO`, `sendMetricsAsync`, and `setExecutor`. |
| `autonotify()` | `addWriter`, `notifyOnLatencyGreaterThan`, `notifyOnExceptionsOfType`, `notifyOnUnexpectedExceptionTypes`, `notifyAsync`, and `setExecutor`. |
| `autoverify()` | `verificationMode` accepts `EAGER` or `FULL`. |
| `autoauth()` | `roleRetriever`, `defaultOwnershipRetriever`, and `ownershipRetrieverPerResourceType`. |
| `autoretry()` | `addRetrySubscriber` registers an application-wide Trier subscriber. |
| `autocache()` | Setup placeholder for a later implementation. |

Reopening an implemented section reuses its shared configuration, and adding a writer appends it. Reopening a hook section keeps one repository entry for that engine. Supply the required integrations during startup, including at least one writer for Autolog. The application manages the lifecycle of the resources it supplies.

<br>

#### Use the registry from a workflow

`CleanSetup.SINGLETON` enables hooks in `ExecutionContextBasedAutofeaturesRepository.SINGLETON`. The workflow lifecycle reads the repository and invokes each returned engine with `run(context)`.

- Use `getEnabledPreExecAutofeatures()` after starting the inner flow and before its action. This phase contains Autoverify when enabled.
- Use `getEnabledPostExecAutofeatures()` after recording the outcome. The repository returns enabled engines in fixed order: Autolog, Autometrics, then Autonotify.

Both methods return unmodifiable snapshots of the enabled engines. A facade created with `new CleanSetup(repository)` enables hooks in the supplied repository and uses the same shared feature settings. Call each section directly on the custom facade to use its repository, since `done()` always returns `CleanSetup.SINGLETON`.

Autoauth, Autocache, and Autoretry participate through the execution boundaries of units that declare them. The use-case boundary supplies Autoauth with the use-case type and context. Use-case and port boundaries supply Autocache and Autoretry with the current unit's cache or retry policy and action.

<br>
<br>

---

<p align="center">clean software, made easy.</p>
