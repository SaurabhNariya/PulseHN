# PulseHN

A clean, modern Android reader that fetches live stories from the **Hacker News front page** via the public [Algolia HN Search API](https://hn.algolia.com/api/v1/search?tags=front_page&hitsPerPage=25) and displays them in a fast, scannable vertical feed.

Built for the **ionXtech Android Developer Internship Task**.

---

## Short App Description & UI Decision

**PulseHN** brings the Hacker News front page into a calm, editorial reading experience built with a distinctive **Warm Paper & Terracotta-Slate** color palette (`#F6F4EF` canvas, `#151B23` ink, `#D9532F` terracotta accent, `#1E6B64` botanical teal domain tags) and matching dark mode support.

**One UI decision I want to highlight:**  
I intentionally anchored every card with a **fixed top metadata row** (monospace rank badge, teal source domain pill, and right-aligned relative timestamp) followed by the headline and a bottom engagement row (points pill, comments count, and author). Using solid terracotta strictly for the **top 3 ranks** (`01`–`03`) and soft blush for the rest lets users visually scan popularity, freshness, and source before reading a single full sentence — while keeping each card free of heavy drop shadows, clutter, or fragile thumbnails.

---

## Key Features

- **Live Public API Feed**: Fetches the top 25 front-page stories from `https://hn.algolia.com/api/v1/search?tags=front_page&hitsPerPage=25` with zero API keys required.
- **Clear Loading State**: Displays an indeterminate Material 3 progress indicator with concise status text while fetching.
- **Error Handling & One-Tap Retry**: Maps network errors (offline, timeout, unexpected HTTP status) to readable messages with a prominent **Try again** button. An empty response is handled gracefully too.
- **Manual Refresh**: A header refresh icon button lets users reload the feed anytime (and makes testing the retry flow easy with Airplane Mode).
- **Safe Discussion Fallback**: Posts without an external URL (such as *Ask HN* / *Show HN*) fall back cleanly to their Hacker News discussion page and show contextual source badges (`Ask HN` / `Show HN`).
- **Configuration Change Safe**: `MainViewModel` preserves the loaded `UiState` across screen rotations without re-fetching unnecessarily.
- **Edge-to-Edge & Dark Mode**: Uses `WindowCompat` insets and Material 3 `DayNight` palettes for both light and dark themes.
- **Minimal Dependencies**: Uses Android's built-in `HttpURLConnection` and `org.json.JSONObject` instead of Retrofit, OkHttp, Gson, or DI frameworks.

---

## Code Walkthrough

The app is intentionally organized into **5 small, single-purpose Kotlin files** under `app/src/main/java/com/ionxtech/pulsehn/`:

| File | Responsibility | Why it is written this way |
|---|---|---|
| `Story.kt` | Immutable data class + `formatTimeAgo()` helper | Keeps model fields and relative time formatting in one cohesive place. |
| `HackerNewsApi.kt` | Fetches JSON over `HttpURLConnection` on `Dispatchers.IO`, parses `hits` with `org.json`, returns `Result<List<Story>>` | Avoids unnecessary third-party networking/JSON libraries, sets explicit 10s timeouts, handles HTTP errors and missing `url` fields cleanly. |
| `MainViewModel.kt` | Exposes `LiveData<UiState>` (`Loading`, `Success`, `Error`) and manages a cancellable coroutine `Job` | Survives screen rotation, prevents overlapping requests on rapid taps, and cancels work cleanly in `onCleared()`. |
| `StoryAdapter.kt` | `ListAdapter<Story, StoryViewHolder>` with `DiffUtil` and ViewBinding | Updates only changed items efficiently, uses distinct rank pill styling for top 3 stories, and sets accessibility content descriptions. |
| `MainActivity.kt` | Renders the active `UiState`, wires refresh/retry buttons, opens stories in the browser, and applies edge-to-edge insets | Thin UI layer focused solely on displaying state and forwarding user actions. |

---

## How to Test the Retry Flow

1. Launch **PulseHN** with internet enabled → observe the loading indicator, then the scrollable list of 25 live stories.
2. Tap any story card → opens the article (or HN thread for *Ask HN* / *Show HN*) in your default browser.
3. Turn on **Airplane Mode** (or disable Wi-Fi/mobile data) and tap the **Refresh** icon in the top-right header → observe the offline error state with the **Try again** button.
4. Re-enable internet and tap **Try again** → observe the loading state followed by the freshly loaded feed.

---

## Tech Stack

- **Language:** Kotlin 1.9.0
- **UI:** XML + ViewBinding + Material Components (`1.12.0`) + `RecyclerView` (`ListAdapter` / `DiffUtil`)
- **State & Concurrency:** `ViewModel`, `LiveData`, Kotlin Coroutines (`Dispatchers.IO` / `Main`)
- **Networking & Parsing:** Built-in `HttpURLConnection` + `org.json.JSONObject`
- **Min / Target SDK:** API 24 (Android 7.0) / API 34 (Android 14)

---

## Build & Run

Open the project in Android Studio and press **Run**, or build from the terminal:

```bash
./gradlew assembleDebug
```

The debug APK is generated at:

```text
app/build/outputs/apk/debug/app-debug.apk
```
