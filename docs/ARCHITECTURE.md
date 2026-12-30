# Architecture

Native Android in Java, one Gradle module, MVVM over a REST backend, packaged by layer at the top
and by feature inside `ui`. The server owns every total, stock level and permission; the app shows
them and never recomputes them.

What is done and what is still missing is listed in [ROADMAP.md](ROADMAP.md).

## Layers

```
ui  ──▶  domain  ──▶  data.model
 │                        ▲
 └────▶  data.repo  ──────┤
              ├──▶ data.api, data.session
              └──▶ data.result
```

| Package | Holds | May use |
|---|---|---|
| `ui.<feature>` | Activities, Fragments, adapters and ViewModels of one feature | `ui.common`, `domain`, `data.repo`, `data.model`, `data.result` |
| `ui.common` | What at least two features share: state view, dialogs, navigator, paging | same as a feature |
| `domain` | Rules without Android: validation, formatting, quantities | `data.model` |
| `data.repo` | One repository per area of the backend; the only entrance to data | everything in `data` |
| `data.api` | Retrofit service, interceptors, parsing of error bodies | `data.model`, `data.result`, `data.session` |
| `data.session` | The signed-in account and its encrypted tokens | `data.model` |
| `data.model` | Plain classes that mirror the JSON | nothing |
| `diagnostics` | `AppLog` and `CrashHandler`, open to every package | nothing |
| `data.result` | `ResultCallback` and `AppError`, the outcome of a repository call | nothing |
| `di` | Hilt modules | everything |

A feature opens another feature's screens only through `Navigator`. A class that one feature uses
lives in that feature, not in `ui.common`. One exception: the staff lists in `ui.admin` extend the
customer lists of `ui.order` and `ui.product`.

`ArchitectureTest` checks these rules on every test run. Lint treats every warning as an error;
`app/lint-baseline.xml` lists what is left of the original layouts and may only get shorter.

There is no layer of use-case classes. Google's guide calls the domain layer optional and warns that
forcing every call through it adds complexity for little benefit; here most use cases would be one
line that calls a repository. Rules that need no data access are plain classes in `domain`.

## Stack

| Concern | Choice | Why |
|---|---|---|
| UI state | ViewModel, LiveData, `SavedStateHandle` | Survives rotation; needs no coroutine or Rx runtime in a Java app |
| Dependency injection | Hilt 2.58 | Hands intent extras to ViewModels and checks the graph at compile time. From 2.59 on it requires AGP 9 |
| Navigation | `Navigator`, one class for all Activity starts | See the table below |
| Network | Retrofit, OkHttp, Gson | Typed calls; one interceptor adds the token and renews it after a 401. OkHttp keeps the answers that the server allows to keep, products and brands, and asks each time whether they changed |
| Session storage | AES-GCM with an Android Keystore key | Tokens are unreadable in a copy of the app's files |
| Local database | none | Prices, stock and the cart are only right on the server. Room earns its place with an offline catalogue, not before |
| Log and crashes | `AppLog`, `CrashHandler` in `diagnostics` | One place decides what may be written. Requests are noted without headers, bodies or query strings; OkHttp's own logging interceptor would print search terms. The last crash stays in the app's private files, no service receives it |
| Images | Glide behind `ProductImages` | One place for placeholder, error image and base address |
| Lists | `ListAdapter` with `DiffUtil`, `PagedViewModel` | The backend pages by number, so a small base class is enough |
| Views | ViewBinding | A missing or mistyped view is a compile error |
| Tests | JUnit, MockWebServer, Mockito, ArchUnit, Robolectric | Repositories run against real HTTP; ArchUnit checks this document; Robolectric opens every screen on the JVM and saves pictures to `app/build/screens` |

## Các kiến trúc đã xét

Architectures considered on 30 December 2026, for an app of about twenty screens in Java.

| Candidate | In one line | Strength here | Cost here | Source | Chosen |
|---|---|---|---|---|---|
| Google's guide to app architecture | UI layer and data layer, optional domain layer, state down and events up | Repositories hide the source: moving from Firebase to REST only touched `data` and the ViewModels | Its samples assume Kotlin, Flow and Compose | [guide](https://developer.android.com/topic/architecture), [recommendations](https://developer.android.com/topic/architecture/recommendations) | Yes, the base. LiveData and callbacks stand in for Flow and coroutines |
| MVVM | The ViewModel exposes observable state, the view renders it | Jetpack ViewModel survives rotation and is tested without a device | State spread over a few LiveData can disagree; one `UiState` per content limits that | [recommendations](https://developer.android.com/topic/architecture/recommendations) | Yes |
| MVI | Every intent goes through a reducer that makes one new immutable state | Every state can be replayed, good for complex screens | Java has no `copy()` or sealed `when`, so each screen needs hand-written state, intents and reducer, usually with RxJava | [Dorfmann, part 1](https://hannesdorfmann.com/android/mosby3-mvi-1/), [part 3](https://hannesdorfmann.com/android/mosby3-mvi-3/) | No. Its one-way flow is kept, its machinery is not |
| MVP, passive view | A presenter updates a view interface that has no logic | Easy to test, works in any language | An interface per screen, and the presenter must be detached and restored by hand on rotation | [Fowler, Passive View](https://martinfowler.com/eaaDev/PassiveScreen.html) | No. ViewModel solves the lifecycle for free |
| Clean Architecture with use cases | Entities and use cases inside, frameworks outside, dependencies point inward | Rules do not depend on frameworks | Its rules live on the server; mappers and use cases would mostly pass data through | [Martin](https://blog.cleancoder.com/uncle-bob/2012/08/13/the-clean-architecture.html), [domain layer](https://developer.android.com/topic/architecture/domain-layer) | In part: `domain` knows no Android. No use-case layer |
| Package by feature | Everything of a feature in one package | A change stays in one place | Repositories and models here serve several features (products: home, detail, cart, admin) | [Hauer](https://phauer.com/2020/package-by-feature/) | Inside `ui` |
| Package by layer | One package per technical role | The direction of dependencies is visible and can be checked | One feature is spread over packages | same article | At the top level |
| Gradle modules per feature | Boundaries enforced by the build | Parallel builds, strict coupling | Build files and wiring for one developer and about 110 classes | [modularization](https://developer.android.com/topic/modularization/patterns) | No. ArchUnit enforces the boundaries |
| Single Activity with Navigation | Fragments or composables in one Activity, moves described by a graph | Google recommends it strongly; shared elements, one back stack | Rewriting each existing screen as a Fragment, with no change the user can see | [migration guide](https://developer.android.com/guide/navigation/migrate) | Not now, a known departure from the guide |
| Several Activities | One Activity per screen | What the app has; each screen is independent | Moves tend to scatter over the code, hence `Navigator` | same | Yes |
| Hilt | Annotations, containers per Android lifecycle | Google's recommendation; `SavedStateHandle` arrives by itself | An annotation processor, a slower build, tied to the AGP version | [Hilt](https://developer.android.com/training/dependency-injection/hilt-android) | Yes |
| Manual container | One class creates everything | No library | Google's page lists what this app had run into: a factory for every ViewModel, and containers managed by hand | [manual DI](https://developer.android.com/training/dependency-injection/manual) | Replaced by Hilt |

Two further departures from Google's recommendations: views in XML instead of Compose, because the
app is Java and keeps its look; and one-off messages are state that is marked as consumed (`Event`),
not a pure state update.

## MVVM rules

- An Activity or Fragment renders state and forwards events. It holds no rule and calls no
  repository.
- Every screen has a ViewModel. It holds the state, calls repositories, and never sees a `Context`,
  `View` or text: messages are `@StringRes` ids.
- An adapter binds a row and reports taps. What a tap means is decided by the ViewModel.
- Input that must outlive the process, such as the id a screen was opened with, comes from
  `SavedStateHandle`.

## State, errors and events

- **Content** is one `LiveData<UiState<T>>`: loading, content or error. `StateView` draws the
  loading, empty and error states with a retry button.
- **Actions** (save, order, delete) use `SubmitViewModel`: `busy()` blocks a second tap,
  `message()` carries what to tell the user.
- **One-off events** are wrapped in `Event`, so that a rotation does not repeat them.
- **Failures** are always an `AppError`: a stable code plus the fields it concerns.
  `ErrorMessages` is the only class that turns a code into text.

## Dependencies

Constructors take what they need (`@Inject`). Single instances (`ApiService`, `SessionManager`) come
from `di.DataModule`. Nothing outside `di` creates a repository or a Retrofit service.

## Threads

Repository methods are called on the main thread, return at once, and answer once on the main
thread; OkHttp does the work on its own threads. ViewModels therefore use `setValue` and need no
locks. The token refresh in `AuthInterceptor` blocks, on an OkHttp thread.

`ChatStream` is the exception: it reads the open connection on a thread of its own and calls its
listener on the main thread as often as there is news, until `close()`.

## Names

`XxxActivity`, `XxxFragment`, `XxxViewModel`, `XxxAdapter`, `XxxRepository`. New layouts are
`activity_`, `fragment_`, `dialog_`, `item_` or `view_`; new ids are `snake_case` and bind as
`camelCase`. New strings start with the feature: `checkout_note_invalid`.

## Adding a screen

1. Add the call to `ApiService` and a method to the repository; cover it with MockWebServer.
2. Write `ui/<feature>/XxxViewModel` with `@HiltViewModel`, extending `PagedViewModel` or
   `SubmitViewModel` when it fits, and its test.
3. Write `activity_xxx.xml` with a `StateView`; put texts in `strings.xml`.
4. Write `XxxActivity` with `@AndroidEntryPoint` and ViewBinding; observe the state and
   forward the events.
5. Register it in the manifest and add an opening method to `Navigator`.
6. Run `./gradlew assembleDevDebug testDevDebugUnitTest lintDevDebug`.
