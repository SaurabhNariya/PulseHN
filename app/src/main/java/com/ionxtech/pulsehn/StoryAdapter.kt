package com.ionxtech.pulsehn

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.ionxtech.pulsehn.databinding.ItemStoryBinding
import java.util.Locale

class StoryAdapter(
    private val onStoryClick: (Story) -> Unit
) : ListAdapter<Story, StoryAdapter.StoryViewHolder>(StoryDiffCallback) {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): StoryViewHolder {
        val binding = ItemStoryBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )
        return StoryViewHolder(binding, onStoryClick)
    }

    override fun onBindViewHolder(holder: StoryViewHolder, position: Int) {
        holder.bind(getItem(position))
    }

    class StoryViewHolder(
        private val binding: ItemStoryBinding,
        private val onStoryClick: (Story) -> Unit
    ) : RecyclerView.ViewHolder(binding.root) {

        fun bind(story: Story) {
            val context = binding.root.context

            // Give the top 3 posts a solid accent badge so they stand out while scrolling.
            val isTopThree = story.rank <= 3
            binding.rankBadge.text = String.format(Locale.US, "%02d", story.rank)
            binding.rankBadge.setBackgroundResource(
                if (isTopThree) R.drawable.bg_pill_rank_top else R.drawable.bg_pill_rank
            )
            binding.rankBadge.setTextColor(
                ContextCompat.getColor(
                    context,
                    if (isTopThree) R.color.accent_on_primary else R.color.accent_soft_text
                )
            )

            binding.domainBadge.text = story.domain
            binding.timeText.text = story.formatTimeAgo()
            binding.titleText.text = story.title

            binding.pointsText.text = story.points.toString()
            binding.pointsText.contentDescription =
                context.getString(R.string.points_content_description, story.points)

            binding.commentsText.text = story.commentCount.toString()
            binding.commentsText.contentDescription =
                context.getString(R.string.comments_content_description, story.commentCount)

            binding.authorText.text = context.getString(R.string.author_format, story.author)

            binding.root.setOnClickListener { onStoryClick(story) }
        }
    }

    // Helps RecyclerView animate/update only rows that actually changed on refresh.
    private object StoryDiffCallback : DiffUtil.ItemCallback<Story>() {
        override fun areItemsTheSame(oldItem: Story, newItem: Story): Boolean =
            oldItem.id == newItem.id

        override fun areContentsTheSame(oldItem: Story, newItem: Story): Boolean =
            oldItem == newItem
    }
}
