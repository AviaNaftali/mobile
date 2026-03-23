package com.example.mobileproject.features.feed

import android.content.Context
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.example.mobileproject.R
import com.example.mobileproject.databinding.ItemPostBinding
import com.example.mobileproject.model.Place
import com.example.mobileproject.repository.users.UserRepository
import com.squareup.picasso.Picasso
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class FeedAdapter(context: Context, private var places: List<Place>) : RecyclerView.Adapter<FeedAdapter.FeedViewHolder>() {

    private val userRepository = UserRepository(context)

    class FeedViewHolder(val binding: ItemPostBinding) : RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): FeedViewHolder {
        val binding = ItemPostBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return FeedViewHolder(binding)
    }

    override fun onBindViewHolder(holder: FeedViewHolder, position: Int) {
        val place = places[position]
        holder.binding.placeTitle.text = place.title
        holder.binding.placeDescription.text = place.description
        holder.binding.categoryText.text = place.category
        
        val sdf = SimpleDateFormat("MMM dd, yyyy", Locale.getDefault())
        holder.binding.postDate.text = sdf.format(Date(place.createdAt))

        if (place.imageUrl.isNotEmpty()) {
            Picasso.get().load(place.imageUrl).placeholder(R.drawable.ic_location).into(holder.binding.postImage)
        } else {
            holder.binding.postImage.setImageResource(R.drawable.ic_location)
        }

        // Fetch user info for the post
        userRepository.getUser(place.authorId) { user ->
            user?.let {
                holder.binding.userName.text = it.name
                if (it.profileImageUrl.isNotEmpty()) {
                    Picasso.get().load(it.profileImageUrl).placeholder(R.drawable.default_user).into(holder.binding.userAvatar)
                } else {
                    holder.binding.userAvatar.setImageResource(R.drawable.default_user)
                }
            }
        }
    }

    override fun getItemCount() = places.size

    fun updatePlaces(newPlaces: List<Place>) {
        places = newPlaces
        notifyDataSetChanged()
    }
}
