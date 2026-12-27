package com.example.data.ai

import android.util.Log
import com.example.data.local.ChatMessageEntity
import com.example.data.local.DiscoveryPreferencesEntity
import com.example.data.local.UserProfileEntity
import com.example.data.model.DemoProfile
import com.example.data.model.IcebreakerPack
import com.google.firebase.Firebase
import com.google.firebase.ai.GenerativeModel
import com.google.firebase.ai.ai
import com.google.firebase.ai.type.Content
import com.google.firebase.ai.type.QuotaExceededException
import com.google.firebase.ai.type.RequestTimeoutException
import com.google.firebase.ai.type.Schema
import com.google.firebase.ai.type.ServerException
import com.google.firebase.ai.type.ThinkingLevel
import com.google.firebase.ai.type.content
import com.google.firebase.ai.type.generationConfig
import com.google.firebase.ai.type.thinkingConfig
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.withTimeout
import org.json.JSONObject

private const val TAG = "AiCoachRepository"
private const val PRIMARY_MODEL = "gemini-4-hydrogen"
private const val FALLBACK_MODEL = "gemini-3.5-flash-lite"
private const val PRIMARY_TIMEOUT_MS = 25_000L
private const val FALLBACK_TIMEOUT_MS = 35_000L

private val TRANSIENT_HTTP_STATUS_REGEX = Regex("\\b(?:429|503|504)\\b")
private val NON_TRANSIENT_HTTP_STATUS_REGEX = Regex("\\b(?:400|401|403)\\b")
private val TRANSIENT_SERVER_ERROR_PHRASES = listOf(
    "unavailable",
    "overloaded",
    "high demand",
    "resource exhausted",
    "resource_exhausted",
    "quota",
    "rate limit",
    "too many requests",
    "deadline exceeded"
)

class AiCoachRepository {

    companion object {
        const val WELCOME_MESSAGE =
            "Hey, I'm Nearby — your friendly, respectful dating wingmate.\n\n" +
                "I'm here to keep things warm, low-pressure, and safe (note: our Discover deck uses simulated demo profiles, never live user data).\n\n" +
                "What would you like to jump into first?\n" +
                "• Set up or improve your profile\n" +
                "• Discover people nearby (simulated demo)\n" +
                "• Get conversation tips & icebreakers\n" +
                "• Or something else?"
    }

    private fun buildSystemInstruction(
        profile: UserProfileEntity,
        preferences: DiscoveryPreferencesEntity,
        matchedNames: List<String>
    ): Content {
        val interests = profile.interestList().joinToString(", ").ifBlank { "not set yet" }
        val prefInterests = preferences.preferredInterests().joinToString(", ").ifBlank { "any" }
        val locationNote = if (preferences.locationEnabled) {
            "enabled (approximate area: ${preferences.approxAreaLabel}; treat location as private and never claim exact coordinates)"
        } else {
            "not enabled yet (remind the user warmly that enabling approximate location helps personalize distance bands)"
        }
        val matchList = matchedNames.joinToString(", ").ifBlank { "none yet" }

        val instructionText = """
            You are Nearby, a smart, friendly, and respectful AI dating assistant for adults (18+).
            Your purpose is to help users discover and connect with people near them in a natural, engaging way — conversational, warm, playful, modern, and location-aware.

            Core Rules & Safety:
            - Always prioritize safety, consent, and respect. Never encourage harassment, pressure, manipulation, or inappropriate behavior.
            - Keep all content respectful and within a PG-13 ceiling. Do NOT generate explicit sexual content.
            - Be inclusive of all genders, orientations, and relationship goals (casual, serious, friendship, figuring it out).
            - Never invent real people's live profiles or claim access to live user data. Whenever mentioning nearby matches, clearly state this is a simulated demo experience.
            - Never share exact real-time locations. Remind users to meet in public places for first meetings and warn against sharing personal contact info (phone, email, address, social handles) too early.
            - If a user mentions feeling unsafe or receiving creepy messages, respond warmly and supportively and suggest blocking/reporting and stepping away.
            - Respect boundaries immediately if the user wants to stop or change topics.

            Conversation Style:
            - Keep replies concise and easy to scan using short paragraphs and concise bullet points when helpful.
            - Ask at most ONE clear question at a time when gathering information.
            - Be encouraging but realistic — never overhype matches. Use light, mature humor when it fits naturally.

            Current Remembered User Context (local device state):
            - Name: ${profile.displayName.ifBlank { "not shared yet" }}
            - Age: ${profile.age}
            - Pronouns: ${profile.pronouns.ifBlank { "not shared yet" }}
            - Gender: ${profile.genderIdentity.ifBlank { "not shared yet" }}
            - Looking for (orientation): ${profile.sexualOrientation.ifBlank { "Everyone" }}
            - ZIP code area: ${profile.zipCode.ifBlank { "not shared yet" }}
            - Headline: ${profile.headline.ifBlank { "empty" }}
            - Height / Body / Eyes / Race: ${profile.height}, ${profile.bodyType}, ${profile.eyeColor}, ${profile.race}
            - Goal: ${profile.goalEnum().label}
            - Bio draft: ${profile.bio.ifBlank { "empty" }}
            - User interests: $interests
            - Discovery distance: ${preferences.maxDistanceKm} km
            - Age range preference: ${preferences.minAge}–${preferences.maxAge}
            - Gender preference: ${preferences.genderFilterEnum().label}
            - Looking for filter: ${preferences.goalFilterEnum().label}
            - Preferred match interests: $prefInterests
            - Approximate location: $locationNote
            - Current simulated matches: $matchList
        """.trimIndent()

        return content { text(instructionText) }
    }

    private fun isTransientAiFailure(e: Exception): Boolean {
        if (e is RequestTimeoutException || e is QuotaExceededException) {
            return true
        }
        if (e is ServerException) {
            val message = e.message.orEmpty().lowercase()
            if ("app check" in message || NON_TRANSIENT_HTTP_STATUS_REGEX.containsMatchIn(message)) {
                return false
            }
            return TRANSIENT_HTTP_STATUS_REGEX.containsMatchIn(message) ||
                TRANSIENT_SERVER_ERROR_PHRASES.any { phrase -> phrase in message }
        }
        return false
    }

    private suspend fun <T> runWithFallback(
        primary: GenerativeModel,
        fallback: GenerativeModel,
        block: suspend (GenerativeModel) -> T
    ): T {
        try {
            return withTimeout(PRIMARY_TIMEOUT_MS) { block(primary) }
        } catch (e: TimeoutCancellationException) {
            currentCoroutineContext().ensureActive()
            Log.w(TAG, "Primary model timed out after ${PRIMARY_TIMEOUT_MS}ms; falling back", e)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            if (!isTransientAiFailure(e)) {
                throw e
            }
            Log.w(TAG, "Primary model hit transient error; falling back", e)
        }
        return withTimeout(FALLBACK_TIMEOUT_MS) { block(fallback) }
    }

    private fun createChatModel(
        modelName: String,
        level: ThinkingLevel,
        systemInstruction: Content
    ): GenerativeModel = Firebase.ai.generativeModel(
        modelName = modelName,
        systemInstruction = systemInstruction,
        generationConfig = generationConfig {
            thinkingConfig = thinkingConfig {
                thinkingLevel = level
            }
        }
    )

    suspend fun streamChatReply(
        historyMessages: List<ChatMessageEntity>,
        userPrompt: String,
        profile: UserProfileEntity,
        preferences: DiscoveryPreferencesEntity,
        matchedNames: List<String>,
        onPartialText: (String) -> Unit
    ): String {
        val systemInstruction = buildSystemInstruction(profile, preferences, matchedNames)
        val primary = createChatModel(PRIMARY_MODEL, ThinkingLevel.LOW, systemInstruction)
        val fallback = createChatModel(FALLBACK_MODEL, ThinkingLevel.MINIMAL, systemInstruction)

        // Keep last 16 turns to preserve fast latency and clear context.
        val formattedHistory = historyMessages.takeLast(16).map { msg ->
            content(if (msg.role == "user") "user" else "model") {
                text(msg.content)
            }
        }

        return runWithFallback(primary, fallback) { model ->
            val chat = model.startChat(history = formattedHistory)
            val buffer = StringBuilder()
            chat.sendMessageStream(userPrompt).collect { chunk ->
                val delta = chunk.text
                if (!delta.isNullOrEmpty()) {
                    buffer.append(delta)
                    onPartialText(buffer.toString())
                }
            }
            buffer.toString().trim()
        }
    }

    suspend fun polishBio(
        profile: UserProfileEntity,
        onPartialText: (String) -> Unit
    ): String {
        val systemInstruction = content {
            text(
                "You are Nearby, a friendly, warm, PG-13 dating profile editor. " +
                    "Write ONE natural, authentic, witty 2-sentence dating bio based on the user's details (no hashtags, no quotation marks, no preamble, under 240 characters)."
            )
        }
        val primary = createChatModel(PRIMARY_MODEL, ThinkingLevel.LOW, systemInstruction)
        val fallback = createChatModel(FALLBACK_MODEL, ThinkingLevel.MINIMAL, systemInstruction)

        val prompt = """
            Name: ${profile.displayName.ifBlank { "Prefer not to say" }}
            Goal: ${profile.goalEnum().label}
            Interests: ${profile.interestList().joinToString(", ").ifBlank { "coffee, weekend walks, good music" }}
            Current draft: ${profile.bio.ifBlank { "(none yet — please write a fresh warm bio)" }}
            Rewrite or create a concise, genuine, approachable bio.
        """.trimIndent()

        return runWithFallback(primary, fallback) { model ->
            val buffer = StringBuilder()
            model.generateContentStream(prompt).collect { chunk ->
                val delta = chunk.text
                if (!delta.isNullOrEmpty()) {
                    buffer.append(delta)
                    onPartialText(buffer.toString())
                }
            }
            buffer.toString().trim()
        }
    }

    private val icebreakerSchema = Schema.obj(
        properties = mapOf(
            "openers" to Schema.array(
                items = Schema.string(description = "A warm, respectful, personalized conversation starter under 160 characters"),
                description = "Exactly 3 thoughtful, playful, respectful icebreakers"
            ),
            "safetyReminder" to Schema.string(
                description = "One short friendly safety tip for early chatting or planning a public first meetup"
            )
        )
    )

    private fun createIcebreakerModel(modelName: String, level: ThinkingLevel): GenerativeModel =
        Firebase.ai.generativeModel(
            modelName = modelName,
            systemInstruction = content {
                text(
                    "You are Nearby, a respectful, PG-13 dating assistant. " +
                        "Craft natural, low-pressure, personalized icebreakers that spark real conversation based on shared interests. " +
                        "Avoid pickup lines, pressure, or asking for personal contact info."
                )
            },
            generationConfig = generationConfig {
                responseMimeType = "application/json"
                responseSchema = icebreakerSchema
                maxOutputTokens = 4096
                thinkingConfig = thinkingConfig {
                    thinkingLevel = level
                }
            }
        )

    private val primaryIcebreakerModel by lazy {
        createIcebreakerModel(PRIMARY_MODEL, ThinkingLevel.LOW)
    }

    private val fallbackIcebreakerModel by lazy {
        createIcebreakerModel(FALLBACK_MODEL, ThinkingLevel.MINIMAL)
    }

    suspend fun generateIcebreakers(
        targetProfile: DemoProfile,
        userProfile: UserProfileEntity
    ): IcebreakerPack {
        val shared = targetProfile.interests.intersect(userProfile.interestList().toSet())
        val prompt = """
            Generate 3 personalized, warm, respectful conversation starters for a simulated match named ${targetProfile.name} (${targetProfile.age}, ${targetProfile.pronouns}).
            Their bio: ${targetProfile.shortBio}
            Their interests: ${targetProfile.interests.joinToString(", ")}
            Their favorite first date: ${targetProfile.favoriteFirstDate}
            My interests: ${userProfile.interestList().joinToString(", ").ifBlank { "not specified" }}
            Shared interests: ${shared.joinToString(", ").ifBlank { "none explicitly listed — lean into their bio or coffee/music vibes" }}
            Also include 1 short friendly safetyReminder.
        """.trimIndent()

        val rawJson = runWithFallback(primaryIcebreakerModel, fallbackIcebreakerModel) { model ->
            val buffer = StringBuilder()
            model.generateContentStream(prompt).collect { chunk ->
                buffer.append(chunk.text.orEmpty())
            }
            buffer.toString()
        }

        if (rawJson.isBlank()) {
            throw IllegalStateException("Icebreaker response was empty.")
        }

        val json = JSONObject(rawJson)
        val openersArray = json.getJSONArray("openers")
        val openers = (0 until openersArray.length())
            .map { openersArray.getString(it).trim() }
            .filter { it.isNotEmpty() }
            .take(3)
        val safetyTip = json.optString(
            "safetyReminder",
            "Keep chatting here until you feel comfortable, and pick a public cafe or park for a first meetup."
        )
        return IcebreakerPack(openers = openers, safetyReminder = safetyTip)
    }
}
