# Composed Logic

A small Android app with one screen: a list of articles you can search and filter by source.

The articles are fake. The point of the project is the code behind the screen, and one question in particular: **how do you stop a ViewModel from turning into a 600-line file that does everything?**

The answer here is to split the screen's logic into small controllers, one per feature, and compose them back together with Kotlin's `by` delegation. Hence the name.

## The problem

A home screen starts out simple. Then it gets search, so the ViewModel gains a debounce job. Then filters, pagination, pull to refresh and retry. Each one is reasonable on its own, but they all land in the same class, and soon you can't change search without scrolling past pagination.

Moving code into use cases helps with business rules, but the messy part usually stays behind: the jobs, the loading flags, the "cancel this when that happens". That's the part this project moves out.

## How it fits together

```mermaid
flowchart TD
    UI["HomeScreen<br/>(Compose)"]
    VM["HomeViewModel<br/>exposes uiState + controllers"]
    HC["HomeControllers<br/>delegates with 'by'"]

    SC["SearchController"]
    SO["SourcesController"]
    AC["ArticlesController<br/>(stub)"]
    RC["RefreshController<br/>(stub)"]

    RULES["SearchLogic<br/>plain Kotlin rules"]
    REPO["ArticleRepository"]
    STORE["HomeStateStore<br/>single source of truth"]

    UI -->|"user actions"| HC
    HC --> SC
    HC --> SO
    HC --> AC
    HC --> RC

    SC --> RULES
    SC -->|"fetch"| REPO
    SO -->|"fetch"| REPO

    SC -->|"update"| STORE
    SO -->|"update"| STORE

    STORE -->|"StateFlow"| VM
    VM -->|"uiState"| UI
```

Actions go down, state comes back up. Controllers never return anything to the UI; they update the store, and the screen redraws from it.

Take a search. You type "source a", and `HomeSearchController` immediately writes the text to the store so the field stays responsive. It then waits 300 ms, and every new keystroke cancels the previous wait, so only the last one reaches the repository. The results go into the store and the list appears. The ViewModel isn't involved in any of that.

## The pieces

**Controllers** each own one feature. They're defined as small interfaces (`SearchController`, `SourcesController` and so on), and `HomeControllers` glues them into one object:

```kotlin
class HomeControllers(
    sourcesController: SourcesController,
    articlesController: ArticlesController,
    refreshController: RefreshController,
    searchController: SearchController,
) : SourcesController by sourcesController,
    ArticlesController by articlesController,
    RefreshController by refreshController,
    SearchController by searchController
```

There's no forwarding code to maintain. The screen just calls `controllers::onQueryChanged` and doesn't need to know who handles it.

**`HomeStateStore`** holds the only copy of the screen's state. Controllers don't know about each other, so this is also how they share information: search reads the selected source from the store instead of asking `SourcesController` for it.

**`SearchLogic`** holds the rules, such as "a blank query isn't a search". It has no coroutines, Android or state, so it's trivial to test.

**`HomeViewModel`** is what's left over: it exposes the state and the controllers, in under 30 lines.

**Hilt** creates the store, the controllers and their coroutine scope once per ViewModel (`@ViewModelScoped`). That matters, because if each controller got its own store, they'd be updating state nobody is watching. The scope is cancelled when the ViewModel is cleared.

## Why do it this way?

- **Features stay separate.** Search code is in the search controller. You can work on it without reading the rest.
- **Testing needs less setup.** A controller takes a scope, a store and a repository through its constructor. Pass in a test scope and a fake repository, and no ViewModel is needed.
- **You can stub what isn't ready.** Pagination and refresh are no-op classes today. Making them real means writing the class and changing one line in the Hilt module.
- **Previews are easy.** `HomeScreen` only needs a state and some controllers, so the preview passes empty ones.

### What it costs

This is more files and more wiring than a plain ViewModel. For a screen with two buttons, it's overkill.

The shared store also needs some discipline. Any controller can change any field, and two of them can load articles at the same time without knowing it. The compiler won't catch that for you.

It starts to pay off when a screen has several features that each have their own async work.

## Where things live

```
app/src/main/java/com/shahtott/composed_logic/
├── controllers/   one class per feature, plus HomeControllers
├── state_store/   HomeUiState and the store that holds it
├── rules/         pure logic, no Android
├── repository/    where articles come from (fake data for now)
├── model/         ArticleItem, SourceItem
├── di/            Hilt modules
└── ui/            HomeScreen, HomeViewModel, theme
```

## Running it

Open this folder in Android Studio and hit Run, or:

```bash
./gradlew installDebug
```

You'll need JDK 17+, Android SDK 37, and a device or emulator on Android 7.0 (API 24) or newer.

The app opens on "No articles", because nothing loads on launch yet. Tap **All** or type something in the search box to fill the list.

## What's not done yet

- Load the articles and the source list on startup. Until then, **All** is the only filter chip you'll see.
- Real pagination, retry and refresh. Those buttons currently do nothing.
- Make search and source selection aware of each other. Picking a source ignores the current query, and doesn't cancel a search that's already running.
- A real API behind `ArticleRepository`.
- Tests for the controllers and `SearchLogic`. The design makes them easy to write, but only the template tests exist so far.

## Built with

Kotlin, Jetpack Compose, Material 3, coroutines and Flow, and Hilt.
