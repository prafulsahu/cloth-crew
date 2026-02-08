package com.socialseller.newclothcrew.adapter.notification

import android.graphics.Color
import android.graphics.Typeface
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.core.content.res.ResourcesCompat
import androidx.recyclerview.widget.RecyclerView
import com.socialseller.newclothcrew.R
import com.socialseller.newclothcrew.model.notitfication.NotificationsUI

class NotificationAdapter(
    private var notifications: List<NotificationsUI>,
    private val onClick: (NotificationsUI) -> Unit
) : RecyclerView.Adapter<NotificationAdapter.NotificationViewHolder>() {

    inner class NotificationViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val tvTitle: TextView = itemView.findViewById(R.id.tvNotificationTitle)
        val tvBody: TextView = itemView.findViewById(R.id.tvNotificationBody)
        val tvDate: TextView = itemView.findViewById(R.id.tvNotificationDate)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): NotificationViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_notification, parent, false)
        return NotificationViewHolder(view)
    }

    override fun onBindViewHolder(holder: NotificationViewHolder, position: Int) {
        val item = notifications[position]
        holder.tvTitle.text = item.title
        holder.tvBody.text = item.body
        holder.tvDate.text = item.createdAt

        val context = holder.itemView.context

        // Load fonts
        val boldFont = ResourcesCompat.getFont(context, R.font.inter_18pt_semi_bold)
        val regularFont = ResourcesCompat.getFont(context, R.font.inter_18pt_medium)

        if (item.isNew) {
            holder.itemView.setBackgroundColor(Color.parseColor("#FFF5D1"))  // light yellow
            holder.tvTitle.typeface = boldFont   // 🔥 Apply your bold font
        } else {
            holder.itemView.setBackgroundColor(Color.WHITE)
            holder.tvTitle.typeface = regularFont // 🔥 Apply your regular font
        }


        holder.itemView.setOnClickListener {
            onClick(item)
            // Mark as read (remove highlight)
            item.isNew = false
            notifyItemChanged(position)
        }
    }

    override fun getItemCount(): Int = notifications.size
    // 🔥 Add this
    fun updateList(newList: List<NotificationsUI>) {
        notifications = newList

        notifyDataSetChanged()
    }
}