package com.example.data.model

import androidx.annotation.DrawableRes
import com.example.R
import java.util.Calendar

enum class RelationshipGoal(val label: String) {
    ANY("Open to all"),
    SERIOUS("Long-term"),
    CASUAL("Casual dating"),
    FRIENDSHIP("Friendship"),
    FIGURING_IT_OUT("Still figuring it out")
}

enum class GenderFilterOption(val label: String) {
    EVERYONE("Everyone"),
    WOMEN("Women"),
    MEN("Men"),
    NON_BINARY("Non-binary")
}

enum class InteractionStatus {
    LIKED,
    PASSED,
    MATCHED,
    BLOCKED,
    REPORTED
}

enum class CyberBackgroundPreset(val id: String, val label: String, @DrawableRes val drawableRes: Int) {
    CUBE("cyber_cube", "Neon Cube", R.drawable.img_cyber_cube),
    GRID("cyber_grid", "Cyber Grid", R.drawable.img_cyber_grid),
    CORRIDOR("cyber_corridor", "Laser Corridor", R.drawable.img_cyber_corridor);

    companion object {
        fun fromId(id: String?): CyberBackgroundPreset =
            entries.find { it.id == id } ?: CUBE
    }
}

data class DemoProfile(
    val id: String,
    val name: String,
    val age: Int,
    val pronouns: String,
    val genderCategory: GenderFilterOption,
    val approxDistanceKm: Int,
    val neighborhoodVibe: String,
    val zipArea: String,
    val relationshipGoal: RelationshipGoal,
    val headline: String,
    val shortBio: String,
    val photoDescription: String,
    val height: String,
    val bodyType: String,
    val eyeColor: String,
    val race: String,
    val interests: List<String>,
    val favoriteFirstDate: String,
    @DrawableRes val photoRes: Int? = null,
    val cardAccentSeed: Int = 0,
    val isPaidMember: Boolean = false,
    val heartsUser: Boolean = false
)

data class IcebreakerPack(
    val openers: List<String>,
    val safetyReminder: String
)

data class SafetyTip(
    val title: String,
    val summary: String,
    val category: String
)

object NearbyCatalog {
    val userGenderOptions = listOf("Man", "Woman", "Non-binary")
    val orientationOptions = listOf(
        "Women",
        "Men",
        "Everyone"
    )
    val bodyTypeOptions = listOf(
        "Slim", "Athletic", "Average", "Curvy", "Full-figured", "Prefer not to say"
    )
    val eyeColorOptions = listOf(
        "Brown", "Hazel", "Blue", "Green", "Gray", "Amber", "Dark"
    )
    val raceOptions = listOf(
        "Asian", "Black / African Descent", "Hispanic / Latino",
        "Middle Eastern", "Native / Indigenous", "Pacific Islander",
        "White / Caucasian", "Mixed", "Prefer not to say"
    )
    val heightOptions: List<String> = buildList {
        for (ft in 4..7) {
            val maxIn = if (ft == 7) 0 else 11
            val minIn = if (ft == 4) 6 else 0
            for (inch in minIn..maxIn) {
                add("$ft'$inch\"")
            }
        }
    }

    val allInterests: List<String> = listOf(
        "Synthwave",
        "Coffee walks",
        "Pottery",
        "Live music",
        "Bookstores",
        "Hiking",
        "Cooking",
        "Film photos",
        "Gaming",
        "Board games",
        "Gardening",
        "Cycling",
        "Museums",
        "Night markets",
        "Trivia",
        "Dogs"
    )

    val reportReasons: List<String> = listOf(
        "Creepy or disrespectful messages",
        "Harassment or pressure",
        "Asking for money or personal info",
        "Spam or fake profile",
        "Made me feel unsafe"
    )

    val safetyTips: List<SafetyTip> = listOf(
        SafetyTip(
            title = "Meet in a public spot first",
            summary = "Choose a busy cafe, arcade, daytime park, or museum where people are around, and arrange your own ride there and back.",
            category = "First Meetup"
        ),
        SafetyTip(
            title = "Hold off on personal contact info",
            summary = "Keep chatting inside the Inbox until you feel comfortable. Wait to share your phone number, home address, or workplace.",
            category = "Privacy"
        ),
        SafetyTip(
            title = "Tell a trusted friend your plan",
            summary = "Share who you're meeting, the general venue, and a quick check-in time before you head out.",
            category = "Check-In"
        ),
        SafetyTip(
            title = "Exact locations stay private",
            summary = "Nearby only works with approximate distance bands—never share live location pins with someone you just met.",
            category = "Location"
        ),
        SafetyTip(
            title = "Trust your instincts & block early",
            summary = "If someone pressures you, ignores boundaries, or feels off, step back immediately. Use Block & Report anytime.",
            category = "Boundaries"
        )
    )

    // Sorted closest to furthest by approxDistanceKm
    val demoProfiles: List<DemoProfile> = listOf(
        DemoProfile(
            id = "demo_maya",
            name = "Maya",
            age = 28,
            pronouns = "she/her",
            genderCategory = GenderFilterOption.WOMEN,
            approxDistanceKm = 2,
            neighborhoodVibe = "Neon arts district",
            zipArea = "94107",
            relationshipGoal = RelationshipGoal.SERIOUS,
            headline = "Ceramics by day, oat lattes & late-night vinyl",
            shortBio = "Part-time ceramicist, full-time oat latte critic. Looking for someone to swap book recommendations and wander weekend night markets.",
            photoDescription = "Warm sunlit smile at a cozy pottery studio holding a ceramic latte cup",
            height = "5'5\"",
            bodyType = "Average",
            eyeColor = "Brown",
            race = "Asian",
            interests = listOf("Pottery", "Coffee walks", "Night markets", "Bookstores"),
            favoriteFirstDate = "Espresso flight and browsing a local bookstore",
            photoRes = R.drawable.img_profile_maya_1798300707125,
            cardAccentSeed = 0,
            isPaidMember = true,
            heartsUser = true
        ),
        DemoProfile(
            id = "demo_sam",
            name = "Sam",
            age = 27,
            pronouns = "they/them",
            genderCategory = GenderFilterOption.NON_BINARY,
            approxDistanceKm = 4,
            neighborhoodVibe = "Botanical quarter",
            zipArea = "94110",
            relationshipGoal = RelationshipGoal.SERIOUS,
            headline = "Co-op board games, bookstores & houseplant jungle",
            shortBio = "Collecting too many houseplants and perfecting sourdough pancakes. Big fan of quiet museums, cooperative board games, and honest conversation.",
            photoDescription = "Smiling in a sunlit botanical bookstore wearing a warm terracotta knit sweater",
            height = "5'7\"",
            bodyType = "Slim",
            eyeColor = "Hazel",
            race = "Mixed",
            interests = listOf("Bookstores", "Gardening", "Board games", "Museums"),
            favoriteFirstDate = "Afternoon museum wander plus pastry tasting",
            photoRes = R.drawable.img_profile_sam_1798300708503,
            cardAccentSeed = 2,
            isPaidMember = false,
            heartsUser = true
        ),
        DemoProfile(
            id = "demo_devon",
            name = "Devon",
            age = 31,
            pronouns = "he/him",
            genderCategory = GenderFilterOption.MEN,
            approxDistanceKm = 6,
            neighborhoodVibe = "Riverside arcade loop",
            zipArea = "94103",
            relationshipGoal = RelationshipGoal.CASUAL,
            headline = "35mm street shots & unbeatable trivia guesses",
            shortBio = "Architect by day, amateur 35mm film photographer at neon dusk. Always down for park walks, spicy noodles, or retro gaming nights.",
            photoDescription = "Smiling in a golden-hour city park wearing an olive overshirt with a vintage film camera",
            height = "6'1\"",
            bodyType = "Athletic",
            eyeColor = "Dark",
            race = "Black / African Descent",
            interests = listOf("Film photos", "Gaming", "Trivia", "Live music"),
            favoriteFirstDate = "Retro arcade challenge followed by street tacos",
            photoRes = R.drawable.img_profile_devon_1798300708118,
            cardAccentSeed = 1,
            isPaidMember = true,
            heartsUser = true
        ),
        DemoProfile(
            id = "demo_priya",
            name = "Priya",
            age = 29,
            pronouns = "she/her",
            genderCategory = GenderFilterOption.WOMEN,
            approxDistanceKm = 11,
            neighborhoodVibe = "Westside market loop",
            zipArea = "94115",
            relationshipGoal = RelationshipGoal.FRIENDSHIP,
            headline = "Synth playlists, late bike rides & spicy chai",
            shortBio = "Product designer new to the area looking for kind humans to explore live acoustic shows, cooking nights, and weekend bike paths.",
            photoDescription = "Illustrative cyber card — neon terrace table with chai and sketchbooks",
            height = "5'4\"",
            bodyType = "Curvy",
            eyeColor = "Brown",
            race = "Asian",
            interests = listOf("Synthwave", "Cooking", "Cycling", "Live music"),
            favoriteFirstDate = "Saturday farmers market and outdoor chai",
            photoRes = null,
            cardAccentSeed = 0,
            isPaidMember = false,
            heartsUser = true
        ),
        DemoProfile(
            id = "demo_mateo",
            name = "Mateo",
            age = 33,
            pronouns = "he/him",
            genderCategory = GenderFilterOption.MEN,
            approxDistanceKm = 18,
            neighborhoodVibe = "Harbor & boardwalk",
            zipArea = "94123",
            relationshipGoal = RelationshipGoal.SERIOUS,
            headline = "Music teacher, homemade pasta & rescue pup dad",
            shortBio = "Elementary music teacher and proud rescue-dog dad. Happiest making fresh pasta from scratch or finding hidden bakery gems.",
            photoDescription = "Illustrative cyber card — coastal neon twilight walk with a coffee thermos",
            height = "5'10\"",
            bodyType = "Average",
            eyeColor = "Amber",
            race = "Hispanic / Latino",
            interests = listOf("Dogs", "Cooking", "Live music", "Hiking"),
            favoriteFirstDate = "Dog-friendly park stroll near a public bakery patio",
            photoRes = null,
            cardAccentSeed = 1
        ),
        DemoProfile(
            id = "demo_elena",
            name = "Elena",
            age = 25,
            pronouns = "she/her",
            genderCategory = GenderFilterOption.WOMEN,
            approxDistanceKm = 26,
            neighborhoodVibe = "Hilltop conservatory",
            zipArea = "94117",
            relationshipGoal = RelationshipGoal.FIGURING_IT_OUT,
            headline = "Indie sci-fi, urban ecology & museum nights",
            shortBio = "Graduate student in urban ecology who gets way too excited about moss, synthwave shows, and competitive trivia rounds.",
            photoDescription = "Illustrative cyber card — midnight glasshouse glowing in electric cyan",
            height = "5'6\"",
            bodyType = "Slim",
            eyeColor = "Green",
            race = "White / Caucasian",
            interests = listOf("Museums", "Synthwave", "Trivia", "Film photos", "Board games"),
            favoriteFirstDate = "Conservatory evening exhibit and a tea shop",
            photoRes = null,
            cardAccentSeed = 2,
            isPaidMember = true,
            heartsUser = false
        )
    ).sortedBy { it.approxDistanceKm }

    fun calculateAge(birthdayIso: String): Int? {
        val parts = birthdayIso.trim().split("-")
        if (parts.size != 3) return null
        val year = parts[0].toIntOrNull() ?: return null
        val month = parts[1].toIntOrNull() ?: return null
        val day = parts[2].toIntOrNull() ?: return null
        if (year < 1900 || month !in 1..12 || day !in 1..31) return null

        val cal = Calendar.getInstance()
        val nowYear = cal.get(Calendar.YEAR)
        val nowMonth = cal.get(Calendar.MONTH) + 1
        val nowDay = cal.get(Calendar.DAY_OF_MONTH)

        var age = nowYear - year
        if (nowMonth < month || (nowMonth == month && nowDay < day)) {
            age--
        }
        return age
    }

    fun detectEarlyContactInfo(text: String): String? {
        val phoneRegex = Regex("""(\+?\d[\d\s\-()]{7,}\d)""")
        val emailRegex = Regex("""[A-Za-z0-9._%+\-]+@[A-Za-z0-9.\-]+\.[A-Za-z]{2,}""")
        val handleRegex = Regex("""(?<!\w)@[A-Za-z0-9_]{3,}""")
        val addressKeywords = listOf("my address", "apartment ", "apt ", "come over to my house", "meet at my place")
        val lower = text.lowercase()
        return when {
            emailRegex.containsMatchIn(text) -> "email address"
            phoneRegex.containsMatchIn(text) -> "phone number"
            handleRegex.containsMatchIn(text) -> "social handle"
            addressKeywords.any { it in lower } -> "home address"
            else -> null
        }
    }
}
