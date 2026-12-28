package com.example.youtubesearch

// Classes that match the JSON returned by search.list
data class SearchResponse(val items: List<SearchItem>?)

data class SearchItem(val id: VideoId?, val snippet: Snippet?)

data class VideoId(val videoId: String?)

data class Snippet(
    val title: String?,
    val description: String?,
    val publishedAt: String?,
    val channelTitle: String?,
    val thumbnails: Thumbnails?
)

data class Thumbnails(val medium: Thumbnail?, val high: Thumbnail?)

data class Thumbnail(val url: String?)

// The clean model used by the UI
data class Video(
    val id: String,
    val title: String,
    val description: String,
    val publishedAt: String,
    val channel: String,
    val thumbnailUrl: String?
)
