package se.apps.arctic.prismat.data.local

import se.apps.arctic.prismat.domain.SupportedStores
import se.apps.arctic.prismat.domain.model.Discount
import kotlin.math.roundToInt

object TestData {
    val willysDiscounts = listOf(
        Discount(id = 1, title = "Arla Mellanmjölk 1.5L", subtitle = "Mejeri", price = "19 kr", discount = 15, comparePrice = "12.67 kr/l", store = SupportedStores.WILLYS, isSelected = false, onWatchlist = false),
        Discount(id = 2, title = "Gevalia Mellanrost Bryggkaffe 500g", subtitle = "Kaffe & Te", price = "49 kr", discount = 30, comparePrice = "98 kr/kg", store = SupportedStores.WILLYS, isSelected = false, onWatchlist = false),
        Discount(id = 3, title = "Bregott Extra Salta 600g", subtitle = "Smör & Matfett", price = "55 kr", discount = 20, comparePrice = "91.67 kr/kg", store = SupportedStores.WILLYS, isSelected = false, onWatchlist = false),
        Discount(id = 4, title = "Ekologiska Ägg 10-pack", subtitle = "Ägg & Fågel", price = "38 kr", discount = 18, comparePrice = "3.80 kr/st", store = SupportedStores.WILLYS, isSelected = false, onWatchlist = false),
        Discount(id = 5, title = "Coca-Cola Zero 1.5L", subtitle = "Dryck", price = "22 kr", discount = 25, comparePrice = "14.67 kr/l", store = SupportedStores.WILLYS, isSelected = false, onWatchlist = false),
        Discount(id = 6, title = "Vispgrädde 36% 5dl", subtitle = "Mejeri", price = "24 kr", discount = 15, comparePrice = "48 kr/l", store = SupportedStores.WILLYS, isSelected = false, onWatchlist = false),
        Discount(id = 7, title = "Kycklingfilé 1kg", subtitle = "Kött & Fågel", price = "99 kr", discount = 22, comparePrice = "99 kr/kg", store = SupportedStores.WILLYS, isSelected = false, onWatchlist = false),
        Discount(id = 8, title = "Färsk Oxfilé ca 800g", subtitle = "Kött & Chark", price = "399 kr", discount = 20, comparePrice = "498.75 kr/kg", store = SupportedStores.WILLYS, isSelected = false, onWatchlist = false),
        Discount(id = 9, title = "Keso Original 500g", subtitle = "Mejeri", price = "29 kr", discount = 18, comparePrice = "58 kr/kg", store = SupportedStores.WILLYS, isSelected = false, onWatchlist = false),
        Discount(id = 10, title = "Arla Smör 500g", subtitle = "Smör & Matfett", price = "49 kr", discount = 25, comparePrice = "98 kr/kg", store = SupportedStores.WILLYS, isSelected = false, onWatchlist = false),
        Discount(id = 11, title = "Haribo Guttis 150g", subtitle = "Godsaker", price = "15 kr", discount = 33, comparePrice = "100 kr/kg", store = SupportedStores.WILLYS, isSelected = false, onWatchlist = false),
        Discount(id = 12, title = "O'Boy Original 1kg", subtitle = "Skafferi", price = "45 kr", discount = 20, comparePrice = "45 kr/kg", store = SupportedStores.WILLYS, isSelected = false, onWatchlist = false),
        Discount(id = 13, title = "Kungsörnen Makaroner 1kg", subtitle = "Skafferi", price = "22 kr", discount = 25, comparePrice = "22 kr/kg", store = SupportedStores.WILLYS, isSelected = false, onWatchlist = false),
        Discount(id = 14, title = "Felix Ketchup 1kg", subtitle = "Skafferi", price = "35 kr", discount = 22, comparePrice = "35 kr/kg", store = SupportedStores.WILLYS, isSelected = false, onWatchlist = false),
        Discount(id = 15, title = "Bananer Eko 1kg", subtitle = "Frukt & Grönt", price = "24 kr", discount = 20, comparePrice = "24 kr/kg", store = SupportedStores.WILLYS, isSelected = false, onWatchlist = false),
        Discount(id = 16, title = "Gul Lök 1kg påse", subtitle = "Frukt & Grönt", price = "15 kr", discount = 30, comparePrice = "15 kr/kg", store = SupportedStores.WILLYS, isSelected = false, onWatchlist = false),
        Discount(id = 17, title = "Ekologiska Tomater 500g", subtitle = "Frukt & Grönt", price = "29 kr", discount = 18, comparePrice = "58 kr/kg", store = SupportedStores.WILLYS, isSelected = false, onWatchlist = false),
        Discount(id = 18, title = "Avocado 2-pack", subtitle = "Frukt & Grönt", price = "25 kr", discount = 28, comparePrice = "12.50 kr/st", store = SupportedStores.WILLYS, isSelected = false, onWatchlist = false),
        Discount(id = 19, title = "Löfbergs Lila Kaffe 500g", subtitle = "Kaffe & Te", price = "48 kr", discount = 31, comparePrice = "96 kr/kg", store = SupportedStores.WILLYS, isSelected = false, onWatchlist = false),
        Discount(id = 20, title = "Zoégas Professional 500g", subtitle = "Kaffe & Te", price = "52 kr", discount = 28, comparePrice = "104 kr/kg", store = SupportedStores.WILLYS, isSelected = false, onWatchlist = false),
        Discount(id = 21, title = "Häagen-Dazs Vanilla 460ml", subtitle = "Glass & Fryst", price = "59 kr", discount = 25, comparePrice = "128.26 kr/l", store = SupportedStores.WILLYS, isSelected = false, onWatchlist = false),
        Discount(id = 22, title = "Ben & Jerry's Cookie Dough 465ml", subtitle = "Glass & Fryst", price = "59 kr", discount = 25, comparePrice = "126.88 kr/l", store = SupportedStores.WILLYS, isSelected = false, onWatchlist = false),
        Discount(id = 23, title = "Grandiosa Original Pan Pizza", subtitle = "Glass & Fryst", price = "28 kr", discount = 30, comparePrice = "75 kr/kg", store = SupportedStores.WILLYS, isSelected = false, onWatchlist = false),
        Discount(id = 24, title = "Findus Ärtor 1kg", subtitle = "Glass & Fryst", price = "25 kr", discount = 22, comparePrice = "25 kr/kg", store = SupportedStores.WILLYS, isSelected = false, onWatchlist = false),
        Discount(id = 25, title = "Paulúns Granola 450g", subtitle = "Frukost", price = "39 kr", discount = 20, comparePrice = "86.67 kr/kg", store = SupportedStores.WILLYS, isSelected = false, onWatchlist = false),
        Discount(id = 26, title = "Fazer Blå Chokladkaka 200g", subtitle = "Godsaker", price = "25 kr", discount = 35, comparePrice = "125 kr/kg", store = SupportedStores.WILLYS, isSelected = false, onWatchlist = false),
        Discount(id = 27, title = "Estrella Dillchips 275g", subtitle = "Snacks", price = "26 kr", discount = 28, comparePrice = "94.55 kr/kg", store = SupportedStores.WILLYS, isSelected = false, onWatchlist = false),
        Discount(id = 28, title = "OLW Doritos Nacho Cheese 170g", subtitle = "Snacks", price = "24 kr", discount = 25, comparePrice = "141.18 kr/kg", store = SupportedStores.WILLYS, isSelected = false, onWatchlist = false),
        Discount(id = 29, title = "Coca-Cola Original 6x33cl", subtitle = "Dryck", price = "49 kr", discount = 20, comparePrice = "24.75 kr/l", store = SupportedStores.WILLYS, isSelected = false, onWatchlist = false),
        Discount(id = 30, title = "Ramlösa Original 1.5L", subtitle = "Dryck", price = "14 kr", discount = 30, comparePrice = "9.33 kr/l", store = SupportedStores.WILLYS, isSelected = false, onWatchlist = false),
        Discount(id = 31, title = "Oatly Oat Drink Barista 1L", subtitle = "Växtbaserat", price = "22 kr", discount = 18, comparePrice = "22 kr/l", store = SupportedStores.WILLYS, isSelected = false, onWatchlist = false),
        Discount(id = 32, title = "Alpro Soja Vanilla 1L", subtitle = "Växtbaserat", price = "24 kr", discount = 20, comparePrice = "24 kr/l", store = SupportedStores.WILLYS, isSelected = false, onWatchlist = false),
        Discount(id = 33, title = "ICA Hårdost 30% 1kg", subtitle = "Ost", price = "99 kr", discount = 22, comparePrice = "99 kr/kg", store = SupportedStores.WILLYS, isSelected = false, onWatchlist = false),
        Discount(id = 34, title = "Norrmejerier Herrgård 28% 750g", subtitle = "Ost", price = "89 kr", discount = 20, comparePrice = "118.67 kr/kg", store = SupportedStores.WILLYS, isSelected = false, onWatchlist = false),
        Discount(id = 35, title = "Arla Gouda Sliced 300g", subtitle = "Ost", price = "35 kr", discount = 25, comparePrice = "116.67 kr/kg", store = SupportedStores.WILLYS, isSelected = false, onWatchlist = false),
        Discount(id = 36, title = "Garant Färsk Laxfilé 400g", subtitle = "Fisk & Skaldjur", price = "79 kr", discount = 22, comparePrice = "197.50 kr/kg", store = SupportedStores.WILLYS, isSelected = false, onWatchlist = false),
        Discount(id = 37, title = "Abba Inlagd Sill 420g", subtitle = "Fisk & Skaldjur", price = "32 kr", discount = 18, comparePrice = "76.19 kr/kg", store = SupportedStores.WILLYS, isSelected = false, onWatchlist = false),
        Discount(id = 38, title = "Scan Falukorv 800g", subtitle = "Kött & Chark", price = "42 kr", discount = 25, comparePrice = "52.50 kr/kg", store = SupportedStores.WILLYS, isSelected = false, onWatchlist = false),
        Discount(id = 39, title = "Kronfågel Kycklingkorv 400g", subtitle = "Kött & Chark", price = "28 kr", discount = 20, comparePrice = "70 kr/kg", store = SupportedStores.WILLYS, isSelected = false, onWatchlist = false),
        Discount(id = 40, title = "Garant Krossade Tomater 500g", subtitle = "Skafferi", price = "12 kr", discount = 30, comparePrice = "24 kr/kg", store = SupportedStores.WILLYS, isSelected = false, onWatchlist = false),
        Discount(id = 41, title = "Uncle Bens Basmatiris 1kg", subtitle = "Skafferi", price = "42 kr", discount = 18, comparePrice = "42 kr/kg", store = SupportedStores.WILLYS, isSelected = false, onWatchlist = false),
        Discount(id = 42, title = "Barilla Spaghetti No 5 1kg", subtitle = "Skafferi", price = "29 kr", discount = 22, comparePrice = "29 kr/kg", store = SupportedStores.WILLYS, isSelected = false, onWatchlist = false),
        Discount(id = 43, title = "Mutti Passata Tomatpuré 700g", subtitle = "Skafferi", price = "34 kr", discount = 20, comparePrice = "48.57 kr/kg", store = SupportedStores.WILLYS, isSelected = false, onWatchlist = false),
        Discount(id = 44, title = "Pampers Baby Dry Diapers 54-pack", subtitle = "Baby", price = "159 kr", discount = 25, comparePrice = "2.94 kr/st", store = SupportedStores.WILLYS, isSelected = false, onWatchlist = false),
        Discount(id = 45, title = "Libero Touch Panties Size 5", subtitle = "Baby", price = "149 kr", discount = 20, comparePrice = "3.20 kr/st", store = SupportedStores.WILLYS, isSelected = false, onWatchlist = false),
        Discount(id = 46, title = "Colgate Total Original Toothpaste 75ml", subtitle = "Hygien", price = "25 kr", discount = 30, comparePrice = "333.33 kr/l", store = SupportedStores.WILLYS, isSelected = false, onWatchlist = false),
        Discount(id = 47, title = "Head & Shoulders Classic Clean 500ml", subtitle = "Hygien", price = "49 kr", discount = 25, comparePrice = "98 kr/l", store = SupportedStores.WILLYS, isSelected = false, onWatchlist = false),
        Discount(id = 48, title = "Dove Shower Gel 250ml", subtitle = "Hygien", price = "24 kr", discount = 28, comparePrice = "96 kr/l", store = SupportedStores.WILLYS, isSelected = false, onWatchlist = false),
        Discount(id = 49, title = "Ajax Allrengöring 1L", subtitle = "Hem & Städ", price = "29 kr", discount = 25, comparePrice = "29 kr/l", store = SupportedStores.WILLYS, isSelected = false, onWatchlist = false),
        Discount(id = 50, title = "Finish All in 1 Dishwasher Tablets 50-pack", subtitle = "Hem & Städ", price = "119 kr", discount = 20, comparePrice = "2.38 kr/st", store = SupportedStores.WILLYS, isSelected = false, onWatchlist = false)
    )

    val uniqueFirstWords: List<String>
        get() = willysDiscounts.map { it.title.substringBefore(" ") }.distinct()

    fun fakeItem(id: Int = 1): Discount {
        return willysDiscounts[(id - 1).coerceIn(0, willysDiscounts.size - 1)]
    }

    private fun randomNumber(min: Int = 0, max: Int = 100) = (Math.random() * (max - min) + min).roundToInt()

    fun fakeList(number: Int = 50): List<Discount> {
        return willysDiscounts.shuffled().take(number).map {
            it.copy(isSelected = randomNumber() > 30, onWatchlist = randomNumber() > 15)
        }
    }
}
