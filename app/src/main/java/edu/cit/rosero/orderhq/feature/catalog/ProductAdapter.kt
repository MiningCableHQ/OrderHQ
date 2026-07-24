package edu.cit.rosero.orderhq.feature.catalog

import android.graphics.BitmapFactory
import android.util.Base64
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import edu.cit.rosero.orderhq.R
import edu.cit.rosero.orderhq.core.model.Product

class ProductAdapter(
    private val products: List<Product>,
    private val onItemClick: (Product) -> Unit,
) : RecyclerView.Adapter<ProductAdapter.ViewHolder>() {

    inner class ViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val tvProductName: TextView = view.findViewById(R.id.tvProductName)
        val ivProductImage: ImageView = view.findViewById(R.id.ivProductImage)

        init {
            view.setOnClickListener {
                val position = bindingAdapterPosition
                if (position != RecyclerView.NO_POSITION) {
                    onItemClick(products[position])
                }
            }
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.item_product, parent, false)
        return ViewHolder(view)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val product = products[position]
        holder.tvProductName.text = product.name
        
        if (!product.image.isNullOrEmpty()) {
            try {
                val bytes = Base64.decode(product.image, Base64.DEFAULT)
                val bitmap = BitmapFactory.decodeByteArray(bytes, 0, bytes.size)
                holder.ivProductImage.setImageBitmap(bitmap)
                holder.ivProductImage.imageTintList = null
                holder.ivProductImage.setPadding(0, 0, 0, 0)
                holder.ivProductImage.scaleType = ImageView.ScaleType.CENTER_CROP
            } catch (e: Exception) {
                holder.ivProductImage.setImageResource(R.drawable.ic_placeholder_image)
                holder.ivProductImage.imageTintList = android.content.res.ColorStateList.valueOf(android.graphics.Color.parseColor("#555555"))
                holder.ivProductImage.setPadding(40, 40, 40, 40)
                holder.ivProductImage.scaleType = ImageView.ScaleType.CENTER_INSIDE
            }
        } else {
            holder.ivProductImage.setImageResource(R.drawable.ic_placeholder_image)
            holder.ivProductImage.imageTintList = android.content.res.ColorStateList.valueOf(android.graphics.Color.parseColor("#555555"))
            holder.ivProductImage.setPadding(40, 40, 40, 40)
            holder.ivProductImage.scaleType = ImageView.ScaleType.CENTER_INSIDE
        }
    }

    override fun getItemCount() = products.size
}
