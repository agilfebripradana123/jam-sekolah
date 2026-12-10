package com.diengcyber.jamsekolah.ui.adapter

import android.graphics.Color
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.diengcyber.jamsekolah.data.db.entity.JampelDetailEntity
import com.diengcyber.jamsekolah.databinding.ItemJadwalDetailBinding

class JadwalDetailAdapter :
    ListAdapter<JampelDetailEntity, JadwalDetailAdapter.ViewHolder>(DIFF_CALLBACK) {

    class ViewHolder(val binding: ItemJadwalDetailBinding) :
        RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val binding = ItemJadwalDetailBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )
        return ViewHolder(binding)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val item = getItem(position)
        holder.binding.apply {
            tvKelas.text = item.kelas
            tvMapel.text = item.mapel
            tvGuru.text = item.guru
            root.setBackgroundColor(
                if (position % 2 == 0) Color.parseColor("#1AFFFFFF") else Color.TRANSPARENT
            )
        }
    }

    companion object {
        private val DIFF_CALLBACK = object : DiffUtil.ItemCallback<JampelDetailEntity>() {
            override fun areItemsTheSame(
                oldItem: JampelDetailEntity,
                newItem: JampelDetailEntity
            ): Boolean = oldItem.id == newItem.id

            override fun areContentsTheSame(
                oldItem: JampelDetailEntity,
                newItem: JampelDetailEntity
            ): Boolean = oldItem == newItem
        }
    }
}
