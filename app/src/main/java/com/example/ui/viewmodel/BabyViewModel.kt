package com.example.ui.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.audio.BabySound
import com.example.audio.BabySoundManager
import com.example.data.*
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.util.Timer
import kotlin.concurrent.timerTask

class BabyViewModel(application: Application) : AndroidViewModel(application) {
    private val _uiState = MutableStateFlow(BabyState())
    val uiState: StateFlow<BabyState> = _uiState.asStateFlow()

    private val _toastMessage = MutableStateFlow<String?>(null)
    val toastMessage: StateFlow<String?> = _toastMessage.asStateFlow()

    private val soundManager = BabySoundManager()
    private var lastCryingSoundTimestamp = 0L
    private var lastSnoreTimestamp = 0L

    init {
        startStatDecay()
    }

    fun playSound(sound: BabySound) {
        soundManager.playSound(sound)
        _uiState.update { it.copy(lastTriggeredSound = sound) }
        viewModelScope.launch {
            delay(1500)
            _uiState.update {
                if (it.lastTriggeredSound == sound) it.copy(lastTriggeredSound = null) else it
            }
        }
    }

    fun toggleMute() {
        val newMuted = !_uiState.value.isSoundMuted
        soundManager.isMuted = newMuted
        _uiState.update { it.copy(isSoundMuted = newMuted) }
        if (newMuted) {
            showToast("Ton stummgeschaltet 🔇")
        } else {
            showToast("Ton aktiviert 🔊")
            playSound(BabySound.COO)
        }
    }

    fun setSoundVolume(newVolume: Float) {
        val clamped = newVolume.coerceIn(0f, 1f)
        soundManager.volume = clamped
        _uiState.update { it.copy(soundVolume = clamped) }
    }

    fun tickleBaby() {
        _uiState.update { current ->
            if (current.isSleeping) {
                showToast("Das Kind schläft süß. Pssst! 😴")
                return@update current
            }
            playSound(BabySound.GIGGLE_TICKLE)
            showToast("Kitzeln! Lennard kichert fröhlich und zappelt vor Freude! 🤭✨ (+10 Glück)")
            current.copy(happiness = (current.happiness + 10f).coerceAtMost(100f))
        }
    }

    fun tapBabyAvatar() {
        val current = _uiState.value
        if (current.isSleeping) {
            playSound(BabySound.SNORE)
            showToast("Lennard schlummert tief und fest... 💤")
        } else if (current.hunger < 25f) {
            playSound(BabySound.CRY)
            showToast("Lennard weint leise: Er hat großen Hunger! 🍼😢")
        } else if (current.happiness > 70f) {
            playSound(BabySound.LAUGH)
            showToast("Lennard strahlt dich an und lacht herzlich! 😆💖")
        } else {
            playSound(BabySound.COO)
            showToast("Lennard gibt ein süßes 'Awoo' von sich! 👶🍼")
        }
    }

    private fun startStatDecay() {
        viewModelScope.launch {
            val timer = Timer()
            timer.schedule(timerTask {
                val now = System.currentTimeMillis()
                _uiState.update { current ->
                    if (current.isSleeping) {
                        // Occasional soft snore when sleeping
                        if (now - lastSnoreTimestamp > 30000L && Math.random() < 0.35) {
                            lastSnoreTimestamp = now
                            if (!current.isSoundMuted) {
                                soundManager.playSound(BabySound.SNORE)
                            }
                        }
                        current.copy(
                            energy = (current.energy + 1.5f).coerceAtMost(100f),
                            hunger = (current.hunger - 0.5f).coerceAtLeast(0f),
                            hygiene = (current.hygiene - 0.2f).coerceAtLeast(0f)
                        )
                    } else {
                        val newHunger = (current.hunger - 1.2f).coerceAtLeast(0f)
                        val newHappiness = (current.happiness - 1.0f).coerceAtLeast(0f)

                        // Trigger cry when baby is very hungry or sad
                        if ((newHunger < 20f || newHappiness < 20f) && now - lastCryingSoundTimestamp > 25000L) {
                            lastCryingSoundTimestamp = now
                            if (!current.isSoundMuted) {
                                soundManager.playSound(BabySound.CRY)
                            }
                        }

                        current.copy(
                            hunger = newHunger,
                            happiness = newHappiness,
                            energy = (current.energy - 0.8f).coerceAtLeast(0f),
                            hygiene = (current.hygiene - 0.8f).coerceAtLeast(0f)
                        )
                    }
                }
            }, 5000L, 8000L)
        }
    }

    fun finishWakeUp() {
        _uiState.update { it.copy(isWakingUp = false) }
        playSound(BabySound.WAKE_UP)
        showToast("Guten Morgen! Dein Kind ist wach und freut sich auf den Tag! ☀️")
    }

    fun setBabyName(newName: String) {
        val cleanName = newName.trim()
        if (cleanName.isNotEmpty()) {
            _uiState.update { it.copy(name = cleanName) }
            showToast("Name erfolgreich aktualisiert: $cleanName! 👶✨")
        }
    }

    fun talkToChild(message: String) {
        val trimmed = message.trim()
        if (trimmed.isEmpty()) return
        
        _uiState.update { current ->
            if (current.isSleeping) {
                showToast("Pssst... Dein Kind schläft friedlich. Du flüsterst leise: \"$trimmed\" 🌙")
                return@update current
            }
            val sounds = listOf(BabySound.LAUGH, BabySound.COO, BabySound.BABBLE)
            playSound(sounds.random())
            val responses = listOf(
                "lacht fröhlich und gibt dir ein breites Lächeln! 😊❤️",
                "hört dir ganz gespannt zu und klatscht in die Händchen! 👏✨",
                "brabbelt begeistert zurück und freut sich riesig! 👶🎉",
                "umarmt dich ganz fest! 🥰💖"
            )
            val reply = responses.random()
            showToast("${current.name} $reply (+15 Glück)")
            current.copy(
                happiness = (current.happiness + 15f).coerceAtMost(100f),
                intelligence = current.intelligence + 1
            )
        }
    }

    fun feedBaby(foodType: String) {
        _uiState.update { current ->
            if (current.isSleeping) {
                showToast("Das Kind schläft und kann gerade nicht essen. 💤")
                return@update current
            }
            playSound(BabySound.EAT_DRINK)
            val boost = when (foodType) {
                "milk" -> 25f
                "porridge" -> 40f
                "fruit_puree" -> 30f
                "school_snack" -> 35f
                else -> 25f
            }
            showToast("Lecker! Gut gestärkt. 🍼 (+${boost.toInt()} Hunger)")
            current.copy(
                hunger = (current.hunger + boost).coerceAtMost(100f),
                happiness = (current.happiness + 10f).coerceAtMost(100f)
            )
        }
    }

    fun playWithBaby() {
        _uiState.update { current ->
            if (current.isSleeping) {
                showToast("Bitte lass das Kind schlafen. 🤫")
                return@update current
            }
            if (current.energy < 15f) {
                playSound(BabySound.YAWN)
                showToast("Das Kind ist zu müde zum Spielen. Es braucht Schlaf! 😴")
                return@update current
            }
            playSound(BabySound.LAUGH)
            showToast("Wunderschön gespielt im Kinderzimmer! 🧸 (+25 Glück)")
            current.copy(
                happiness = (current.happiness + 25f).coerceAtMost(100f),
                energy = (current.energy - 10f).coerceAtLeast(0f)
            )
        }
    }

    fun toggleSleep() {
        _uiState.update { current ->
            val newSleepState = !current.isSleeping
            if (newSleepState) {
                playSound(BabySound.LULLABY)
                showToast("Das Kind schläft friedlich in seinem Kinderbett... Guts Nächtle! 🌙💤")
            } else {
                playSound(BabySound.WAKE_UP)
                showToast("Das Kind ist aufgewacht und gut erholt! ☀️")
            }
            current.copy(isSleeping = newSleepState)
        }
    }

    fun cleanBaby() {
        _uiState.update { current ->
            playSound(BabySound.BATH_SPLASH)
            showToast("Frisch gebadet und umgezogen! ✨ (Hygiene 100%)")
            current.copy(hygiene = 100f, happiness = (current.happiness + 15f).coerceAtMost(100f))
        }
    }

    fun attendKindergarten() {
        _uiState.update { current ->
            if (current.isSleeping) {
                showToast("Das Kind schläft und kann nicht in den Kindergarten.")
                return@update current
            }
            playSound(BabySound.CHEER)
            showToast("Im Kindergarten 🏫 gespielt und gelernt! Intelligenz +5, Glück +20")
            val newAge = current.ageMonths + 1
            current.copy(
                happiness = (current.happiness + 20f).coerceAtMost(100f),
                intelligence = current.intelligence + 5,
                ageMonths = newAge,
                currentActivity = "Im Kindergarten 🏫"
            )
        }
    }

    fun attendSchool() {
        _uiState.update { current ->
            if (current.isSleeping) {
                showToast("Das Kind schläft und kann nicht in die Schule.")
                return@update current
            }
            playSound(BabySound.CHEER)
            showToast("In der Schule 📚 fleißig gelernt! Intelligenz +12")
            val newAge = current.ageMonths + 2
            current.copy(
                happiness = (current.happiness + 10f).coerceAtMost(100f),
                intelligence = current.intelligence + 12,
                ageMonths = newAge,
                currentActivity = "In der Grundschule 📚"
            )
        }
    }

    fun returnHome() {
        _uiState.update { current ->
            playSound(BabySound.COO)
            showToast("Wieder zurück im gemütlichen Kinderzimmer! 🧸")
            current.copy(currentActivity = "Zu Hause im Kinderzimmer")
        }
    }

    fun visitZoo(animalName: String) {
        _uiState.update { current ->
            if (current.isSleeping) {
                showToast("Das Kind schläft und kann nicht in den Zoo.")
                return@update current
            }
            if (current.euroBalance < 2.50) {
                showToast("Der Zoo-Eintritt kostet 2,50 €. Du hast nicht genug Guthaben! 💶")
                return@update current
            }
            playSound(BabySound.LAUGH)
            showToast("Ausflug in den Zoo! Der $animalName wurde bestaunt! 🦁🐘 (+25 Glück, -2,50 €)")
            current.copy(
                euroBalance = current.euroBalance - 2.50,
                happiness = (current.happiness + 25f).coerceAtMost(100f),
                intelligence = current.intelligence + 2,
                currentActivity = "Im Zoo 🦁 ($animalName bestaunt)"
            )
        }
    }

    fun shopInCity(itemTitle: String, price: Double) {
        _uiState.update { current ->
            if (current.isSleeping) {
                showToast("Das Kind schläft und kann nicht in der City einkaufen.")
                return@update current
            }
            if (current.euroBalance < price) {
                showToast("Nicht genügend Guthaben für $itemTitle (${String.format("%.2f", price)} €)! Lade im Shop auf. 💳")
                return@update current
            }
            playSound(BabySound.BABBLE)
            showToast("In der City eingekauft: $itemTitle! 🎉 (-${String.format("%.2f", price)} €)")
            current.copy(
                euroBalance = current.euroBalance - price,
                happiness = (current.happiness + 20f).coerceAtMost(100f),
                currentActivity = "Shopping in der City 🛍️ ($itemTitle)"
            )
        }
    }

    fun buyItem(itemId: String) {
        val item = ShopCatalog.items.find { it.id == itemId } ?: return
        processPayment(item, PaymentMethod.EURO_CREDIT)
    }

    fun topUpEuroBalance(amount: Double, paymentMethod: PaymentMethod, subMethodDetail: String = "") {
        playSound(BabySound.CHEER)
        val txId = "TOP-${System.currentTimeMillis() % 1000000}"
        val refId = when (paymentMethod) {
            PaymentMethod.PAYPAL -> "PP-TOP-${java.util.UUID.randomUUID().toString().take(8).uppercase()}"
            PaymentMethod.MOLLIE -> "MOL-TOP-${java.util.UUID.randomUUID().toString().take(8).uppercase()}"
            PaymentMethod.EURO_CREDIT -> "WALLET-TOP-${java.util.UUID.randomUUID().toString().take(8).uppercase()}"
        }

        val detailText = if (subMethodDetail.isNotEmpty()) " ($subMethodDetail)" else ""
        val newRecord = TransactionRecord(
            id = txId,
            timestamp = System.currentTimeMillis(),
            title = "Guthaben-Aufladung (+${String.format("%.2f", amount)} €)",
            amount = amount,
            paymentMethod = paymentMethod,
            subMethodDetail = subMethodDetail,
            status = "Erfolgreich verbucht & autorisiert",
            referenceId = refId
        )

        _uiState.update { current ->
            current.copy(
                euroBalance = current.euroBalance + amount,
                transactions = listOf(newRecord) + current.transactions
            )
        }
        showToast("Zahlung via ${paymentMethod.displayName}$detailText erfolgreich! +${String.format("%.2f", amount)} € hinzugefügt. (Ref: $refId) 💶")
    }

    fun processPayment(item: ShopItem, paymentMethod: PaymentMethod, subMethodDetail: String = "") {
        val currentBalance = _uiState.value.euroBalance
        val state = _uiState.value
        val txId = "TX-${System.currentTimeMillis() % 1000000}"
        val refId = when (paymentMethod) {
            PaymentMethod.PAYPAL -> "PP-${java.util.UUID.randomUUID().toString().take(8).uppercase()}"
            PaymentMethod.MOLLIE -> "MOL-${java.util.UUID.randomUUID().toString().take(8).uppercase()}"
            PaymentMethod.EURO_CREDIT -> "WALLET-${java.util.UUID.randomUUID().toString().take(8).uppercase()}"
        }

        // Handling Euro Top-Up item
        if (item.category == ShopCategory.EURO_TOPUP) {
            topUpEuroBalance(item.priceEuro, paymentMethod, subMethodDetail)
            return
        }

        // Checking payment viability
        if (paymentMethod == PaymentMethod.EURO_CREDIT && currentBalance < item.priceEuro) {
            showToast("Nicht genügend Euro-Guthaben! Bitte per PayPal oder Mollie aufladen oder direkt damit zahlen. 💳")
            return
        }

        // Check if item is already unlocked
        val isUnlocked = when (item.category) {
            ShopCategory.OUTFIT -> state.unlockedOutfits.contains(item.id)
            ShopCategory.HAT -> state.unlockedHats.contains(item.id)
            ShopCategory.GLASSES -> state.unlockedGlasses.contains(item.id)
            ShopCategory.HAIR_STYLE -> state.unlockedHairStyles.contains(item.id)
            ShopCategory.HAIR_COLOR -> state.unlockedHairColors.contains(item.id)
            ShopCategory.ROOM_FURNITURE -> state.unlockedFurniture.contains(item.id)
            ShopCategory.FOOD, ShopCategory.SCHOOL_ITEM -> false
            else -> false
        }

        if (isUnlocked) {
            playSound(BabySound.COO)
            equipItem(item.id, item.category)
            showToast("${item.name} ausgewählt! ✨")
            return
        }

        playSound(BabySound.CHEER)
        val detailText = if (subMethodDetail.isNotEmpty()) " • $subMethodDetail" else ""
        val newRecord = TransactionRecord(
            id = txId,
            timestamp = System.currentTimeMillis(),
            title = "${item.name} (${item.category.name})",
            amount = item.priceEuro,
            paymentMethod = paymentMethod,
            subMethodDetail = subMethodDetail,
            status = "Erfolgreich autorisiert & bezahlt",
            referenceId = refId
        )

        // Purchase & unlock
        _uiState.update { current ->
            val newBalance = if (paymentMethod == PaymentMethod.EURO_CREDIT) {
                current.euroBalance - item.priceEuro
            } else {
                current.euroBalance // Paid externally via PayPal or Mollie!
            }

            val newOutfits = if (item.category == ShopCategory.OUTFIT) current.unlockedOutfits + item.id else current.unlockedOutfits
            val newHats = if (item.category == ShopCategory.HAT) current.unlockedHats + item.id else current.unlockedHats
            val newGlasses = if (item.category == ShopCategory.GLASSES) current.unlockedGlasses + item.id else current.unlockedGlasses
            val newHairStyles = if (item.category == ShopCategory.HAIR_STYLE) current.unlockedHairStyles + item.id else current.unlockedHairStyles
            val newHairColors = if (item.category == ShopCategory.HAIR_COLOR) current.unlockedHairColors + item.id else current.unlockedHairColors
            val newFurniture = if (item.category == ShopCategory.ROOM_FURNITURE) current.unlockedFurniture + item.id else current.unlockedFurniture

            if (item.category == ShopCategory.FOOD) {
                showToast("Mit ${paymentMethod.displayName}$detailText bezahlt: ${item.name} serviert! 🍼 (Ref: $refId)")
                return@update current.copy(
                    euroBalance = newBalance,
                    hunger = (current.hunger + 35f).coerceAtMost(100f),
                    happiness = (current.happiness + 15f).coerceAtMost(100f),
                    transactions = listOf(newRecord) + current.transactions
                )
            }

            showToast("Zahlung via ${paymentMethod.displayName}$detailText erfolgreich: ${item.name} freigeschaltet! 🎉 (Ref: $refId)")

            current.copy(
                euroBalance = newBalance,
                unlockedOutfits = newOutfits,
                unlockedHats = newHats,
                unlockedGlasses = newGlasses,
                unlockedHairStyles = newHairStyles,
                unlockedHairColors = newHairColors,
                unlockedFurniture = newFurniture,
                transactions = listOf(newRecord) + current.transactions
            ).also {
                equipItem(item.id, item.category)
            }
        }
    }

    fun setupMorningLook(outfitId: String, hairStyleId: String, hairColorId: String) {
        _uiState.update { current ->
            current.copy(
                equippedOutfit = outfitId,
                hairStyle = hairStyleId,
                hairColor = hairColorId,
                unlockedOutfits = if (!current.unlockedOutfits.contains(outfitId)) current.unlockedOutfits + outfitId else current.unlockedOutfits,
                unlockedHairStyles = if (!current.unlockedHairStyles.contains(hairStyleId)) current.unlockedHairStyles + hairStyleId else current.unlockedHairStyles,
                unlockedHairColors = if (!current.unlockedHairColors.contains(hairColorId)) current.unlockedHairColors + hairColorId else current.unlockedHairColors
            )
        }
    }

    fun equipItem(itemId: String, category: ShopCategory) {
        _uiState.update { current ->
            when (category) {
                ShopCategory.OUTFIT -> current.copy(equippedOutfit = itemId)
                ShopCategory.HAT -> current.copy(equippedHat = if (current.equippedHat == itemId) "none" else itemId)
                ShopCategory.GLASSES -> current.copy(equippedGlasses = if (current.equippedGlasses == itemId) "none" else itemId)
                ShopCategory.HAIR_STYLE -> current.copy(hairStyle = itemId)
                ShopCategory.HAIR_COLOR -> current.copy(hairColor = itemId)
                ShopCategory.ROOM_FURNITURE -> {
                    // determine furniture type
                    when (itemId) {
                        "crib" -> current.copy(equippedBed = itemId)
                        "carpet" -> current.copy(equippedCarpet = itemId)
                        "wardrobe" -> current.copy(equippedWardrobe = itemId)
                        "toybox" -> current.copy(equippedToyBox = itemId)
                        "desk" -> current.copy(equippedDesk = itemId)
                        else -> current
                    }
                }
                else -> current
            }
        }
    }

    fun clearToast() {
        _toastMessage.value = null
    }

    fun celebrateBirthday(ageYears: Int) {
        _uiState.update { current ->
            if (current.isSleeping) {
                showToast("Das Kind schläft. Wecke es auf, um Geburtstag zu feiern! 🎂")
                return@update current
            }
            playSound(BabySound.CHEER)
            val giftMoney = 15.0 + (ageYears * 5.0)
            showToast("Alles Gute zum $ageYears. Geburtstag! 🎂🎁 Torte, Geschenke & +${String.format("%.2f", giftMoney)} € Geldsegen von der Familie!")
            current.copy(
                ageMonths = current.ageMonths + 12,
                euroBalance = current.euroBalance + giftMoney,
                happiness = 100f,
                energy = 100f,
                currentActivity = "Feiert den $ageYears. Geburtstag! 🥳🎂"
            )
        }
    }

    fun celebrateCommunion() {
        _uiState.update { current ->
            if (current.isSleeping) {
                showToast("Das Kind schläft. Wecke es auf für die Kommunion! ⛪")
                return@update current
            }
            if (current.ageMonths < 72) {
                showToast("Das Kind ist noch zu jung für die Kommunion (erst ab Schulalter / 6+ Jahren). ⛪")
                return@update current
            }
            playSound(BabySound.CHEER)
            showToast("Feierliche Erste Heilige Kommunion! ⛪🕊️ Festmahl, Familie & 50,00 € Geldgeschenke!")
            current.copy(
                euroBalance = current.euroBalance + 50.0,
                happiness = 100f,
                intelligence = current.intelligence + 15,
                currentActivity = "Feiert die Erste Heilige Kommunion ⛪✨"
            )
        }
    }

    private fun showToast(msg: String) {
        _toastMessage.value = msg
    }
}
