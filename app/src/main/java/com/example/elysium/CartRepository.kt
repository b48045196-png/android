package com.example.elysium

data class CartItem(
    val name: String,
    val unitPrice: Int,
    val imageResId: Int,
    var quantity: Int = 1
)

object CartRepository {
    private val items = mutableListOf<CartItem>()

    fun getItems(): List<CartItem> = items.toList()

    fun addItem(item: CartItem) {
        val existingItem = items.firstOrNull {
            it.name == item.name && it.unitPrice == item.unitPrice && it.imageResId == item.imageResId
        }
        if (existingItem != null) {
            existingItem.quantity += item.quantity
        } else {
            items.add(item)
        }
    }

    fun removeItemAt(index: Int) {
        if (index in items.indices) {
            val item = items[index]
            if (item.quantity > 1) {
                item.quantity -= 1
            } else {
                items.removeAt(index)
            }
        }
    }

    fun getTotalPrice(): Int {
        return items.sumOf { it.unitPrice * it.quantity }
    }

    fun clear() {
        items.clear()
    }
}
