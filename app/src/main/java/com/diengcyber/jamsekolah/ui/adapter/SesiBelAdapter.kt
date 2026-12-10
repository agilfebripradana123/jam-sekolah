package com.diengcyber.jamsekolah.ui.adapter

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.diengcyber.jamsekolah.data.db.entity.JampelEntity
import com.diengcyber.jamsekolah.databinding.ItemSesiBelBinding
import java.io.File

class SesiBelAdapter(
    private val onTesBel: (JampelEntity) -> Unit,
    private val onGantiAudio: (JampelEntity) -> Unit,
    private val onResetAudio: (JampelEntity) -> Unit
) : ListAdapter<JampelEntity, SesiBelAdapter.ViewHolder>(DIFF_CALLBACK) {

    class ViewHolder(val binding: ItemSesiBelBinding) :
        RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val binding = ItemSesiBelBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )
        return ViewHolder(binding)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val item = getItem(position)
        holder.binding.apply {
            tvSesiTitle.text = item.keterangan
            tvSesiJam.text = "${item.jamMulai} - ${item.jamSelesai}"
            tvStatusAudio.text = if (item.audioUri.isNullOrBlank()) {
                "Audio: Bel Default"
            } else {
                "Audio: ${File(item.audioUri).name}"
            }

            btnTesBel.setOnClickListener { onTesBel(item) }
            btnGantiAudio.setOnClickListener { onGantiAudio(item) }
            btnResetAudio.setOnClickListener { onResetAudio(item) }
        }
    }

    companion object {
        private val DIFF_CALLBACK = object : DiffUtil.ItemCallback<JampelEntity>() {
            override fun areItemsTheSame(oldItem: JampelEntity, newItem: JampelEntity): Boolean =
                oldItem.id == newItem.id

            override fun areContentsTheSame(oldItem: JampelEntity, newItem: JampelEntity): Boolean =
                oldItem == newItem
        }
    }
}
