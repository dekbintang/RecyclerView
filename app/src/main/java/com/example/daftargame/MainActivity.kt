package com.example.daftargame

import android.app.AlertDialog
import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import com.bumptech.glide.Glide
import com.example.daftargame.databinding.ActivityMainBinding
import com.example.daftargame.databinding.DialogTambahGameBinding

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding
    private lateinit var adapter: GameAdapter

    private val gameList = mutableListOf<Game>()
    private var isAscending = true
    private var editIndex: Int = -1

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        gameList.addAll(listOf(
            Game("Mobile Legends", "MOBA",         "Mobile",       8.5f,
                "https://wallpapersok.com/images/thumbnail/original-mobile-legends-bang-bang-logo-25b8jjlmo78wxkix.jpg"),
            Game("Genshin Impact", "RPG",           "PC/Mobile",    9.0f,
                "https://tse4.mm.bing.net/th/id/OIP.D2LdM-eHVDadNLQGbpTUxwHaEK?cb=thfc1&rs=1&pid=ImgDetMain&o=7&rm=3"),
            Game("PUBG Mobile",    "Battle Royale", "Mobile",       8.0f,
                "https://wallpaperaccess.com/full/1272737.jpg"),
            Game("Elden Ring",     "Action RPG",    "PC/PS5",       9.5f,
                "https://upload.wikimedia.org/wikipedia/en/b/b9/Elden_Ring_Box_art.jpg"),
            Game("Call of Duty",   "FPS",           "PC/Console",   8.2f, "https://tse3.mm.bing.net/th/id/OIP.oolBsu-THIYeCBDHByVpNgHaC5?cb=thfc1&rs=1&pid=ImgDetMain&o=7&rm=3"),
            Game("FIFA 24",        "Sports",        "PC/Console",   7.8f, "https://tse3.mm.bing.net/th/id/OIP.L-Fk2lrg6oKGQyLXPAxk0wHaEo?cb=thfc1&rs=1&pid=ImgDetMain&o=7&rm=3"),
            Game("Minecraft",      "Sandbox",       "All Platform", 9.3f, "https://tse4.mm.bing.net/th/id/OIP.vOheT8rhs8G1LqM9q6gAdwHaFj?cb=thfc1&rs=1&pid=ImgDetMain&o=7&rm=3")
        ))

        updateJumlah()

        adapter = GameAdapter(gameList) { position ->
            tampilkanDialog(position)
        }

        binding.recyclerView.apply {
            layoutManager = LinearLayoutManager(this@MainActivity)
            adapter = this@MainActivity.adapter
            itemAnimator?.changeDuration = 0
        }

        binding.btnSort.setOnClickListener {
            if (isAscending) {
                gameList.sortBy { it.nama.lowercase() }
                binding.btnSort.text = "Z→A"
                Toast.makeText(this, "Diurutkan A → Z", Toast.LENGTH_SHORT).show()
            } else {
                gameList.sortByDescending { it.nama.lowercase() }
                binding.btnSort.text = "A→Z"
                Toast.makeText(this, "Diurutkan Z → A", Toast.LENGTH_SHORT).show()
            }
            isAscending = !isAscending
            adapter.notifyDataSetChanged()
        }

        binding.fabTambah.setOnClickListener {
            tampilkanDialog(-1)
        }
    }

    private fun tampilkanDialog(index: Int) {
        editIndex = index

        val dialogBinding = DialogTambahGameBinding.inflate(layoutInflater)

        // Jika mode edit, isi semua field dengan data lama
        if (index >= 0) {
            val game = gameList[index]
            dialogBinding.tvJudulDialog.text = "✏️ Edit Game"
            dialogBinding.etNamaGame.setText(game.nama)
            dialogBinding.etGenre.setText(game.genre)
            dialogBinding.etPlatform.setText(game.platform)
            dialogBinding.etRating.setText(game.rating.toString())
            dialogBinding.etImageUrl.setText(game.imagePath)

            // Tampilkan gambar lama di preview
            if (game.imagePath.isNotEmpty()) {
                Glide.with(this)
                    .load(game.imagePath)
                    .placeholder(android.R.drawable.ic_menu_gallery)
                    .error(android.R.drawable.ic_menu_close_clear_cancel)
                    .centerCrop()
                    .into(dialogBinding.imgPreview)
            }
        }

        // ✅ Tombol Preview — load gambar dari URL yang diketik
        dialogBinding.btnPreviewUrl.setOnClickListener {
            val url = dialogBinding.etImageUrl.text.toString().trim()
            if (url.isNotEmpty()) {
                Glide.with(this)
                    .load(url)
                    .placeholder(android.R.drawable.ic_menu_gallery)
                    .error(android.R.drawable.ic_menu_close_clear_cancel)
                    .centerCrop()
                    .into(dialogBinding.imgPreview)
            } else {
                Toast.makeText(this, "Masukkan URL gambar dulu!", Toast.LENGTH_SHORT).show()
            }
        }

        val dialog = AlertDialog.Builder(this)
            .setView(dialogBinding.root)
            .create()

        dialog.setOnShowListener {
            dialog.getButton(AlertDialog.BUTTON_POSITIVE)?.setOnClickListener {

                val nama      = dialogBinding.etNamaGame.text.toString().trim()
                val genre     = dialogBinding.etGenre.text.toString().trim()
                val platform  = dialogBinding.etPlatform.text.toString().trim()
                val ratingStr = dialogBinding.etRating.text.toString().trim()
                val imageUrl  = dialogBinding.etImageUrl.text.toString().trim()

                // Reset error
                dialogBinding.tilNama.error     = null
                dialogBinding.tilGenre.error    = null
                dialogBinding.tilPlatform.error = null
                dialogBinding.tilRating.error   = null

                var valid = true

                if (nama.isEmpty()) {
                    dialogBinding.tilNama.error = "Nama game tidak boleh kosong"
                    valid = false
                }
                if (genre.isEmpty()) {
                    dialogBinding.tilGenre.error = "Genre tidak boleh kosong"
                    valid = false
                }
                if (platform.isEmpty()) {
                    dialogBinding.tilPlatform.error = "Platform tidak boleh kosong"
                    valid = false
                }

                val rating = ratingStr.toFloatOrNull()
                if (ratingStr.isEmpty()) {
                    dialogBinding.tilRating.error = "Rating tidak boleh kosong"
                    valid = false
                } else if (rating == null || rating !in 0f..10f) {
                    dialogBinding.tilRating.error = "Rating harus angka antara 0.0 - 10.0"
                    valid = false
                }

                if (valid && rating != null) {
                    val gameBaru = Game(nama, genre, platform, rating, imageUrl)

                    if (editIndex >= 0) {
                        gameList[editIndex] = gameBaru
                        adapter.notifyItemChanged(editIndex)
                        Toast.makeText(this,
                            "✅ $nama berhasil diperbarui!", Toast.LENGTH_SHORT).show()
                    } else {
                        gameList.add(gameBaru)
                        adapter.notifyItemInserted(gameList.size - 1)
                        binding.recyclerView.scrollToPosition(gameList.size - 1)
                        updateJumlah()
                        Toast.makeText(this,
                            "✅ $nama berhasil ditambahkan!", Toast.LENGTH_SHORT).show()
                    }

                    dialog.dismiss()
                }
            }
        }

        val labelTombol = if (index >= 0) "Simpan" else "Tambah"
        dialog.setButton(AlertDialog.BUTTON_NEGATIVE, "Batal") { d, _ -> d.dismiss() }
        dialog.setButton(AlertDialog.BUTTON_POSITIVE, labelTombol) { _, _ -> }
        dialog.show()
    }

    private fun updateJumlah() {
        binding.tvJumlah.text = "${gameList.size} game"
    }
}