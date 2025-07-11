// BookmarkDao.java
package com.example.tubes_andro;

import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.OnConflictStrategy;
import androidx.room.Query;

import java.util.List;

@Dao
public interface BookmarkDao {
    // Insert bookmark. IGNORE jika sudah ada (berdasarkan PrimaryKey)
    @Insert(onConflict = OnConflictStrategy.IGNORE)
    void insert(Bookmark bookmark);

    // Delete bookmark
    @Delete
    void delete(Bookmark bookmark);

    // Query untuk mendapatkan semua bookmark
    @Query("SELECT * FROM bookmarks ORDER BY name ASC")
    List<Bookmark> getAllBookmarks();

    // Query untuk mengecek apakah suatu TourismPlace sudah di-bookmark berdasarkan tourismPlaceId
    @Query("SELECT EXISTS(SELECT 1 FROM bookmarks WHERE tourismPlaceId = :tourismPlaceId LIMIT 1)")
    boolean isBookmarked(int tourismPlaceId);

    // Query untuk menghapus bookmark berdasarkan tourismPlaceId
    @Query("DELETE FROM bookmarks WHERE tourismPlaceId = :tourismPlaceId")
    void deleteByTourismPlaceId(int tourismPlaceId);
}