package com.example.youtubesearch

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.example.youtubesearch.databinding.ItemVideoBinding

class VideoAdapter(private val onClick: (Video) -> Unit) :
    ListAdapter<Video, VideoAdapter.VideoHolder>(Diff) {

    class VideoHolder(val binding: ItemVideoBinding) : RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int) = VideoHolder(
        ItemVideoBinding.inflate(LayoutInflater.from(parent.context), parent, false)
    )

    override fun onBindViewHolder(holder: VideoHolder, position: Int) {
        val video = getItem(position)
        with(holder.binding) {
            title.text = video.title
            channel.text = video.channel
            date.text = video.publishedAt
            description.text = video.description
            Glide.with(thumbnail)
                .load(video.thumbnailUrl)
                .placeholder(android.R.color.darker_gray)
                .error(android.R.color.darker_gray)
                .centerCrop()
                .into(thumbnail)
            root.setOnClickListener { onClick(video) }
        }
    }

    object Diff : DiffUtil.ItemCallback<Video>() {
        override fun areItemsTheSame(a: Video, b: Video) = a.id == b.id
        override fun areContentsTheSame(a: Video, b: Video) = a == b
    }
}
