package com.example.assignment3.adapter

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.RatingBar
import android.widget.TextView
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.bumptech.glide.load.resource.drawable.DrawableTransitionOptions
import com.example.assignment3.R
import com.example.assignment3.data.MediaModel
import com.google.android.material.card.MaterialCardView
import com.google.android.material.chip.Chip

class MediaAdapter(
    private val onItemClick: (MediaModel) -> Unit
) : ListAdapter<MediaModel, MediaAdapter.MediaViewHolder>(DiffCallback()) {

    class MediaViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val card: MaterialCardView = itemView.findViewById(R.id.cardRoot)
        val poster: ImageView = itemView.findViewById(R.id.imgPoster)
        val title: TextView = itemView.findViewById(R.id.tvTitle)
        val director: TextView = itemView.findViewById(R.id.tvDirector)
        val genre: TextView = itemView.findViewById(R.id.tvGenre)
        val ratingBar: RatingBar = itemView.findViewById(R.id.ratingBar)
        val statusChip: Chip = itemView.findViewById(R.id.chipStatus)
        val accentBar: View = itemView.findViewById(R.id.viewAccentBar)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): MediaViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_media, parent, false)
        return MediaViewHolder(view)
    }

    override fun onBindViewHolder(holder: MediaViewHolder, position: Int) {
        val item = getItem(position)
        val ctx = holder.itemView.context

        holder.title.text = item.title
        holder.director.text = buildString {
            append(item.director)
            if (item.year.isNotBlank()) append(" · ${item.year}")
        }
        holder.genre.text = item.genre
        holder.ratingBar.rating = item.rating

        when (item.status) {
            "Completed" -> {
                holder.statusChip.text = ctx.getString(R.string.status_watched)
                holder.statusChip.setChipBackgroundColorResource(R.color.status_completed_bg)
                holder.statusChip.setTextColor(ContextCompat.getColor(ctx, R.color.status_completed_text))
                holder.accentBar.setBackgroundColor(ContextCompat.getColor(ctx, R.color.accent_completed))
            }
            "In Progress" -> {
                holder.statusChip.text = ctx.getString(R.string.status_watching)
                holder.statusChip.setChipBackgroundColorResource(R.color.status_progress_bg)
                holder.statusChip.setTextColor(ContextCompat.getColor(ctx, R.color.status_progress_text))
                holder.accentBar.setBackgroundColor(ContextCompat.getColor(ctx, R.color.accent_progress))
            }
            else -> {
                holder.statusChip.text = ctx.getString(R.string.status_want)
                holder.statusChip.setChipBackgroundColorResource(R.color.status_plan_bg)
                holder.statusChip.setTextColor(ContextCompat.getColor(ctx, R.color.status_plan_text))
                holder.accentBar.setBackgroundColor(ContextCompat.getColor(ctx, R.color.accent_plan))
            }
        }

        if (item.posterUrl.isNotBlank()) {
            Glide.with(ctx)
                .load(item.posterUrl)
                .placeholder(R.drawable.bg_poster_placeholder)
                .error(R.drawable.bg_poster_placeholder)
                .transition(DrawableTransitionOptions.withCrossFade())
                .centerCrop()
                .into(holder.poster)
        } else {
            holder.poster.setImageResource(R.drawable.bg_poster_placeholder)
        }

        holder.card.setOnClickListener { onItemClick(item) }
    }

    class DiffCallback : DiffUtil.ItemCallback<MediaModel>() {
        override fun areItemsTheSame(old: MediaModel, new: MediaModel) = old.id == new.id
        override fun areContentsTheSame(old: MediaModel, new: MediaModel) = old == new
    }
}