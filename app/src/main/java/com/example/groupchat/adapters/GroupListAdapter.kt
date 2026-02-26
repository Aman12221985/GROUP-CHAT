package com.example.groupchat.adapters

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.example.groupchat.databinding.ItemGroupBinding
import com.example.groupchat.models.Group
import com.example.groupchat.utils.DateTimeUtils

/**
 * Adapter for displaying list of groups
 */
class GroupListAdapter(
    private val onGroupClick: (Group) -> Unit
) : ListAdapter<Group, GroupListAdapter.GroupViewHolder>(GroupDiffCallback()) {
    
    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): GroupViewHolder {
        val binding = ItemGroupBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )
        return GroupViewHolder(binding, onGroupClick)
    }
    
    override fun onBindViewHolder(holder: GroupViewHolder, position: Int) {
        holder.bind(getItem(position))
    }
    
    class GroupViewHolder(
        private val binding: ItemGroupBinding,
        private val onGroupClick: (Group) -> Unit
    ) : RecyclerView.ViewHolder(binding.root) {
        
        fun bind(group: Group) {
            binding.tvGroupName.text = group.groupName
            binding.tvGroupId.text = "ID: ${group.groupId}"
            binding.tvMemberCount.text = "${group.memberUserIds.size} members"
            
            // Show last message if available
            if (group.lastMessage.isNotEmpty()) {
                binding.tvLastMessage.text = group.lastMessage
                binding.tvLastMessageTime.text = DateTimeUtils.formatRelativeTime(group.lastMessageTime)
            } else {
                binding.tvLastMessage.text = "No messages yet"
                binding.tvLastMessageTime.text = ""
            }
            
            binding.root.setOnClickListener {
                onGroupClick(group)
            }
        }
    }
    
    private class GroupDiffCallback : DiffUtil.ItemCallback<Group>() {
        override fun areItemsTheSame(oldItem: Group, newItem: Group): Boolean {
            return oldItem.groupId == newItem.groupId
        }
        
        override fun areContentsTheSame(oldItem: Group, newItem: Group): Boolean {
            return oldItem == newItem
        }
    }
}
