package com.example.loginapp

import android.content.Context
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.CheckBox
import android.widget.ImageButton
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.example.loginapp.model.Reminder

class ReminderAdapter(
    private val context: Context,
    private val reminders: List<Reminder>,
    private val selectedItems: MutableSet<Int>,
    private val isMultiSelectModeProvider: () -> Boolean,
    private val setMultiSelectMode: (Boolean) -> Unit,
    private val listener: ReminderActionListener
) : RecyclerView.Adapter<ReminderAdapter.ReminderViewHolder>() {

    interface ReminderActionListener {
        fun onEditClick(index: Int)
        fun onDeleteClick(index: Int)
    }

    inner class ReminderViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val titleText: TextView = itemView.findViewById(R.id.reminderText)
        val checkbox: CheckBox = itemView.findViewById(R.id.reminderCheckbox)
        val editButton: ImageButton = itemView.findViewById(R.id.editButton)
        val deleteButton: ImageButton = itemView.findViewById(R.id.deleteButton)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ReminderViewHolder {
        val view = LayoutInflater.from(context).inflate(R.layout.item_reminder, parent, false)
        return ReminderViewHolder(view)
    }

    override fun onBindViewHolder(holder: ReminderViewHolder, position: Int) {
        val reminder = reminders[position]
        val isMultiSelect = isMultiSelectModeProvider()

        holder.titleText.text = "${reminder.title} at ${reminder.toDisplayString()}"


        holder.checkbox.visibility = if (isMultiSelect) View.VISIBLE else View.GONE
        holder.checkbox.isChecked = selectedItems.contains(position)


        holder.itemView.setOnClickListener {
            if (isMultiSelect) {
                if (selectedItems.contains(position)) selectedItems.remove(position)
                else selectedItems.add(position)
                notifyItemChanged(position)
            }
        }


        holder.itemView.setOnLongClickListener {
            if (!isMultiSelectModeProvider()) {
                setMultiSelectMode(true)
                selectedItems.add(position)
                notifyDataSetChanged()
            }
            true
        }

        holder.checkbox.setOnClickListener {
            if (holder.checkbox.isChecked) selectedItems.add(position)
            else selectedItems.remove(position)
        }

        holder.editButton.setOnClickListener {
            listener.onEditClick(position)
        }

        holder.deleteButton.setOnClickListener {
            listener.onDeleteClick(position)
        }
    }

    override fun getItemCount(): Int = reminders.size
}
