package com.example.autogid

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView

class CarItemAdapter (
    private val items: List<Car>,
    private val onItemClick: (Car) -> Unit

): RecyclerView.Adapter<CarItemAdapter.CarItemHolder>() {
    class CarItemHolder(itemView: View): RecyclerView.ViewHolder(itemView) {
        val tv_CarName: TextView = itemView.findViewById(R.id.tv_carName)
        val tv_CarMialeage: TextView = itemView.findViewById(R.id.tv_carMilaege)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): CarItemHolder {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.car_card,parent,false)
        return CarItemHolder(view)
    }

    override fun onBindViewHolder(holder: CarItemHolder, position: Int) {
        val item = items[position]
        holder.tv_CarName.text = item.name
        holder.tv_CarMialeage.text = item.mileage
        holder.itemView.setOnClickListener { onItemClick(item) }
    }
    override fun getItemCount(): Int = items.size
}