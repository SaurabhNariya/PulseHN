# PulseHN

A simple Android app that pulls the current Hacker News front page from the public [Algolia HN API](https://hn.algolia.com/api/v1/search?tags=front_page&hitsPerPage=25) and shows the stories in a clean, scrollable list.

Made by Saurabh Nariya for the ionXtech Android Developer internship task.

## About the App & One UI Decision

I wanted something easy to read without looking like a plain default template, so I went with a warm off-white background (`#F6F4EF`), dark slate text (`#151B23`), terracotta accents (`#D9532F`), and soft teal domain tags (`#1E6B64`). There is also a dark mode version of the same palette.

**One UI decision:**
I put the rank number, domain tag, and time-ago label in one consistent top row on every card, above the headline and the points/comments/author row. The top 3 stories get a solid terracotta rank badge while the rest use a lighter tint. That way you can scan rank, source, and how recent a post is right away without thumbnails or extra clutter.

## What It Does

- Loads the top 25 front-page stories from Hacker News (no API key needed)
- Shows a loading spinner while fetching data
- Shows a readable error message and a **Try again** button if the request fails (or if the list comes back empty)
- Includes a refresh button in the header so you can reload anytime
- Opens any story in your browser when tapped; posts without an external link (like *Ask HN* / *Show HN*) open their Hacker News thread instead
- Keeps the loaded list when you rotate the screen using `ViewModel` + `LiveData`
- Supports both light mode and dark mode with edge-to-edge layout

## Project Files

I kept the code small and avoided extra libraries like Retrofit, Gson, or Hilt. All app logic lives in 5 Kotlin files under `app/src/main/java/com/ionxtech/pulsehn/`:

- **Story.kt** - Data class for a story plus a small helper to format timestamps like `15m ago` or `2h ago`.
- **HackerNewsApi.kt** - Makes the GET request using built-in `HttpURLConnection` on `Dispatchers.IO` and parses JSON with `org.json`. Handles timeouts, HTTP errors, offline state, and missing URLs.
- **MainViewModel.kt** - Holds `UiState` (`Loading`, `Success`, `Error`) in `LiveData`, cancels overlapping requests on quick refreshes, and cleans up in `onCleared()`.
- **StoryAdapter.kt** - `ListAdapter` using `DiffUtil` and ViewBinding to render each card, highlight the top 3 ranks, and add content descriptions for screen readers.
- **MainActivity.kt** - Observes the ViewModel state, toggles loading/list/error views, handles refresh/retry clicks, opens links safely, and applies system bar insets.

## How to Test the Retry Flow

1. Open the app with internet on to see the loading state followed by the 25 stories.
2. Turn on Airplane Mode (or turn off Wi-Fi/data) and tap the refresh icon at the top right.
3. You should see the offline error message and the **Try again** button.
4. Turn internet back on and tap **Try again** to load the list again.

## Built With

- Kotlin 1.9.0
- XML layouts + ViewBinding + Material Components (`1.12.0`)
- `RecyclerView` (`ListAdapter` + `DiffUtil`)
- `ViewModel`, `LiveData`, and Kotlin Coroutines
- Android built-in `HttpURLConnection` and `org.json`
- Min SDK 24 (Android 7.0), Target SDK 34 (Android 14)

## Build Locally

Open the folder in Android Studio and hit Run, or run:

```bash
./gradlew assembleDebug
```

The debug APK is saved at:

```text
app/build/outputs/apk/debug/app-debug.apk
```
