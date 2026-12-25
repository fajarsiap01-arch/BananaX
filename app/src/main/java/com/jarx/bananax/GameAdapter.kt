package com.jarx.bananax

import android.graphics.BitmapFactory
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageButton
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView

class GameAdapter(
    private val items: MutableList<GameItem>,
    private val onLaunch: (GameItem) -> Unit,
    private val onRemove: (GameItem) -> Unit
) : RecyclerView.Adapter<GameAdapter.VH>() {

    class VH(v: View) : RecyclerView.ViewHolder(v) {
        val icon: ImageView = v.findViewById(R.id.ivIcon)
        val name: TextView = v.findViewById(R.id.tvName)
        val pkg: TextView = v.findViewById(R.id.tvPkg)
        val btnLaunch: ImageButton = v.findViewById(R.id.btnLaunch)
        val btnRemove: ImageButton = v.findViewById(R.id.btnRemove)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): VH {
        val v = LayoutInflater.from(parent.context).inflate(R.layout.item_game, parent, false)
        return VH(v)
    }

    override fun onBindViewHolder(holder: VH, position: Int) {
        val item = items[position]
        holder.name.text = item.name
        holder.pkg.text = item.pkg
        if (item.iconBytes != null) {
            val bm = BitmapFactory.decodeByteArray(item.iconBytes, 0, item.iconBytes.size)
            if (bm != null) holder.icon.setImageBitmap(bm)
        }
        holder.btnLaunch.setOnClickListener { onLaunch(item) }
        holder.btnRemove.setOnClickListener { onRemove(item) }
    }

    override fun getItemCount(): Int = items.size
}
