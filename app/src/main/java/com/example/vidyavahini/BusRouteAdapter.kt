package com.example.vidyavahini

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.example.vidyavahini.models.BusRoute

class BusRouteAdapter(
    private val routes: List<BusRoute>,
    private val onRouteClick: (BusRoute) -> Unit,
    private val onFavoriteClick: (BusRoute) -> Unit
) : RecyclerView.Adapter<BusRouteAdapter.RouteViewHolder>() {

    class RouteViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val text1: TextView = view.findViewById(R.id.tvItemRouteName)
        val text2: TextView = view.findViewById(R.id.tvItemRoutePoints)
        val ivFavorite: android.widget.ImageView = view.findViewById(R.id.ivFavorite)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): RouteViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_bus_route, parent, false)
        return RouteViewHolder(view)
    }

    override fun onBindViewHolder(holder: RouteViewHolder, position: Int) {
        val route = routes[position]
        holder.text1.text = route.routeName
        holder.text2.text = "${route.startPoint} to ${route.endPoint}"
        
        if (route.isFavorite) {
            holder.ivFavorite.setImageResource(android.R.drawable.btn_star_big_on)
            holder.ivFavorite.setColorFilter(holder.itemView.context.getColor(R.color.secondary))
        } else {
            holder.ivFavorite.setImageResource(android.R.drawable.btn_star_big_off)
            holder.ivFavorite.setColorFilter(holder.itemView.context.getColor(R.color.outline))
        }

        holder.ivFavorite.setOnClickListener {
            onFavoriteClick(route)
        }

        holder.itemView.setOnClickListener {
            onRouteClick(route)
        }
    }

    override fun getItemCount() = routes.size
}
