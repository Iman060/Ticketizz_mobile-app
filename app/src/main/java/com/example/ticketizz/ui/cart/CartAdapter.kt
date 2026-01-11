package com.example.ticketizz.ui.cart

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.example.ticketizz.R
import com.example.ticketizz.model.CartItem

class CartAdapter(
    private var cartItems: List<CartItem>,
    private val onRemoveClicked: (CartItem) -> Unit,
    private val onQuantityChanged: (CartItem, Int) -> Unit
) : RecyclerView.Adapter<CartAdapter.CartViewHolder>() {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): CartViewHolder {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.item_cart, parent, false)
        return CartViewHolder(view)
    }

    override fun onBindViewHolder(holder: CartViewHolder, position: Int) {
        val cartItem = cartItems[position]
        holder.bind(cartItem)
        
        holder.itemView.findViewById<android.widget.ImageButton>(R.id.btn_remove_item).setOnClickListener {
            onRemoveClicked(cartItem)
        }
        
        holder.itemView.findViewById<android.widget.ImageButton>(R.id.btnIncrease).setOnClickListener {
            onQuantityChanged(cartItem, cartItem.quantity + 1)
        }
        
        holder.itemView.findViewById<android.widget.ImageButton>(R.id.btnDecrease).setOnClickListener {
            if (cartItem.quantity > 1) {
                onQuantityChanged(cartItem, cartItem.quantity - 1)
            }
        }
    }

    override fun getItemCount(): Int = cartItems.size

    fun updateCart(newCartItems: List<CartItem>) {
        this.cartItems = newCartItems
        notifyDataSetChanged()
    }

    class CartViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        private val eventTitle: TextView = itemView.findViewById(R.id.cart_item_title)
        private val itemPrice: TextView = itemView.findViewById(R.id.cart_item_price) // Corrected ID to match XML
        private val itemQuantity: TextView = itemView.findViewById(R.id.cart_item_quantity)
        private val eventPoster: ImageView = itemView.findViewById(R.id.cart_item_image) // Corrected ID to match XML

        fun bind(cartItem: CartItem) {
            val context = itemView.context
            val imageResId = context.resources.getIdentifier(cartItem.event.posterImage, "drawable", context.packageName)
            if (imageResId != 0) {
                eventPoster.setImageResource(imageResId)
            } else {
                eventPoster.setImageResource(R.drawable.ic_lock) // Fallback image
            }
            eventTitle.text = cartItem.event.title
            itemPrice.text = String.format("$%.2f", cartItem.totalPrice)
            itemQuantity.text = cartItem.quantity.toString()
        }
    }
}
