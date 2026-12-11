package com.example.data

import com.example.model.MoodVideoCard
import java.util.Calendar

object CuratedMusicCatalog {

    val homeMoodTabs: List<String> = listOf(
        "Morning Mix",
        "Telugu",
        "Hindi",
        "English",
        "Movie Hits",
        "Workout",
        "Bath Relax"
    )

    fun timeOfDayGreeting(hourOfDay: Int = Calendar.getInstance().get(Calendar.HOUR_OF_DAY)): Pair<String, String> {
        return when (hourOfDay) {
            in 5..11 -> "Good Morning" to "6 AM – 11 AM • Melodies, positive Telugu, Hindi & English songs"
            in 12..16 -> "Good Afternoon" to "12 PM – 4 PM • Upbeat movie hits & rhythm mixes"
            in 17..20 -> "Good Evening" to "5 PM – 8 PM • Soulful acoustic, lofi & driving songs"
            else -> "Good Night" to "9 PM – 5 AM • Soft melodies, night relax & warm bass"
        }
    }

    fun searchQueryForMood(mood: String, nightRelaxOn: Boolean): String {
        if (nightRelaxOn && mood == "Night Relax") {
            return "telugu lofi relaxing night songs video"
        }
        return when (mood.lowercase()) {
            "morning mix" -> "telugu melody morning hit video songs"
            "night relax" -> "hindi telugu lofi slow reverb relaxing songs"
            "telugu" -> "latest telugu hit video songs"
            "hindi" -> "latest hindi romantic hit video songs"
            "english" -> "english chill pop hit video songs"
            "movie hits" -> "telugu hindi blockbuster movie video songs"
            "workout" -> "high energy gym bass workout songs"
            "bath relax" -> "relaxing acoustic spa lofi music"
            else -> "$mood hit video songs"
        }
    }

    fun getCuratedCardsForMood(mood: String, nightRelaxOn: Boolean): List<MoodVideoCard> {
        val allCards = listOf(
            // Telugu Mood & Movie Songs
            MoodVideoCard(
                id = "te_morning_1",
                title = "Butta Bomma — Ala Vaikunthapurramuloo",
                artist = "Armaan Malik • Aditya Music Telugu",
                language = "Telugu",
                moodTag = "Morning Mix",
                videoId = "rOirJKJoE0o",
                searchQuery = "butta bomma full video song ala vaikunthapurramuloo telugu",
                durationSeconds = 202,
                isLiveSearchResolved = false
            ),
            MoodVideoCard(
                id = "te_life_ram",
                title = "Inthandham — Sita Ramam Video Song",
                artist = "Vishal Chandrashekhar • Telugu Melody",
                language = "Telugu",
                moodTag = "Night Relax",
                videoId = "dOKQeqGNJwY",
                searchQuery = "inthandham video song sita ramam telugu",
                durationSeconds = 218,
                isLiveSearchResolved = false
            ),
            MoodVideoCard(
                id = "te_movie_hits",
                title = "Samajavaragamana — Telugu Blockbuster",
                artist = "Sid Sriram • Aditya Music",
                language = "Telugu",
                moodTag = "Movie Hits",
                videoId = "DBYk_tSHQsU",
                searchQuery = "samajavaragamana video song ala vaikunthapurramuloo telugu",
                durationSeconds = 225,
                isLiveSearchResolved = false
            ),
            MoodVideoCard(
                id = "te_mass_bass",
                title = "Naatu Naatu — RRR High Bass Video",
                artist = "M.M. Keeravaani • Tollywood Hits",
                language = "Telugu",
                moodTag = "Workout",
                videoId = "4_eEgJhsBMo",
                searchQuery = "naatu naatu full video song rrr telugu",
                durationSeconds = 275,
                isLiveSearchResolved = false
            ),

            // Hindi Mood & Movie Songs
            MoodVideoCard(
                id = "hi_soul_1",
                title = "Kesariya — Brahmāstra Video Song",
                artist = "Arijit Singh • Sony Music India",
                language = "Hindi",
                moodTag = "Morning Mix",
                videoId = "BddP6PYo2gs",
                searchQuery = "kesariya full video song brahmastra arijit singh",
                durationSeconds = 172,
                isLiveSearchResolved = false
            ),
            MoodVideoCard(
                id = "hi_night_lofi",
                title = "Apna Bana Le — Bhediya Romantic Mix",
                artist = "Arijit Singh • Zee Music Company",
                language = "Hindi",
                moodTag = "Night Relax",
                videoId = "ElZfdU54Cp8",
                searchQuery = "apna bana le full video bhediya arijit singh",
                durationSeconds = 262,
                isLiveSearchResolved = false
            ),
            MoodVideoCard(
                id = "hi_movie_1",
                title = "Bollywood Top Movie Video Hits",
                artist = "Hindi Cinema Theatre",
                language = "Hindi",
                moodTag = "Movie Hits",
                videoId = "BddP6PYo2gs",
                searchQuery = "latest bollywood hindi movie hit video songs",
                durationSeconds = 255,
                isLiveSearchResolved = false
            ),

            // English Mood & Theatre Songs
            MoodVideoCard(
                id = "en_morning_1",
                title = "Blinding Lights — Official Music Video",
                artist = "The Weeknd • English Pop",
                language = "English",
                moodTag = "Morning Mix",
                videoId = "4NRXx6U8ABQ",
                searchQuery = "the weeknd blinding lights official music video",
                durationSeconds = 262,
                isLiveSearchResolved = false
            ),
            MoodVideoCard(
                id = "en_chill_1",
                title = "Lofi Chill Radio — Late Night Beats",
                artist = "Lofi Girl • English",
                language = "English",
                moodTag = "Bath Relax",
                videoId = "jfKfPfyJRdk",
                searchQuery = "lofi hip hop radio beats to relax study",
                durationSeconds = 300,
                isLiveSearchResolved = false
            ),
            MoodVideoCard(
                id = "en_workout_1",
                title = "Believer — Imagine Dragons (Bass Boost)",
                artist = "Imagine Dragons • English",
                language = "English",
                moodTag = "Workout",
                videoId = "7wtfhZwyrcc",
                searchQuery = "imagine dragons believer official music video",
                durationSeconds = 216,
                isLiveSearchResolved = false
            )
        )

        val effectiveMood = if (nightRelaxOn && mood == "Morning Mix") "Night Relax" else mood
        val primaryMatches = allCards.filter {
            it.moodTag.equals(effectiveMood, ignoreCase = true) ||
                it.language.equals(effectiveMood, ignoreCase = true)
        }
        val rest = allCards.filterNot { primaryMatches.contains(it) }
        return (primaryMatches + rest).distinctBy { it.id }
    }
}
