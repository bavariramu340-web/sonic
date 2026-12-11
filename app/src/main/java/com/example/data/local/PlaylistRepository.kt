package com.example.data.local

import com.example.model.PlaylistItem
import com.example.model.SongItem
import com.example.util.YouTubeUtils
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine

class PlaylistRepository(private val dao: PlaylistDao) {

    val playlistsFlow: Flow<List<PlaylistItem>> = combine(
        dao.observePlaylists(),
        dao.observeAllSongs()
    ) { playlists, songs ->
        val grouped = songs.groupBy { it.playlistId }
        playlists.map { p ->
            PlaylistItem(
                id = p.id,
                name = p.name,
                description = p.description,
                artKey = p.artKey,
                isDefault = p.isDefault,
                songs = (grouped[p.id] ?: emptyList()).map { s ->
                    SongItem(
                        id = s.id,
                        playlistId = s.playlistId,
                        title = s.title,
                        artist = s.artist,
                        youtubeUrl = s.youtubeUrl,
                        youtubeVideoId = s.youtubeVideoId,
                        durationSeconds = s.durationSeconds,
                        position = s.position
                    )
                }
            )
        }
    }

    suspend fun ensureDefaultPlaylistsSeeded() {
        if (dao.getPlaylistCount() > 0) {
            upgradeLegacySilentStarterTracks()
            return
        }

        val bathPlaylist = PlaylistEntity(
            name = "Bath Playlist",
            description = "Warm acoustic & ambient soundscapes tuned for hands-free Bath Mode.",
            artKey = "bath",
            sortOrder = 0,
            isDefault = true
        )
        val bathSongs = listOf(
            SongEntity(
                playlistId = 0L,
                title = "Lofi Chill Radio — Beats to Relax",
                artist = "Lofi Girl",
                youtubeUrl = "https://www.youtube.com/watch?v=jfKfPfyJRdk",
                youtubeVideoId = "jfKfPfyJRdk",
                durationSeconds = 300,
                position = 0
            ),
            SongEntity(
                playlistId = 0L,
                title = "Inthandham — Sita Ramam Melody",
                artist = "Vishal Chandrashekhar",
                youtubeUrl = "https://www.youtube.com/watch?v=dOKQeqGNJwY",
                youtubeVideoId = "dOKQeqGNJwY",
                durationSeconds = 218,
                position = 1
            ),
            SongEntity(
                playlistId = 0L,
                title = "Synthwave Ambient Drift",
                artist = "Lofi Girl Synthwave",
                youtubeUrl = "https://www.youtube.com/watch?v=4xDzrJKXOOY",
                youtubeVideoId = "4xDzrJKXOOY",
                durationSeconds = 320,
                position = 2
            )
        )

        val theatrePlaylist = PlaylistEntity(
            name = "Home Theatre",
            description = "Deep cinematic bass and spatial soundtracks for your living room system.",
            artKey = "theatre",
            sortOrder = 1,
            isDefault = true
        )
        val theatreSongs = listOf(
            SongEntity(
                playlistId = 0L,
                title = "Naatu Naatu — RRR Theatre Bass",
                artist = "M.M. Keeravaani",
                youtubeUrl = "https://www.youtube.com/watch?v=4_eEgJhsBMo",
                youtubeVideoId = "4_eEgJhsBMo",
                durationSeconds = 275,
                position = 0
            ),
            SongEntity(
                playlistId = 0L,
                title = "Believer — Surround Bass Mix",
                artist = "Imagine Dragons",
                youtubeUrl = "https://www.youtube.com/watch?v=7wtfhZwyrcc",
                youtubeVideoId = "7wtfhZwyrcc",
                durationSeconds = 216,
                position = 1
            ),
            SongEntity(
                playlistId = 0L,
                title = "Big Buck Bunny — Surround Demo",
                artist = "Blender Studio",
                youtubeUrl = "https://www.youtube.com/watch?v=aqz-KE-bpKQ",
                youtubeVideoId = "aqz-KE-bpKQ",
                durationSeconds = 596,
                position = 2
            )
        )

        val relaxPlaylist = PlaylistEntity(
            name = "Relax",
            description = "Late-night downtempo frequencies and calm lo-fi focus sessions.",
            artKey = "relax",
            sortOrder = 2,
            isDefault = true
        )
        val relaxSongs = listOf(
            SongEntity(
                playlistId = 0L,
                title = "Apna Bana Le — Acoustic Mix",
                artist = "Arijit Singh",
                youtubeUrl = "https://www.youtube.com/watch?v=ElZfdU54Cp8",
                youtubeVideoId = "ElZfdU54Cp8",
                durationSeconds = 262,
                position = 0
            ),
            SongEntity(
                playlistId = 0L,
                title = "Lofi Chill Radio — Beats to Study",
                artist = "Lofi Girl",
                youtubeUrl = "https://www.youtube.com/watch?v=jfKfPfyJRdk",
                youtubeVideoId = "jfKfPfyJRdk",
                durationSeconds = 300,
                position = 1
            )
        )

        val morningPlaylist = PlaylistEntity(
            name = "Morning Songs",
            description = "Bright atmospheric grooves to energize your morning routine.",
            artKey = "morning",
            sortOrder = 3,
            isDefault = true
        )
        val morningSongs = listOf(
            SongEntity(
                playlistId = 0L,
                title = "Butta Bomma — Morning Groove",
                artist = "Armaan Malik • Thaman S",
                youtubeUrl = "https://www.youtube.com/watch?v=rOirJKJoE0o",
                youtubeVideoId = "rOirJKJoE0o",
                durationSeconds = 202,
                position = 0
            ),
            SongEntity(
                playlistId = 0L,
                title = "Kesariya — Morning Romance",
                artist = "Arijit Singh",
                youtubeUrl = "https://www.youtube.com/watch?v=BddP6PYo2gs",
                youtubeVideoId = "BddP6PYo2gs",
                durationSeconds = 172,
                position = 1
            )
        )

        val favoritesPlaylist = PlaylistEntity(
            name = "Favorites",
            description = "Your pinned go-to tracks ready for instant voice playback.",
            artKey = "favorites",
            sortOrder = 4,
            isDefault = true
        )
        val favoritesSongs = listOf(
            SongEntity(
                playlistId = 0L,
                title = "Samajavaragamana — Favorites",
                artist = "Sid Sriram • Thaman S",
                youtubeUrl = "https://www.youtube.com/watch?v=DBYk_tSHQsU",
                youtubeVideoId = "DBYk_tSHQsU",
                durationSeconds = 225,
                position = 0
            ),
            SongEntity(
                playlistId = 0L,
                title = "Blinding Lights — Favorites",
                artist = "The Weeknd",
                youtubeUrl = "https://www.youtube.com/watch?v=4NRXx6U8ABQ",
                youtubeVideoId = "4NRXx6U8ABQ",
                durationSeconds = 262,
                position = 1
            )
        )

        dao.seedInitialLibrary(
            listOf(
                bathPlaylist to bathSongs,
                theatrePlaylist to theatreSongs,
                relaxPlaylist to relaxSongs,
                morningPlaylist to morningSongs,
                favoritesPlaylist to favoritesSongs
            )
        )
    }

    private suspend fun upgradeLegacySilentStarterTracks() {
        val legacyMap = mapOf(
            "Warm Slate & Rain Echoes" to Triple("Lofi Chill Radio — Beats to Relax", "Lofi Girl", "jfKfPfyJRdk"),
            "Still Water Resonance" to Triple("Inthandham — Sita Ramam Melody", "Vishal Chandrashekhar", "dOKQeqGNJwY"),
            "Obsidian Cinema Overture" to Triple("Naatu Naatu — RRR Theatre Bass", "M.M. Keeravaani", "4_eEgJhsBMo"),
            "Subwoofer Calibration Sweep" to Triple("Big Buck Bunny — Surround Demo", "Blender Studio", "aqz-KE-bpKQ"),
            "Midnight Aurora Drift" to Triple("Apna Bana Le — Acoustic Mix", "Arijit Singh", "ElZfdU54Cp8"),
            "Weightless (Ambient Study)" to Triple("Lofi Chill Radio — Beats to Study", "Lofi Girl", "jfKfPfyJRdk"),
            "Electric Dawn Rise" to Triple("Butta Bomma — Morning Groove", "Armaan Malik • Thaman S", "rOirJKJoE0o"),
            "Espresso Skyline" to Triple("Kesariya — Morning Romance", "Arijit Singh", "BddP6PYo2gs"),
            "Neon Blue Reverie" to Triple("Samajavaragamana — Favorites", "Sid Sriram • Thaman S", "DBYk_tSHQsU"),
            "Velvet Sub-Bass Lounge" to Triple("Blinding Lights — Favorites", "The Weeknd", "4NRXx6U8ABQ")
        )
        val allPlaylists = dao.getAllPlaylistIds()
        // Query songs for each playlist and upgrade only legacy silent starter entries
        for (playlistId in allPlaylists) {
            val songs = dao.getSongsForPlaylistSync(playlistId)
            val updates = songs.mapNotNull { entity ->
                if (entity.youtubeVideoId.isNullOrBlank()) {
                    val replacement = legacyMap[entity.title]
                    if (replacement != null) {
                        val (newTitle, newArtist, videoId) = replacement
                        entity.copy(
                            title = newTitle,
                            artist = newArtist,
                            youtubeUrl = YouTubeUtils.normalizeWatchUrl(videoId),
                            youtubeVideoId = videoId
                        )
                    } else null
                } else null
            }
            if (updates.isNotEmpty()) {
                dao.updateSongs(updates)
            }
        }
    }

    suspend fun createPlaylist(name: String, description: String = "Custom home theatre playlist"): Long {
        val nextOrder = dao.getNextPlaylistSortOrder()
        return dao.insertPlaylist(
            PlaylistEntity(
                name = name.trim(),
                description = description.trim(),
                artKey = "custom",
                sortOrder = nextOrder,
                isDefault = false
            )
        )
    }

    suspend fun renamePlaylist(playlistId: Long, newName: String) {
        dao.renamePlaylist(playlistId, newName.trim())
    }

    suspend fun deletePlaylist(playlistId: Long) {
        dao.deletePlaylist(playlistId)
    }

    suspend fun addYouTubeSong(
        playlistId: Long,
        youtubeUrl: String,
        title: String,
        artist: String = "YouTube",
        durationSeconds: Int = 240
    ): Long {
        val videoId = YouTubeUtils.extractVideoId(youtubeUrl)
            ?: throw IllegalArgumentException("Please enter a valid YouTube video URL.")
        val normalizedUrl = YouTubeUtils.normalizeWatchUrl(videoId)
        val nextPos = dao.getNextSongPosition(playlistId)
        return dao.insertSong(
            SongEntity(
                playlistId = playlistId,
                title = title.trim().ifBlank { "YouTube Track ($videoId)" },
                artist = artist.trim().ifBlank { "YouTube" },
                youtubeUrl = normalizedUrl,
                youtubeVideoId = videoId,
                durationSeconds = durationSeconds.coerceAtLeast(30),
                position = nextPos
            )
        )
    }

    suspend fun addManualSong(
        playlistId: Long,
        title: String,
        artist: String,
        durationSeconds: Int
    ): Long {
        val nextPos = dao.getNextSongPosition(playlistId)
        return dao.insertSong(
            SongEntity(
                playlistId = playlistId,
                title = title.trim(),
                artist = artist.trim().ifBlank { "Manual Track" },
                youtubeUrl = null,
                youtubeVideoId = null,
                durationSeconds = durationSeconds.coerceIn(15, 7200),
                position = nextPos
            )
        )
    }

    suspend fun updateSongTitle(songId: Long, newTitle: String) {
        dao.updateSongTitle(songId, newTitle.trim())
    }

    suspend fun removeSong(playlistId: Long, songId: Long) {
        dao.deleteSong(songId)
        dao.reindexPlaylistSongs(playlistId)
    }

    suspend fun moveSong(playlistId: Long, fromIndex: Int, toIndex: Int) {
        dao.moveSong(playlistId, fromIndex, toIndex)
    }
}
