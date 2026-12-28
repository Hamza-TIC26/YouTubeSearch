# YouTube Video Search

Android app (Kotlin) that searches YouTube with the YouTube Data API v3 and shows the results in a RecyclerView.

## Features
- Search with the button or the keyboard search key
- Title, description, publish date, channel and thumbnail (Glide)
- Loading indicator
- Messages for empty input, network failure, no results, invalid key and quota
- Sort by relevance, date, views or rating; filter by duration and upload date
- Tap a result to open the video

## Libraries
Retrofit, Gson, Glide, ViewModel, Kotlin coroutines (used instead of the deprecated AsyncTask)

## Setup
1. Clone the repository and open it in Android Studio.
2. Add this line to `local.properties` in the project root:

       YOUTUBE_API_KEY=your_key_here

3. Sync Gradle and run on a device or emulator (Android 7.0+).
