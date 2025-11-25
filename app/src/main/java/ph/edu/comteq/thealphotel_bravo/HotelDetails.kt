package ph.edu.comteq.thealphotel_bravo

data class HotelDetails(
    val hotel_id: Int,
    val hotel_name: String,
    val guest_reviews: GuestReview,
    val rooms: List<Room>
)