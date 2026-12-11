package com.example.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface PlaylistDao {

    @Query("SELECT * FROM playlists ORDER BY sortOrder ASC, id ASC")
    fun observePlaylists(): Flow<List<PlaylistEntity>>

    @Query("SELECT * FROM songs ORDER BY playlistId ASC, position ASC, id ASC")
    fun observeAllSongs(): Flow<List<SongEntity>>

    @Query("SELECT COUNT(*) FROM playlists")
    suspend fun getPlaylistCount(): Int

    @Query("SELECT id FROM playlists")
    suspend fun getAllPlaylistIds(): List<Long>

    @Query("SELECT COALESCE(MAX(sortOrder), -1) + 1 FROM playlists")
    suspend fun getNextPlaylistSortOrder(): Int

    @Query("SELECT COALESCE(MAX(position), -1) + 1 FROM songs WHERE playlistId = :playlistId")
    suspend fun getNextSongPosition(playlistId: Long): Int

    @Query("SELECT * FROM songs WHERE playlistId = :playlistId ORDER BY position ASC, id ASC")
    suspend fun getSongsForPlaylistSync(playlistId: Long): List<SongEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPlaylist(playlist: PlaylistEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSong(song: SongEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSongs(songs: List<SongEntity>)

    @Update
    suspend fun updateSong(song: SongEntity)

    @Update
    suspend fun updateSongs(songs: List<SongEntity>)

    @Query("UPDATE playlists SET name = :name WHERE id = :playlistId")
    suspend fun renamePlaylist(playlistId: Long, name: String)

    @Query("DELETE FROM playlists WHERE id = :playlistId")
    suspend fun deletePlaylist(playlistId: Long)

    @Query("UPDATE songs SET title = :title WHERE id = :songId")
    suspend fun updateSongTitle(songId: Long, title: String)

    @Query("DELETE FROM songs WHERE id = :songId")
    suspend fun deleteSong(songId: Long)

    @Transaction
    suspend fun moveSong(playlistId: Long, fromIndex: Int, toIndex: Int) {
        val current = getSongsForPlaylistSync(playlistId).toMutableList()
        if (fromIndex !in current.indices || toIndex !in current.indices || fromIndex == toIndex) {
            return
        }
        val moved = current.removeAt(fromIndex)
        current.add(toIndex, moved)
        val reindexed = current.mapIndexed { idx, song -> song.copy(position = idx) }
        updateSongs(reindexed)
    }

    @Transaction
    suspend fun reindexPlaylistSongs(playlistId: Long) {
        val current = getSongsForPlaylistSync(playlistId)
        val reindexed = current.mapIndexed { idx, song -> song.copy(position = idx) }
        if (reindexed.isNotEmpty()) {
            updateSongs(reindexed)
        }
    }

    @Transaction
    suspend fun seedInitialLibrary(
        playlistsWithSongs: List<Pair<PlaylistEntity, List<SongEntity>>>
    ) {
        if (getPlaylistCount() > 0) return
        val allSongs = mutableListOf<SongEntity>()
        for ((playlist, songs) in playlistsWithSongs) {
            val playlistId = insertPlaylist(playlist)
            songs.forEach { song ->
                allSongs.add(song.copy(playlistId = playlistId))
            }
        }
        if (allSongs.isNotEmpty()) {
            insertSongs(allSongs)
        }
    }
}
