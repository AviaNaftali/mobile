package com.example.mobileproject.features.myPlaces

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.example.mobileproject.R
import com.example.mobileproject.databinding.ItemMyPlaceBinding
import com.example.mobileproject.model.Place
import com.squareup.picasso.Picasso
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class MyPlacesAdapter(
    private var places: List<Place>,
    private val onEditClick: (Place) -> Unit,
    private val onDeleteClick: (Place) -> Unit
) : RecyclerView.Adapter<MyPlacesAdapter.MyPlaceViewHolder>() {

    class MyPlaceViewHolder(val binding: ItemMyPlaceBinding) : RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): MyPlaceViewHolder {
        val binding = ItemMyPlaceBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return MyPlaceViewHolder(binding)
    }

    override fun onBindViewHolder(holder: MyPlaceViewHolder, position: Int) {
        val place = places[position]
        holder.binding.placeTitle.text = place.title
        holder.binding.placeDescription.text = place.description
        holder.binding.categoryText.text = place.category
        
        val sdf = SimpleDateFormat("MMM dd, yyyy", Locale.getDefault())
        holder.binding.timeAgo.text = sdf.format(Date(place.createdAt))

        if (place.imageUrl.isNotEmpty()) {
            Picasso.get().load(place.imageUrl).placeholder(R.drawable.ic_location).into(holder.binding.placeImage)
        } else {
            holder.binding.placeImage.setImageResource(R.drawable.ic_location)
        }

        holder.binding.editButton.setOnClickListener { onEditClick(place) }
        holder.binding.deleteButton.setOnClickListener { onDeleteClick(place) }
    }

    override fun getItemCount() = places.size

    fun updatePlaces(newPlaces: List<Place>) {
        places = newPlaces
        notifyDataSetChanged()
    }
}
