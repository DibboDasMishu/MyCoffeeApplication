// Provides static datasets such as cities and delivery areas.
package com.example.mycoffeeapplication.data.source

object StaticDataSource {
    val cityAreasMap = mapOf(
        "Dhaka" to listOf("Dhanmondi", "Gulshan", "Banani", "Uttara", "Mirpur", "Mohammadpur", "Motijheel", "Bashundhara", "Badda", "Farmgate"),
        "Chattogram" to listOf("GEC Circle", "Agrabad", "Nasirabad", "Khulshi", "Halishahar", "Pahartali", "Chawkbazar"),
        "Sylhet" to listOf("Zindabazar", "Ambarkhana", "Subid Bazar", "Upashahar", "Amberkhana", "Shahjalal Upashahar", "Tilagor"),
        "Rajshahi" to listOf("Shaheb Bazar", "Uposhohor", "Kazla", "Motihar", "Boalia"),
        "Khulna" to listOf("Sonadanga", "Khalishpur", "Daulatpur", "Boyra", "Shiromoni"),
        "Barishal" to listOf("Sagardi", "Nathullabad", "Rupatoli", "Kashipur"),
        "Rangpur" to listOf("Jahaj Company More", "Modern More", "Dhap", "Station Road"),
        "Mymensingh" to listOf("Ganginar Par", "Charpara", "Town Hall", "Kachijhuli"),
        "Cumilla" to listOf("Kandirpar", "Tomsom Bridge", "Race Course", "Jhautala"),
        "Gazipur" to listOf("Tongi", "Chowrasta", "Joydebpur", "Konabari"),
        "Narayanganj" to listOf("Chashara", "Fatullah", "Siddhirganj", "Bandar")
    )
}
