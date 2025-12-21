# Android Modularization with Koin

This project is an example of a modularized Android application that demonstrates a clean and scalable architecture using an `api`/`impl` separation for feature modules and Koin for dependency injection. The key to this architecture is the use of Java's `ServiceLoader` to decouple the main `app` module from the feature implementation modules.

## Architecture and Modularization Strategy

The project is divided into several modules, each with a specific responsibility. This separation of concerns helps in managing complexity, improving build times, and enabling teams to work on different features in parallel.

### `api` and `impl` Modules

The core concept of this modularization strategy is the separation of each feature into two modules:

*   **`:feature:feature-api`**: This module defines the public API of the feature. It contains interfaces, data models, and any other contracts that other modules can use to interact with this feature. This module has no knowledge of the implementation details.

*   **`:feature:feature-impl`**: This module contains the concrete implementation of the feature's API. It includes repositories, use cases, ViewModels, and the dependency injection setup for the feature. This module depends on the corresponding `-api` module.

### Module Dependencies

The dependencies between modules are strictly defined to enforce the desired architecture:

*   The **`:app`** module depends on the **`-api`** modules of all features (`:login:login-api`, `:todo:todo-api`, `:export:export-api`) at compile time.
*   The **`:app`** module depends on the **`-impl`** modules (`:login:login-impl`, `:todo:todo-impl`, `:export:export-impl`) as `runtimeOnly` dependencies. This means the `app` module doesn't have access to the implementation classes at compile time, but they are included in the final APK at runtime.
*   The **`-impl`** modules depend on their corresponding **`-api`** modules.
*   All modules depend on a central **`:core`** module that contains shared code and base classes.

## Dependency Injection with Koin and `ServiceLoader`

To manage dependencies across modules without creating direct dependencies between the `app` and feature implementation modules, we use Koin along with Java's `ServiceLoader`.

### The `KoinModuleProvider` Interface

In the `:core` module, we define a common interface that all feature modules will implement:

```kotlin
interface KoinModuleProvider {
    val module: org.koin.core.module.Module
}
```

### Providing Koin Modules

Each `-impl` module is responsible for providing its own Koin module. It does this by creating a class that implements the `KoinModuleProvider` interface.

For example, in the `:login:login-impl` module:

```kotlin
class LoginKoinModuleProvider : KoinModuleProvider {
    override val module: Module = loginModule
}
```


### The `META-INF/services` Directory

This is where the magic happens. To make the `LoginKoinModuleProvider` discoverable at runtime, we register it as a service. We do this by creating a file in the `src/main/resources/META-INF/services` directory of the `login-impl` module.

*   **File Path:** `:login:login-impl/src/main/resources/META-INF/services/fr.sonique.core.KoinModuleProvider`
*   **File Content:** `fr.sonique.login.impl.di.LoginKoinModuleProvider`

The name of the file is the fully qualified name of the interface (`fr.sonique.core.KoinModuleProvider`), and the content of the file is the fully qualified name of the class that implements the interface.

Each `-impl` module has a similar file, registering its own provider.

### Loading Modules in the `app` Module

In the `app` module's `Application` class, we use `ServiceLoader` to discover and load all the `KoinModuleProvider` implementations available at runtime.

```kotlin
class MainApplication : Application() {
    override fun onCreate() {
        super.onCreate()

        val featureModules = ServiceLoader.load(KoinModuleProvider::class.java)
            .map { it.module }
        if (featureModules.isNotEmpty()) {
            startKoin {
                androidContext(this@MainApplication)
                // Dynamically discover and load all modules
                modules(featureModules)
            }
        }
    }
}
```


At runtime, `ServiceLoader.load()` reads all the `META-INF/services/fr.sonique.core.KoinModuleProvider` files that have been merged into the APK, instantiates the provider classes listed in those files, and gives us a list of all the Koin modules. This allows the `app` module to load all necessary dependencies without having any compile-time knowledge of the implementation classes.

## Module Dependency Graph

![Dependency Graph](./dependency-graph.png "ODependency Graph")

### Mermaid Graph Code
[Mermaid Editor](https://www.mermaidchart.com/play?utm_source=mermaid_live_editor&utm_medium=toggle#pako:eNqtk8FOwzAMhl_FKhKnFcFgsOXAAQanSUjAjaIptGkXLUuqNBNMiHcnWZyuY0OCQA-t3d-f86dx35NcFSwhSZqmmcyVLHlFMgkg6EotDQEm5plci6VQr_mMagOPV7aiWb5UmtYzmLCKyeIpS3yQJc-OByi4ZrnhSsLk3r9xV64WNRdsaviCWebap_Bo05Z0l17KUHO_lC6COylWWOPWWZfSurYV9m4FSNNLEKrickprbl-3sRMPwahCoRJCL7C3WmmD0ibxYq60M-EerUHfmC9q0a7ikh0PiHtovSYybRyQYGiLQCvIdLJAbbx2trfVwn4ZSI9aTw4OpRh320r8_t1DIoRgimI4GStofzIo2LU2xdMdAYu7wsbUfrD1uV_uWN9bkAvaNGNWhv1AyYUgB-PRzWh83muMVnNGKs2YxCR95YWZkX791suVUNqLX5rhPrDZ7bAclv3QTGkqK_Zdt221oI39mzRdERjAAAeLy_mDWVmrx7DTZL2gVJJtWf8KnsSC_VjwNBY8iwUHseB5LHgRCw5jwVH0AMSPzk9m5zdDfNL_74anf2yYfHwCkN5uMA)

```mermaid
---
config:
  layout: elk
---
flowchart TB
 subgraph Legend["Legend"]
    direction LR
        compile_time["Compile Time"]
        run_time["Runtime Only"]
  end
    app["app"] --> login_api["login_api"] & todo_api["todo_api"] & export_api["export_api"] & core["core"]
    login_impl["login_impl"] --> login_api & core
    todo_impl["todo_impl"] --> todo_api & core
    export_impl["export_impl"] --> export_api & todo_api & core
    app -.-> login_impl & todo_impl & export_impl

     compile_time:::compile
     run_time:::runtime
     app:::compile_time
     app:::runtime_time
     login_impl:::compile_time
     todo_impl:::compile_time
     export_impl:::compile_time
    classDef compile fill:#D9E9D6,stroke:green,stroke-width:2px,color:green
    classDef runtime fill:#F8f8f2,stroke:orange,stroke-width:2px,color:orange,stroke-dasharray: 5 5
    linkStyle 0 stroke-width:2px,fill:none,stroke:green
    linkStyle 1 stroke-width:2px,fill:none,stroke:green
    linkStyle 2 stroke-width:2px,fill:none,stroke:green
    linkStyle 3 stroke-width:2px,fill:none,stroke:green
    linkStyle 4 stroke-width:2px,fill:none,stroke:green
    linkStyle 5 stroke-width:2px,fill:none,stroke:green
    linkStyle 6 stroke-width:2px,fill:none,stroke:green
    linkStyle 7 stroke-width:2px,fill:none,stroke:green
    linkStyle 8 stroke-width:2px,fill:none,stroke:green
    linkStyle 9 stroke-width:2px,fill:none,stroke:green
    linkStyle 10 stroke-width:2px,fill:none,stroke:green
    linkStyle 11 stroke-width:2px,fill:none,stroke:orange,stroke-dasharray: 5 5
    linkStyle 12 stroke-width:2px,fill:none,stroke:orange,stroke-dasharray: 5 5
    linkStyle 13 stroke-width:2px,fill:none,stroke:orange,stroke-dasharray: 5 5
```

