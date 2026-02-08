package com.socialseller.newclothcrew.data.networklayer

import com.socialseller.newclothcrew.data.viewmodel.globalstore.BankDetailsResponse
import com.socialseller.newclothcrew.model.addmoney.AddMoneyRequest
import com.socialseller.newclothcrew.model.addmoney.AddMoneyResponse
import com.socialseller.newclothcrew.model.address.AddressDataResponse
import com.socialseller.newclothcrew.model.address.AddressRequest
import com.socialseller.newclothcrew.model.address.MyAddressResponse
import com.socialseller.newclothcrew.model.address.MyAddressSingle
import com.socialseller.newclothcrew.model.allproduct.AllProductResponse
import com.socialseller.newclothcrew.model.allproduct.collectionproduct.CollectionProductResponse
import com.socialseller.newclothcrew.model.appointments.AppointmentRequest
import com.socialseller.newclothcrew.model.appointments.AppointmentResponse
import com.socialseller.newclothcrew.model.buynow.BuyNowRequest
import com.socialseller.newclothcrew.model.buynow.BuyNowResponse
import com.socialseller.newclothcrew.model.cart.AddToCartRequest
import com.socialseller.newclothcrew.model.cart.AddToCartResponse
import com.socialseller.newclothcrew.model.cart.CartRemoveResponse
import com.socialseller.newclothcrew.model.cart.EmptyCartResponse
import com.socialseller.newclothcrew.model.cart.MyCartResponse
import com.socialseller.newclothcrew.model.globalbrand.StoreDataResponse
import com.socialseller.newclothcrew.model.globaldata.GlobalResponseData
import com.socialseller.newclothcrew.model.home.banner.BannerResponse
import com.socialseller.newclothcrew.model.home.bestseller.StoresResponse
import com.socialseller.newclothcrew.model.home.category.CategoryResponse
import com.socialseller.newclothcrew.model.home.collection.CollectionResponses
import com.socialseller.newclothcrew.model.login.SendOtpRequest
import com.socialseller.newclothcrew.model.login.SendOtpResponse
import com.socialseller.newclothcrew.model.login.UpdateProfileRequest
import com.socialseller.newclothcrew.model.login.UpdateProfileResponse
import com.socialseller.newclothcrew.model.login.UploadResponseItem
import com.socialseller.newclothcrew.model.login.VerifyOtpRequest
import com.socialseller.newclothcrew.model.login.VerifyOtpResponse
import com.socialseller.newclothcrew.model.measurement.MeasurementRequest
import com.socialseller.newclothcrew.model.measurement.MeasurementResponse
import com.socialseller.newclothcrew.model.notitfication.NotificationResponse
import com.socialseller.newclothcrew.model.order.OrderResponse
import com.socialseller.newclothcrew.model.orderdetails.CancelOrderRequest
import com.socialseller.newclothcrew.model.orderdetails.CancelOrderResponse
import com.socialseller.newclothcrew.model.orderdetails.OrderDetailsResponse
import com.socialseller.newclothcrew.model.orderdetails.ordervariant.OrderVariantDetailsResponse
import com.socialseller.newclothcrew.model.payondelivery.PayOnDeliveryRequest
import com.socialseller.newclothcrew.model.plan.BuyPlanRequest
import com.socialseller.newclothcrew.model.plan.BuyPlanResponse
import com.socialseller.newclothcrew.model.plan.PlanPhotoResponse
import com.socialseller.newclothcrew.model.plan.PlanResponse
import com.socialseller.newclothcrew.model.plan.PremiumPlanFormRequest
import com.socialseller.newclothcrew.model.plan.PremiumPlanFormResponse
import com.socialseller.newclothcrew.model.plan.PremiumPlanVerifyRequest
import com.socialseller.newclothcrew.model.plan.PremiumPlanVerifyResponse
import com.socialseller.newclothcrew.model.product.ProductResponse
import com.socialseller.newclothcrew.model.productdetails.ProductDetailsResponse
import com.socialseller.newclothcrew.model.profile.ProfileMeResponse
import com.socialseller.newclothcrew.model.rented.BookedProductResponse
import com.socialseller.newclothcrew.model.rented.ProductRentRequest
import com.socialseller.newclothcrew.model.rented.ProductRentResponse
import com.socialseller.newclothcrew.model.review.CreateReviewRequest
import com.socialseller.newclothcrew.model.review.CreateReviewResponse
import com.socialseller.newclothcrew.model.searchproduct.SearchProductResponse
import com.socialseller.newclothcrew.model.storehome.StoreCategoryResponse
import com.socialseller.newclothcrew.model.storehome.StoreCollectionResponse
import com.socialseller.newclothcrew.model.storelocation.CityResponse
import com.socialseller.newclothcrew.model.subcategory.SubcategoryResponse
import com.socialseller.newclothcrew.model.variantdetails.VariantDetailResponse
import com.socialseller.newclothcrew.model.wishlist.WishListRequest
import com.socialseller.newclothcrew.model.wishlist.WishListResponse
import com.socialseller.newclothcrew.model.wishlist.addtowishlist.AddToWishListResponse
import okhttp3.MultipartBody
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.HTTP
import retrofit2.http.Multipart
import retrofit2.http.PATCH
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Part
import retrofit2.http.Path
import retrofit2.http.Query

interface ApiService {
    @POST("store-users/send-otp")
    suspend fun sendOtp(@Body request: SendOtpRequest): SendOtpResponse

    @POST("store-users/verify-otp")
    suspend fun verifyOtp(@Body request: VerifyOtpRequest): VerifyOtpResponse

    @GET("store-users/me")
    suspend fun getProfile(): ProfileMeResponse


    @POST("measurements")
    suspend fun addMeasurement(@Body measurementRequest: MeasurementRequest): MeasurementResponse

    @PATCH("measurements/{userId}")
    suspend fun updateMeasurement(
        @Path("userId") userId: Int,@Body measurementRequest: MeasurementRequest): MeasurementResponse


    @Multipart
    @POST("uploads")
    suspend fun uploadProfileImage(
        @Part image: MultipartBody.Part
    ): List<UploadResponseItem>

    @PUT("store-users/{id}")
    suspend fun updateProfile(
        @Path("id") userId: Int,
        @Body request: UpdateProfileRequest
    ): UpdateProfileResponse

    @GET("categories")
    suspend fun getCategories(): CategoryResponse

    @GET("store-banners")
    suspend fun getBanners(): BannerResponse

    @GET("collections")
    suspend fun getCollections(): Response<CollectionResponses>

    @GET("collections/{collectionId}/products")
    suspend fun getCollectionProducts(
        @Path("collectionId") collectionId: Int,
        @Query("pagination[page]") page: Int,
        @Query("pagination[pageSize]") pageSize: Int
    ): CollectionProductResponse

    @GET("collections/{collectionId}/products")
    suspend fun getFirstCollectionProducts(
        @Path("collectionId") collectionId: Int,
        @Query("pagination[page]") page: Int = 1,
        @Query("pagination[pageSize]") pageSize: Int = 10
    ): CollectionProductResponse


//    @GET("store-banners")
//    suspend fun getFestivalCollections(): CollectionResponse

    //Get stores by best seller
    @GET("stores")
    suspend fun getStores(
        @Query("is_best_seller") isBestSeller: Boolean,
    ): StoresResponse

    @GET("stores")
    suspend fun getStoresByCity(
        @Query("city") city: String,
    ): StoresResponse

    @GET("stores/list/city")
    suspend fun getCities(): CityResponse

//    @GET("categories/{id}/products")
//    suspend fun getProducts(
//        @Path("id") categoryId: Int,
//        @Query("pagination[page]") page: Int,
//        @Query("pagination[pageSize]") pageSize: Int
//    ): AllProductResponse

    @GET("sub-categories/{id}/products")
    suspend fun getProducts(
        @Path("id") categoryId: Int,
        @Query("pagination[page]") page: Int,
        @Query("pagination[pageSize]") pageSize: Int
    ): AllProductResponse

    @GET("products/{id}")
    suspend fun getProductDetails(
        @Path("id") id: Int
    ): Response<ProductDetailsResponse>

    @POST("cart/add")
    suspend fun addToCart(@Body request: AddToCartRequest): Response<AddToCartResponse>

    @GET("variants/{variantId}")
    suspend fun getVariant(
        @Path("variantId") variantId: Int
    ): Response<VariantDetailResponse>


    @GET("cart/me")
    suspend fun getMyCart(): Response<MyCartResponse>

    @POST("address")
    suspend fun addAddress(@Body request: AddressRequest): Response<AddressDataResponse>

    @PUT("address/{id}")
    suspend fun editAddress(
        @Body request: AddressRequest,
        @Path("id") id: Int
    ): Response<AddressDataResponse>

    @GET("address")
    suspend fun getMyAddress(): Response<MyAddressResponse>

    @GET("address/{id}")
    suspend fun getMyAddressById(@Path("id") id: Int): Response<MyAddressSingle>

    @POST("orders/checkout/razorpay")
    suspend fun placeOrderByPayOnDelivery(@Body payOnDeliveryRequest: PayOnDeliveryRequest): Response<BuyNowResponse>

    @POST("orders/checkout/wallet")
    suspend fun useWallet(@Body payOnDeliveryRequest: PayOnDeliveryRequest) : Response<BuyNowResponse>

    @POST("orders/checkout/razorpay")
    suspend fun buyNow(@Body buyNowModel: BuyNowRequest): Response<BuyNowResponse>
    //orders/verify/razorpay

    @POST("orders/verify/razorpay")
    suspend fun buyOrderVerify(@Body premiumPlanVerifyRequest: PremiumPlanVerifyRequest): Response<PremiumPlanVerifyResponse>

    @DELETE("cart/empty")
    suspend fun emptyCart(): Response<EmptyCartResponse>

    @DELETE("cart/remove/{variantId}")
    suspend fun removeFromCart(@Path("variantId") variantId: Int): Response<CartRemoveResponse>

    @GET("order-variants/store-users")
    suspend fun getOrders(
        @Query("status") status: String? = null,
        @Query("pagination[page]") page: Int,
        @Query("pagination[pageSize]") pageSize: Int,
    ): OrderResponse

    @GET("productBooking/getBookings/{id}")
    suspend fun getBookingOrder(
        @Path("id") id: Int
    ): Response<BookedProductResponse>

    @GET("orders/{id}")
    suspend fun getOrderDetails(
        @Path("id") id: Int
    ): Response<OrderDetailsResponse>

    @GET("order-variants/{orderId}")
    suspend fun getOrderVariantDetails(
        @Path("orderId") id: Int
    ): Response<OrderVariantDetailsResponse>

    @PUT("order-variants/{orderVariantId}/cancel")
    suspend fun cancelOrder(
        @Path("orderVariantId") orderVariantId: Int,
        @Body request: CancelOrderRequest

    ): Response<CancelOrderResponse>


    //Single stores api
    @GET("store-products/{id}/products")
    suspend fun getProductFromStore(
        @Path("id") storeId: Int,
    ): ProductResponse

    @GET("store-products/{id}/categories")
    suspend fun getStoreCategories(
        @Path("id") id: Int
    ): Response<StoreCategoryResponse>

    @GET("store-products/{id}/collections")
    suspend fun getStoreCollection(
        @Path("id") id: Int
    ): Response<StoreCollectionResponse>


    @GET("search/products")
    suspend fun searchProducts(
        @Query("pagination[page]") page: Int,
        @Query("pagination[pageSize]") pageSize: Int,
        @Query("qs") query: String
    ): Response<SearchProductResponse>

    /*Wish list */

    @POST("wishlist")
    suspend fun addToWishList(@Body wishListRequest: WishListRequest): Response<AddToWishListResponse>

    @GET("wishlist")
    suspend fun getWishList(): Response<WishListResponse>

    @HTTP(method = "DELETE", path = "wishlist", hasBody = true)
    suspend fun deleteWishList(@Body wishListRequest: WishListRequest): Response<WishListResponse>

    @GET("store-plans")
    suspend fun storesPlans(): Response<PlanResponse>

    @POST("store-subscriptions/checkout")
    suspend fun buyPlans(@Body buyPlanResponse: BuyPlanRequest): Response<BuyPlanResponse>

    @POST("premiumPlanForm")
    suspend fun premiumPlanForm(@Body premiumPlanFormRequest: PremiumPlanFormRequest): Response<PremiumPlanFormResponse>


    @GET("store-globals")
    suspend fun storeGlobals(): Response<GlobalResponseData>

    @GET("admin/bank-details")
    suspend fun getBankDetails() : Response<BankDetailsResponse>

    @POST("add-money-request")
    suspend fun addMoney(@Body request: AddMoneyRequest): Response<AddMoneyResponse>

    @POST("store-subscriptions/verify")
    suspend fun planVerify(@Body premiumPlanVerifyRequest: PremiumPlanVerifyRequest): Response<PremiumPlanVerifyResponse>

    @POST("productBooking/book")
    suspend fun productRent(@Body productRentRequest: ProductRentRequest): Response<ProductRentResponse>

    @POST("productBooking/verify")
    suspend fun productBookingVerify(@Body premiumPlanVerifyRequest: PremiumPlanVerifyRequest): Response<PremiumPlanVerifyResponse>

    @GET("store-global-brands")
    suspend fun getStoreGlobal(): Response<StoreDataResponse>

    @POST("appointments")
    suspend fun appointment(@Body appointmentRequest: AppointmentRequest): Response<AppointmentResponse>

    @POST("review")
    suspend fun createReview(@Body createReviewRequest: CreateReviewRequest) : Response<CreateReviewResponse>

    @GET("AppNotification/my")
    suspend fun getNotification(): Response<NotificationResponse>

    @GET("AppNotification")
    suspend fun myAppNotification(): Response<NotificationResponse>


    @GET("store-plans/photo")
    suspend fun getPlanPhoto(): Response<PlanPhotoResponse>

    @GET("categories/{categoryId}")
    suspend fun getSubcategories(@Path("categoryId") categoryId: Int): Response<SubcategoryResponse>




}