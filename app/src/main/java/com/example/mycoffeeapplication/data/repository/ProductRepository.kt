// Repository providing catalog of coffee products and cakes.
package com.example.mycoffeeapplication.data.repository

import com.example.mycoffeeapplication.R
import com.example.mycoffeeapplication.data.model.BeanWeight
import com.example.mycoffeeapplication.data.model.Product
import com.example.mycoffeeapplication.data.model.ProductCategory
import com.example.mycoffeeapplication.data.model.ProductOption

class ProductRepository {
    fun getProducts(): List<Product> = listOf(
        Product(
            id = 1,
            name = "Arabica",
            description = "Smooth and aromatic",
            price = 750,
            prices = mapOf(
                BeanWeight.G250 to 750,
                BeanWeight.G500 to 1425,
                BeanWeight.KG1 to 2700
            ),
            imageRes = R.drawable.bean_photo_arabica,
            longDescription = "High-altitude Arabica beans offering a smooth, aromatic cup with delicate acidity, sweet caramel undertones, and a refined finish.",
            rating = 4.9,
            reviewCount = 310,
            category = ProductCategory.BEANS
        ),
        Product(
            id = 2,
            name = "Robusta",
            description = "Strong and bold",
            price = 550,
            prices = mapOf(
                BeanWeight.G250 to 550,
                BeanWeight.G500 to 1045,
                BeanWeight.KG1 to 1980
            ),
            imageRes = R.drawable.bean_photo_robusta,
            longDescription = "Robust and bold beans with high caffeine content, deep earthy notes, and a thick, dark crema ideal for an energizing espresso.",
            rating = 4.7,
            reviewCount = 180,
            category = ProductCategory.BEANS
        ),
        Product(
            id = 3,
            name = "Liberica",
            description = "Rare with woody notes",
            price = 1100,
            prices = mapOf(
                BeanWeight.G250 to 1100,
                BeanWeight.G500 to 2090,
                BeanWeight.KG1 to 3960
            ),
            imageRes = R.drawable.bean_photo_liberica,
            longDescription = "A rare and distinctive bean featuring unique floral and woody aromas with a bold, smoky finish for adventurous coffee lovers.",
            rating = 4.6,
            reviewCount = 95,
            category = ProductCategory.BEANS
        ),
        Product(
            id = 4,
            name = "Ethiopian Yirgacheffe",
            description = "Floral and fruity",
            price = 1250,
            prices = mapOf(
                BeanWeight.G250 to 1250,
                BeanWeight.G500 to 2375,
                BeanWeight.KG1 to 4500
            ),
            imageRes = R.drawable.bean_photo_yirgacheffe,
            longDescription = "Renowned for its bright acidity, complex floral bouquet, and distinct jasmine and citrus tasting notes. A world-class single origin.",
            rating = 4.9,
            reviewCount = 420,
            category = ProductCategory.BEANS
        ),
        Product(
            id = 5,
            name = "Colombian Supremo",
            description = "Rich and well balanced",
            price = 1000,
            prices = mapOf(
                BeanWeight.G250 to 1000,
                BeanWeight.G500 to 1900,
                BeanWeight.KG1 to 3600
            ),
            imageRes = R.drawable.bean_photo_colombian,
            longDescription = "Well-balanced Colombian coffee boasting a rich body, medium acidity, and subtle nutty-chocolate sweetness in every sip.",
            rating = 4.8,
            reviewCount = 275,
            category = ProductCategory.BEANS
        ),
        Product(
            id = 6,
            name = "Brazilian Santos",
            description = "Nutty with chocolate notes",
            price = 850,
            prices = mapOf(
                BeanWeight.G250 to 850,
                BeanWeight.G500 to 1615,
                BeanWeight.KG1 to 3060
            ),
            imageRes = R.drawable.bean_photo_santos,
            longDescription = "Smooth, low-acidity Brazilian coffee with prominent nutty flavors and a sweet chocolate finish. Perfect for daily brewing.",
            rating = 4.7,
            reviewCount = 190,
            category = ProductCategory.BEANS
        ),
        Product(
            id = 7,
            name = "Sumatra Mandheling",
            description = "Earthy and full bodied",
            price = 1050,
            prices = mapOf(
                BeanWeight.G250 to 1050,
                BeanWeight.G500 to 1995,
                BeanWeight.KG1 to 3780
            ),
            imageRes = R.drawable.bean_photo_sumatra,
            longDescription = "Heavy-bodied Indonesian coffee known for its low acidity, earthy herbal notes, and syrupy texture that lingers delightfully.",
            rating = 4.8,
            reviewCount = 215,
            category = ProductCategory.BEANS
        ),
        Product(
            id = 101,
            name = "Black Forest",
            description = "Chocolate sponge with cherries",
            price = 950,
            imageRes = R.drawable.black_forest_cake_feature,
            longDescription = "Chocolate sponge layered with whipped cream and cherries. A classic treat adorned with delicate chocolate shavings.",
            rating = 4.8,
            reviewCount = 245,
            category = ProductCategory.CAKES,
            options = listOf(
                ProductOption("1 lb", 950),
                ProductOption("2 lb", 1800),
                ProductOption("3 lb", 2600)
            )
        ),
        Product(
            id = 102,
            name = "Chocolate Truffle & Mousse",
            description = "Rich ganache and mousse",
            price = 1150,
            imageRes = R.drawable.chocolate_truffle_mousse,
            longDescription = "Moist chocolate sponge with rich ganache and silky chocolate mousse. An indulgent masterpiece crafted for true chocolate lovers.",
            rating = 4.9,
            reviewCount = 380,
            category = ProductCategory.CAKES,
            options = listOf(
                ProductOption("1 lb", 1150),
                ProductOption("2 lb", 2200),
                ProductOption("3 lb", 3200)
            )
        ),
        Product(
            id = 103,
            name = "Red Velvet",
            description = "Cocoa with cream cheese",
            price = 1200,
            imageRes = R.drawable.red_velvet,
            longDescription = "Mild cocoa cake with a red hue and cream cheese frosting. Elegant, velvety, and balanced with a subtle tang.",
            rating = 4.7,
            reviewCount = 195,
            category = ProductCategory.CAKES,
            options = listOf(
                ProductOption("1 lb", 1200),
                ProductOption("2 lb", 2300),
                ProductOption("3 lb", 3350)
            )
        ),
        Product(
            id = 104,
            name = "Butterscotch",
            description = "Caramel praline and cream",
            price = 900,
            imageRes = R.drawable.butterscotch,
            longDescription = "Sponge layered with caramel butterscotch praline and cream. Offers a delightful crunch paired with smooth sweetness.",
            rating = 4.6,
            reviewCount = 160,
            category = ProductCategory.CAKES,
            options = listOf(
                ProductOption("1 lb", 900),
                ProductOption("2 lb", 1700),
                ProductOption("3 lb", 2450)
            )
        ),
        Product(
            id = 105,
            name = "Tiramisu",
            description = "Coffee-soaked with mascarpone",
            price = 1300,
            imageRes = R.drawable.tiramishu,
            longDescription = "Coffee-soaked sponge layers with mascarpone cream and cocoa. An authentic Italian-inspired delight with bold espresso notes.",
            rating = 4.9,
            reviewCount = 410,
            category = ProductCategory.CAKES,
            options = listOf(
                ProductOption("1 lb", 1300),
                ProductOption("2 lb", 2500),
                ProductOption("3 lb", 3650)
            )
        ),
        Product(
            id = 106,
            name = "Cheesecake",
            description = "Cream cheese on biscuit base",
            price = 1400,
            imageRes = R.drawable.cheesecake,
            longDescription = "Rich cream cheese filling on a biscuit base. Silky, dense, and perfectly baked for an exquisite dessert experience.",
            rating = 4.8,
            reviewCount = 290,
            category = ProductCategory.CAKES,
            options = listOf(
                ProductOption("1 lb", 1400),
                ProductOption("2 lb", 2700),
                ProductOption("3 lb", 3900)
            )
        )
    )
}
