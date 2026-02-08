package com.socialseller.newclothcrew.model.wishlist.addtowishlist

data class AddToWishListResponse(
    val message : String,
    val wishlistItem : WishListItem

)

data class WishListItem(
    val id : String,
    val productId : String,
    val userId : String,
    val createdAt : String,
    val updatedAt : String
)
