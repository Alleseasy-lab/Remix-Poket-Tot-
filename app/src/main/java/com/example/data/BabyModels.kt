package com.example.data

import com.example.audio.BabySound

enum class PaymentMethod(val displayName: String, val icon: String, val provider: String, val description: String) {
    EURO_CREDIT("Euro-Guthaben", "💶", "In-App Wallet", "Zahle direkt mit deinem Start- oder aufgeladenen Guthaben"),
    PAYPAL("PayPal Gateway", "🅿️", "PayPal Inc. / Europe S.à r.l.", "1-Klick Express, Käuferschutz & Später bezahlen"),
    MOLLIE("Mollie Gateway", "💳", "Mollie B.V. Payments", "Kreditkarte, Klarna, iDEAL, Giropay & Bancontact")
}

enum class MollieSubMethod(val title: String, val icon: String, val subtitle: String, val brandColor: Long) {
    CREDIT_CARD("Kreditkarte / Debitkarte", "💳", "Visa, Mastercard, American Express (3D-Secure)", 0xFF1E3A8A),
    KLARNA("Klarna: Sofort & Rechnung", "🛍️", "In 30 Tagen zahlen oder flexible Raten", 0xFFFFB3C7),
    IDEAL_GIROPAY("iDEAL / Giropay", "🏦", "Direkte Online-Überweisung deiner Hausbank", 0xFFCC0066),
    BANCONTACT("Bancontact & Payconiq", "🇧🇪", "Belgiens führende Sofortzahlung", 0xFF004488),
    SEPA("SEPA Lastschrift", "💶", "Sicherer Bankeinzug via IBAN", 0xFF059669),
    APPLE_GOOGLE_PAY("Google Pay / Apple Pay", "📱", "Biometrische 1-Touch Zahlung via Mollie", 0xFF1F2937)
}

enum class PayPalOption(val title: String, val icon: String, val subtitle: String) {
    EXPRESS("PayPal Express (1-Klick)", "⚡", "Schnellster Checkout mit Käuferschutz"),
    PAY_LATER("Später Bezahlen (30 Tage)", "📅", "Jetzt kaufen, in 30 Tagen abbuchen lassen"),
    BALANCE("PayPal Guthaben & Bankkonto", "🏦", "Zahlung vom verknüpften PayPal-Konto")
}

data class TransactionRecord(
    val id: String,
    val timestamp: Long,
    val title: String,
    val amount: Double,
    val paymentMethod: PaymentMethod,
    val subMethodDetail: String = "",
    val status: String = "Erfolgreich & Verifiziert",
    val referenceId: String
)

data class BabyState(
    val name: String = "Luis 👦",
    val hunger: Float = 80f, // 0 to 100
    val happiness: Float = 85f, // 0 to 100
    val energy: Float = 90f, // 0 to 100
    val hygiene: Float = 85f, // 0 to 100
    val euroBalance: Double = 10.00, // Euro wallet (10 Euro initial start credit)
    val isSleeping: Boolean = false,
    val equippedOutfit: String = "default",
    val equippedHat: String = "none",
    val equippedGlasses: String = "none",
    val hairStyle: String = "normal",
    val hairColor: String = "brown",
    
    // Growth & Development
    val ageMonths: Int = 6, // 0-12: Baby, 13-36: Kleinkind, 37-72: Kindergarten, 73+: Schule
    val intelligence: Int = 10,
    val educationLevel: String = "Babypflege",
    val currentActivity: String = "Zu Hause im Kinderzimmer", // "Zu Hause", "Im Kindergarten 🏫", "In der Schule 📚"
    
    // Unlocked collections
    val unlockedOutfits: List<String> = listOf("default"),
    val unlockedHats: List<String> = listOf("none"),
    val unlockedGlasses: List<String> = listOf("none"),
    val unlockedHairStyles: List<String> = listOf("normal"),
    val unlockedHairColors: List<String> = listOf("brown", "blonde"),
    val unlockedFurniture: List<String> = listOf("crib", "carpet"),
    
    // Equipped Room Furniture
    val equippedBed: String = "crib",
    val equippedCarpet: String = "carpet",
    val equippedWardrobe: String = "none",
    val equippedToyBox: String = "none",
    val equippedDesk: String = "none",
    
    val isWakingUp: Boolean = true,
    val transactions: List<TransactionRecord> = emptyList(),
    val isSoundMuted: Boolean = false,
    val soundVolume: Float = 0.85f,
    val lastTriggeredSound: BabySound? = null
)

data class ShopItem(
    val id: String,
    val name: String,
    val category: ShopCategory,
    val priceEuro: Double,
    val iconResName: String,
    val description: String
)

enum class ShopCategory {
    OUTFIT, HAT, GLASSES, HAIR_STYLE, HAIR_COLOR, ROOM_FURNITURE, FOOD, SCHOOL_ITEM, EURO_TOPUP
}

object ShopCatalog {
    val items = listOf(
        // Food / Brei & Mahlzeiten
        ShopItem("milk", "Bio Babymilch", ShopCategory.FOOD, 1.99, "🍼", "Nahrhafte Milchflasche für Babys."),
        ShopItem("porridge", "Karotten-Kartoffel-Brei", ShopCategory.FOOD, 2.49, "🥣", "Gesunder Brei für das erste Lebensjahr."),
        ShopItem("fruit_puree", "Apfel-Banane Püree", ShopCategory.FOOD, 1.79, "🍎", "Fruchtig und lecker für zwischendurch."),
        ShopItem("school_snack", "Pausenbrot & Saft", ShopCategory.FOOD, 3.29, "🥪", "Perfekt für Kindergarten und Schule."),

        // Kinderzimmer Furniture
        ShopItem("crib", "Babybett Deluxe", ShopCategory.ROOM_FURNITURE, 9.99, "🛏️", "Kuscheliges Bettchen mit sanfter Musik."),
        ShopItem("carpet", "Regenbogen Teppich", ShopCategory.ROOM_FURNITURE, 4.99, "🧶", "Weicher Teppich zum Krabbeln und Spielen."),
        ShopItem("wardrobe", "Kinder-Kleiderschrank", ShopCategory.ROOM_FURNITURE, 12.99, "🗄️", "Geräumig für all die tollen Outfits."),
        ShopItem("toybox", "Spielzeugkiste", ShopCategory.ROOM_FURNITURE, 6.99, "🧸", "Gefüllt mit bunten Bausteinen und Kuscheltieren."),
        ShopItem("desk", "Schüler-Schreibtisch", ShopCategory.ROOM_FURNITURE, 19.99, "🪑", "Ideal für die Schulaufgaben und zum Malen."),

        // School & Kindergarten items
        ShopItem("kindergarten_bag", "Kita-Rucksack", ShopCategory.SCHOOL_ITEM, 4.99, "🎒", "Bunter Rucksack für den Kindergarten-Start."),
        ShopItem("school_bag", "Schulranzen & Mäppchen", ShopCategory.SCHOOL_ITEM, 14.99, "🎒", "Ergonomischer Ranzen für die Schulkinder."),
        ShopItem("books", "Lern- und Lesebuch", ShopCategory.SCHOOL_ITEM, 7.99, "📖", "Steigert die Intelligenz beim Lernen."),

        // Outfits
        ShopItem("dino", "Dinosaurier Onesie", ShopCategory.OUTFIT, 2.99, "🦖", "Ein kuscheliger grüner Dino-Anzug."),
        ShopItem("unicorn", "Einhorn Pyjama", ShopCategory.OUTFIT, 3.49, "🦄", "Glitzernder Einhorn-Pyjama."),
        ShopItem("superhero", "Superhelden Umhang", ShopCategory.OUTFIT, 3.99, "🦸", "Für kleine Helden."),
        ShopItem("astronaut", "Astronauten Kombi", ShopCategory.OUTFIT, 4.49, "🚀", "Bereit fürs Weltall."),
        ShopItem("school_uniform", "Schuluniform", ShopCategory.OUTFIT, 6.99, "👔", "Schick für die Grundschule."),
        
        // Hats
        ShopItem("crown", "Goldene Krone", ShopCategory.HAT, 1.99, "👑", "Königliche Aufmerksamkeit."),
        ShopItem("beanie", "Stylische Beanie", ShopCategory.HAT, 1.49, "🧢", "Hält das Köpfchen warm."),
        ShopItem("bow", "Schleife", ShopCategory.HAT, 0.99, "🎀", "Süße Haarschleife."),

        // Glasses
        ShopItem("sunglasses", "Coole Sonnenbrille", ShopCategory.GLASSES, 1.49, "🕶️", "Rockstar-Look."),
        ShopItem("nerd", "Nerd Brille", ShopCategory.GLASSES, 1.29, "👓", "Sieht super schlau aus."),

        // Hairstyles
        ShopItem("spiky", "Wilde Stachel-Frisur", ShopCategory.HAIR_STYLE, 1.99, "⚡", "Peppiger Schnitt."),
        ShopItem("curly", "Lockenpracht", ShopCategory.HAIR_STYLE, 2.49, "🌀", "Wunderschöne Locken."),
        ShopItem("pigtails", "Zöpfe", ShopCategory.HAIR_STYLE, 1.99, "👧", "Verspielte Zöpfchen."),
        ShopItem("afro", "Volumen-Afro", ShopCategory.HAIR_STYLE, 2.29, "🦁", "Voller Stolz."),

        // Hair Colors
        ShopItem("pink", "Pinke Farbe", ShopCategory.HAIR_COLOR, 1.49, "🌸", "Knalliges Pink."),
        ShopItem("blue", "Blaue Farbe", ShopCategory.HAIR_COLOR, 1.49, "💎", "Baby-Blau."),
        ShopItem("rainbow", "Regenbogen-Effekt", ShopCategory.HAIR_COLOR, 3.99, "🌈", "Regenbogen Haare!"),

        // Euro Top-up
        ShopItem("topup_5", "5,00 € Guthaben aufladen", ShopCategory.EURO_TOPUP, 5.00, "💶", "Lade 5,00 € via PayPal oder Mollie auf."),
        ShopItem("topup_10", "10,00 € Guthaben aufladen", ShopCategory.EURO_TOPUP, 10.00, "💶", "Lade 10,00 € via PayPal oder Mollie auf."),
        ShopItem("topup_15", "15,00 € Mega-Paket", ShopCategory.EURO_TOPUP, 15.00, "💰", "Lade 15,00 € via PayPal oder Mollie auf.")
    )
}
