package com.example.balehong.data

object ReviewRepository {

    // Data sementara untuk mengisi halaman Review
    private val reviews = mutableListOf(
        Review(
            id = 1,
            name = "Nurul Fredd",
            message = "cocok buat yang cari tempat tinggal nyaman. Pemiliknya juga ramah dan komunikatif. Semoga segera ramai penghuni.",
            rating = 5
        ),
        Review(
            id = 2,
            name = "Evi Marliana",
            message = "Tempat nyaman, bersih, harga terjangkau",
            rating = 5
        ),
        Review(
            id = 3,
            name = "Rafli",
            message = "kost baru bangunan baru rapi lokasi strategis sukses selalu.",
            rating = 5
        ),
        Review(
            id = 4,
            name = "Asdyantoro",
            message = "Tempat yg nyaman untuk menginap di jogya, tempat bersih, rapi dan lux. Pelayanannya prima, bakal jadi tempat menginap kalau nanti sy ke Jogya lagi",
            rating = 5
        )
    )

    // Mengambil seluruh review
    fun getReviews(): List<Review> {
        return reviews.toList()
    }

    // Menambahkan review baru
    fun addReview(
        name: String,
        message: String,
        rating: Int
    ) {
        val newReview = Review(
            id = (reviews.maxOfOrNull { it.id } ?: 0) + 1,
            name = name,
            message = message,
            rating = rating
        )

        reviews.add(newReview)
    }

    // Menghitung rata-rata rating
    fun getAverageRating(): Double {
        if (reviews.isEmpty()) return 0.0

        return reviews.map { it.rating }.average()
    }

    // Mengambil jumlah review
    fun getTotalReviews(): Int {
        return reviews.size
    }
}