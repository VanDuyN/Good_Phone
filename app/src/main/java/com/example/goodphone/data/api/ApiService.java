package com.example.goodphone.data.api;

import com.example.goodphone.data.model.Address;
import com.example.goodphone.data.model.Brand;
import com.example.goodphone.data.model.Cart;
import com.example.goodphone.data.model.Chat;
import com.example.goodphone.data.model.ChatMessage;
import com.example.goodphone.data.model.ChatMessages;
import com.example.goodphone.data.model.Customer;
import com.example.goodphone.data.model.Delivery;
import com.example.goodphone.data.model.Discount;
import com.example.goodphone.data.model.DiscountInput;
import com.example.goodphone.data.model.DiscountLimits;
import com.example.goodphone.data.model.HomeSections;
import com.example.goodphone.data.model.ItemList;
import com.example.goodphone.data.model.MyReview;
import com.example.goodphone.data.model.Order;
import com.example.goodphone.data.model.OrderRequest;
import com.example.goodphone.data.model.Page;
import com.example.goodphone.data.model.Product;
import com.example.goodphone.data.model.ProductEvent;
import com.example.goodphone.data.model.ProductIds;
import com.example.goodphone.data.model.ProductInput;
import com.example.goodphone.data.model.ProductSummary;
import com.example.goodphone.data.model.Quote;
import com.example.goodphone.data.model.Requests;
import com.example.goodphone.data.model.Review;
import com.example.goodphone.data.model.ReviewInput;
import com.example.goodphone.data.model.ReviewPage;
import com.example.goodphone.data.model.SalesReport;
import com.example.goodphone.data.model.Session;
import com.example.goodphone.data.model.Stats;
import com.example.goodphone.data.model.User;

import okhttp3.MultipartBody;
import okhttp3.ResponseBody;

import retrofit2.Call;
import retrofit2.http.Body;
import retrofit2.http.DELETE;
import retrofit2.http.GET;
import retrofit2.http.Header;
import retrofit2.http.Headers;
import retrofit2.http.Multipart;
import retrofit2.http.PATCH;
import retrofit2.http.POST;
import retrofit2.http.PUT;
import retrofit2.http.Part;
import retrofit2.http.Path;
import retrofit2.http.Query;
import retrofit2.http.QueryMap;
import retrofit2.http.Streaming;

import java.util.Map;

/** Every backend route the app uses. The contract is docs/API.md in the backend repository. */
public interface ApiService {
    /** What a request accepts that is answered with events for as long as it stays open. */
    String EVENT_STREAM = "text/event-stream";


    // Auth and profile

    @POST("auth/register")
    Call<Session> register(@Body Requests.Register body);

    @POST("auth/login")
    Call<Session> login(@Body Requests.Login body);

    @POST("auth/refresh")
    Call<Session> refresh(@Body Requests.RefreshToken body);

    @POST("auth/logout")
    Call<Void> logout(@Body Requests.RefreshToken body);

    @GET("me")
    Call<User> me();

    @PATCH("me")
    Call<User> updateMe(@Body Requests.UpdateProfile body);

    @POST("me/password")
    Call<Void> changePassword(@Body Requests.ChangePassword body);

    @POST("auth/password-reset/request")
    Call<Void> requestPasswordReset(@Body Requests.Email body);

    @POST("auth/password-reset/confirm")
    Call<Void> confirmPasswordReset(@Body Requests.PasswordReset body);

    @POST("me/email")
    Call<Void> requestEmailChange(@Body Requests.ChangeEmail body);

    @POST("me/email/confirm")
    Call<User> confirmEmailChange(@Body Requests.Code body);

    @POST("me/delete")
    Call<Void> deleteAccount(@Body Requests.Password body);

    // Products

    @GET("products")
    Call<Page<ProductSummary>> products(@QueryMap Map<String, String> query);

    @GET("products/home")
    Call<HomeSections> home(@Query("limit") int limit);

    @GET("brands")
    Call<ItemList<Brand>> brands();

    @GET("products/{id}")
    Call<Product> product(@Path("id") String id);

    @GET("products/{id}/related")
    Call<ItemList<ProductSummary>> relatedProducts(@Path("id") String id);

    /** Like {@link #products}, with the hidden ones. */
    @GET("admin/products")
    Call<Page<ProductSummary>> allProducts(@QueryMap Map<String, String> query);

    @GET("admin/products/{id}")
    Call<Product> anyProduct(@Path("id") String id);

    @GET("admin/products/{id}/history")
    Call<Page<ProductEvent>> productHistory(@Path("id") String id, @Query("page") int page);

    @POST("admin/products")
    Call<Product> createProduct(@Body ProductInput body);

    @PATCH("admin/products/{id}")
    Call<Product> updateProduct(@Path("id") String id, @Body ProductInput body);

    @Multipart
    @PUT("admin/products/{id}/image")
    Call<Product> uploadProductImage(@Path("id") String id, @Part MultipartBody.Part image);

    @Multipart
    @POST("admin/products/{id}/photos")
    Call<Product> addProductPhoto(@Path("id") String id, @Part MultipartBody.Part image);

    @DELETE("admin/products/{id}/photos/{photoId}")
    Call<Void> deleteProductPhoto(@Path("id") String id, @Path("photoId") String photoId);

    @DELETE("admin/products/{id}")
    Call<Void> deleteProduct(@Path("id") String id);

    // Cart

    @GET("cart")
    Call<Cart> cart();

    @POST("cart/items")
    Call<Cart> addToCart(@Body Requests.CartItem body);

    @PUT("cart/items/{productId}")
    Call<Cart> setCartQuantity(@Path("productId") String productId, @Body Requests.Quantity body);

    @DELETE("cart/items/{productId}")
    Call<Cart> removeFromCart(@Path("productId") String productId);

    @DELETE("cart")
    Call<Cart> clearCart();

    // Addresses

    @GET("addresses")
    Call<ItemList<Address>> addresses();

    @POST("addresses")
    Call<Address> createAddress(@Body Address body);

    @PATCH("addresses/{id}")
    Call<Address> updateAddress(@Path("id") String id, @Body Address body);

    @DELETE("addresses/{id}")
    Call<Void> deleteAddress(@Path("id") String id);

    // Checkout and orders

    @POST("orders/quote")
    Call<Quote> quote(@Body OrderRequest body);

    @POST("orders")
    Call<Order> placeOrder(@Header("Idempotency-Key") String key, @Body OrderRequest body);

    @POST("orders/lookup")
    Call<Order> lookupOrder(@Body Requests.Lookup body);

    @POST("orders/lookup/cancel")
    Call<Order> cancelByLookup(@Body Requests.LookupCancel body);

    @GET("products/{id}/reviews")
    Call<ReviewPage> reviews(@Path("id") String productId, @Query("rating") Integer stars,
                             @Query("page") int page, @Query("limit") int limit);

    @GET("products/{id}/reviews/me")
    Call<MyReview> myReview(@Path("id") String productId);

    @PUT("products/{id}/reviews/me")
    Call<Review> saveReview(@Path("id") String productId, @Body ReviewInput review);

    @DELETE("products/{id}/reviews/me")
    Call<Void> deleteMyReview(@Path("id") String productId);

    @GET("admin/reviews")
    Call<Page<Review>> allReviews(@Query("product") String productId,
                                  @Query("answered") Boolean answered, @Query("page") int page,
                                  @Query("limit") int limit);

    @PUT("admin/reviews/{id}/reply")
    Call<Review> replyToReview(@Path("id") String reviewId, @Body Requests.Reply reply);

    @DELETE("admin/reviews/{id}/reply")
    Call<Void> deleteReply(@Path("id") String reviewId);

    @DELETE("admin/reviews/{id}")
    Call<Void> deleteReview(@Path("id") String reviewId);

    @GET("me/favourites")
    Call<Page<ProductSummary>> favourites(@Query("page") int page, @Query("limit") int limit);

    @GET("me/favourites/ids")
    Call<ProductIds> favouriteIds();

    @PUT("me/favourites/{productId}")
    Call<Void> addFavourite(@Path("productId") String productId);

    @DELETE("me/favourites/{productId}")
    Call<Void> removeFavourite(@Path("productId") String productId);

    @GET("me/stock-alerts")
    Call<ProductIds> stockAlerts();

    @PUT("me/stock-alerts/{productId}")
    Call<Void> addStockAlert(@Path("productId") String productId);

    @DELETE("me/stock-alerts/{productId}")
    Call<Void> removeStockAlert(@Path("productId") String productId);

    @GET("orders")
    Call<Page<Order>> orders(@QueryMap Map<String, String> query);

    @GET("orders/{id}")
    Call<Order> order(@Path("id") String id);

    @POST("orders/{id}/cancel")
    Call<Order> cancelOrder(@Path("id") String id, @Body Requests.Reason body);

    @PATCH("orders/{id}/delivery")
    Call<Order> changeDelivery(@Path("id") String id, @Body Delivery body);

    @POST("orders/{id}/confirm-received")
    Call<Order> confirmReceived(@Path("id") String id);

    @POST("orders/{id}/return")
    Call<Order> requestReturn(@Path("id") String id, @Body Requests.Reason body);

    // Admin orders

    /** A CSV file of the orders placed on these days, both yyyy-MM-dd and included. */
    @GET("admin/orders/export")
    Call<ResponseBody> exportOrders(@Query("from") String from, @Query("to") String to);

    /** Both days are yyyy-MM-dd and count; at most 366 of them. */
    @GET("admin/stats/sales")
    Call<SalesReport> sales(@Query("from") String from, @Query("to") String to);

    @GET("admin/stats")
    Call<Stats> stats();

    @GET("admin/customers")
    Call<Page<Customer>> customers(@QueryMap Map<String, String> query);

    @GET("admin/customers/{id}")
    Call<Customer> customer(@Path("id") String id);

    @POST("admin/customers/{id}/block")
    Call<Customer> blockCustomer(@Path("id") String id);

    @POST("admin/customers/{id}/unblock")
    Call<Customer> unblockCustomer(@Path("id") String id);

    @GET("admin/discounts")
    Call<Page<Discount>> discounts(@Query("page") int page, @Query("limit") int limit);

    @POST("admin/discounts")
    Call<Discount> createDiscount(@Body DiscountInput discount);

    @PATCH("admin/discounts/{code}")
    Call<Discount> switchDiscount(@Path("code") String code, @Body Requests.Active body);

    @PATCH("admin/discounts/{code}")
    Call<Discount> changeDiscount(@Path("code") String code, @Body DiscountLimits limits);

    @GET("admin/orders")
    Call<Page<Order>> adminOrders(@QueryMap Map<String, String> query);

    @GET("admin/orders/{id}")
    Call<Order> adminOrder(@Path("id") String id);

    @POST("admin/orders/{id}/advance")
    Call<Order> advanceOrder(@Path("id") String id, @Body Requests.Advance body);

    @POST("admin/orders/{id}/cancel")
    Call<Order> adminCancelOrder(@Path("id") String id, @Body Requests.Reason body);

    @POST("admin/orders/{id}/return/accept")
    Call<Order> acceptReturn(@Path("id") String id);

    @POST("admin/orders/{id}/return/reject")
    Call<Order> rejectReturn(@Path("id") String id, @Body Requests.Reason body);

    @POST("admin/orders/{id}/return/refund")
    Call<Order> refundReturn(@Path("id") String id, @Body Requests.Refund body);

    @PATCH("admin/orders/{id}/delivery")
    Call<Order> adminChangeDelivery(@Path("id") String id, @Body Delivery body);

    @GET("me/chat/messages")
    Call<ChatMessages> myChatMessages(@QueryMap Map<String, String> query);

    @POST("me/chat/messages")
    Call<ChatMessage> sendMyChatMessage(@Body Requests.ChatText body);

    /** Stays open and carries the messages of the signed-in customer's chat as they are sent. */
    @Streaming
    @Headers("Accept: " + EVENT_STREAM)
    @GET("me/chat/events")
    Call<ResponseBody> myChatEvents();

    @GET("admin/chats")
    Call<Page<Chat>> chats(@QueryMap Map<String, String> query);

    /** Stays open and carries the messages of every customer's chat as they are sent. */
    @Streaming
    @Headers("Accept: " + EVENT_STREAM)
    @GET("admin/chats/events")
    Call<ResponseBody> chatEvents();

    @GET("admin/chats/{customerId}/messages")
    Call<ChatMessages> chatMessages(@Path("customerId") String customerId,
                                    @QueryMap Map<String, String> query);

    @POST("admin/chats/{customerId}/messages")
    Call<ChatMessage> sendChatMessage(@Path("customerId") String customerId,
                                      @Body Requests.ChatText body);

    @POST("admin/chats/{customerId}/read")
    Call<Void> markChatRead(@Path("customerId") String customerId, @Body Requests.ReadUpTo body);
}
