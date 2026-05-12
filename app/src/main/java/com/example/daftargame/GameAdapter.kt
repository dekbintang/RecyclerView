package com.example.daftargame

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.example.daftargame.databinding.ItemGameBinding

class GameAdapter(
    private val gameList: MutableList<Game>,
    private val onItemClick: (Int) -> Unit
) : RecyclerView.Adapter<GameAdapter.ViewHolder>() {

    inner class ViewHolder(private val binding: ItemGameBinding)
        : RecyclerView.ViewHolder(binding.root) {

        fun bind(game: Game, position: Int) {
            binding.tvNamaGame.text = game.nama
            binding.tvGenre.text    = game.genre
            binding.tvPlatform.text = game.platform
            binding.tvRating.text   = String.format("%.1f", game.rating)

            // ✅ Load gambar dari URL menggunakan Glide
            if (game.imagePath.isNotEmpty()) {
                Glide.with(binding.root.context)
                    .load(game.imagePath)
                    .placeholder(android.R.drawable.ic_menu_gallery) // gambar sementara
                    .error(android.R.drawable.ic_menu_close_clear_cancel) // jika URL gagal
                    .centerCrop()
                    .into(binding.imgGame)
            } else {
                binding.imgGame.setImageResource(android.R.drawable.ic_menu_gallery)
            }

            binding.root.setOnClickListener {
                onItemClick(position)
            }
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val binding = ItemGameBinding.inflate(
            LayoutInflater.from(parent.context), parent, false
        )
        return ViewHolder(binding)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        holder.bind(gameList[position], position)
    }

    override fun getItemCount() = gameList.size
}