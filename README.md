# Composed Logic

A one-screen Android app that shows a list of articles you can search and filter by source. The articles are fake; the project is really about how the code is organised.

## The idea

ViewModels tend to grow. Search, filters, paging and refresh all end up in one big class.

Here, each feature gets its own small **controller**, and the ViewModel just connects them to the screen.

```mermaid
flowchart TD
    UI["HomeScreen"] -->|"user actions"| C["Controllers<br/>search, sources, articles, refresh"]
    C -->|"get articles"| R["ArticleRepository"]
    C -->|"update"| S["HomeStateStore"]
    S -->|"state"| VM["HomeViewModel"]
    VM -->|"state"| UI
```

When you type in the search box, the search controller waits until you pause, gets the articles and updates the store. The screen then redraws from the new state.

`HomeControllers` joins the controllers into one object using Kotlin's `by` delegation, so the screen only has one thing to talk to. That's where the name comes from.

## Why this way?

- The ViewModel isn't overloaded. It only exposes the state and the controllers, so it stays small as the screen grows.
- Each feature can be read and changed on its own.
- Controllers can be tested without a ViewModel.
- Unfinished features can be simple stubs until you need them.

The downside is more files and more setup, so it's too much for a very simple screen. It also takes some care, because every controller can change the same state.

## Run it

Open the project in Android Studio and hit Run. You'll need Android SDK 37 and a device or emulator on Android 7.0 or newer.

The app starts empty. Tap **All** or search for something to see articles.

## Still to do

- Load articles and sources on startup
- Make Load more, Retry and Refresh work
- Make search and source filtering work together
- Use a real API
- Add tests

Built with Kotlin, Jetpack Compose, Coroutines/Flow and Hilt.
