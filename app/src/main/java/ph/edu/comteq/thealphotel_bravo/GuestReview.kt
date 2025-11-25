package ph.edu.comteq.thealphotel_bravo

data class GuestReview(
    val ratings_categories: List<Map<String, Double>>,
    val reviews_objects: List<ReviewObject>
)