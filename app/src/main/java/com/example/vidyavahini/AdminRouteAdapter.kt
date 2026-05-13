package com.example.vidyavahini

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.example.vidyavahini.models.BusRoute

class AdminRouteAdapter(
    private val routes: MutableList<BusRoute>,
    private val onDeleteClick: (BusRoute, Int) -> Unit,
    private val onEditClick: (BusRoute) -> Unit
) : RecyclerView.Adapter<AdminRouteAdapter.AdminViewHolder>() {

    class AdminViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val tvName: TextView = view.findViewById(R.id.tvAdminRouteName)
        val tvInfo: TextView = view.findViewById(R.id.tvAdminRouteInfo)
        val tvStops: TextView = view.findViewById(R.id.tvAdminRouteStops)
        val ivDelete: ImageView = view.findViewById(R.id.ivDeleteRoute)
        val ivEdit: ImageView = view.findViewById(R.id.ivEditRoute)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): AdminViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_admin_route, parent, false)
        return AdminViewHolder(view)
    }

    override fun onBindViewHolder(holder: AdminViewHolder, position: Int) {
        val route = routes[position]
        holder.tvName.text = route.routeName
        holder.tvInfo.text = "${route.startPoint} to ${route.endPoint}"
        holder.tvStops.text = "${route.stops.size} stops"

        holder.ivDelete.setOnClickListener {
            onDeleteClick(route, position)
        }

        holder.ivEdit.setOnClickListener {
            onEditClick(route)
        }
    }

    override fun getItemCount() = routes.size

    fun removeItem(position: Int) {
        routes.removeAt(position)
        notifyItemRemoved(position)
        notifyItemRangeChanged(position, routes.size)
    }

    fun updateItem(updatedRoute: BusRoute) {
        val index = routes.indexOfFirst { it.id == updatedRoute.id }
        if (index != -1) {
            routes[index] = updatedRoute
            notifyItemChanged(index)
        }
    }

    fun addItem(route: BusRoute) {
        routes.add(route)
        notifyItemInserted(routes.size - 1)
    }
}
