package info.cancertools.data.local

import android.content.Context
import androidx.room.Dao
import androidx.room.Database
import androidx.room.Entity
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.PrimaryKey
import androidx.room.Query
import androidx.room.Room
import androidx.room.RoomDatabase
import kotlinx.coroutines.flow.Flow

@Entity(tableName = "bookmarked_cancers")
data class BookmarkedCancerEntity(
    @PrimaryKey val cancerName: String,
    val zoneId: String,
    val zoneName: String,
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(
    tableName = "bookmarked_ctcae",
    primaryKeys = ["eventName", "version"]
)
data class BookmarkedCtcaeEntity(
    val eventName: String,
    val socName: String,
    val version: String,
    val description: String,
    val notes: String,
    val grade1: String,
    val grade2: String,
    val grade3: String,
    val grade4: String,
    val grade5: String,
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(
    tableName = "bookmarked_stages",
    primaryKeys = ["cancerName", "tLevel", "nLevel", "mLevel", "gLevel"]
)
data class BookmarkedStageEntity(
    val cancerName: String,
    val stageLevel: String,
    val tLevel: String,
    val nLevel: String,
    val mLevel: String,
    val gLevel: String,
    val createdAt: Long = System.currentTimeMillis()
)

@Dao
interface BookmarksDao {
    @Query("SELECT * FROM bookmarked_cancers ORDER BY createdAt DESC")
    fun observeBookmarkedCancers(): Flow<List<BookmarkedCancerEntity>>

    @Query("SELECT EXISTS(SELECT 1 FROM bookmarked_cancers WHERE cancerName = :cancerName)")
    fun observeIsCancerBookmarked(cancerName: String): Flow<Boolean>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCancer(entity: BookmarkedCancerEntity)

    @Query("DELETE FROM bookmarked_cancers WHERE cancerName = :cancerName")
    suspend fun deleteCancer(cancerName: String)

    @Query("SELECT * FROM bookmarked_ctcae ORDER BY createdAt DESC")
    fun observeBookmarkedCtcae(): Flow<List<BookmarkedCtcaeEntity>>

    @Query("SELECT EXISTS(SELECT 1 FROM bookmarked_ctcae WHERE eventName = :eventName AND version = :version)")
    fun observeIsCtcaeBookmarked(eventName: String, version: String): Flow<Boolean>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCtcae(entity: BookmarkedCtcaeEntity)

    @Query("DELETE FROM bookmarked_ctcae WHERE eventName = :eventName AND version = :version")
    suspend fun deleteCtcae(eventName: String, version: String)

    @Query("SELECT * FROM bookmarked_stages ORDER BY createdAt DESC")
    fun observeBookmarkedStages(): Flow<List<BookmarkedStageEntity>>

    @Query(
        "SELECT EXISTS(SELECT 1 FROM bookmarked_stages WHERE cancerName = :cancerName AND tLevel = :tLevel AND nLevel = :nLevel AND mLevel = :mLevel AND gLevel = :gLevel)"
    )
    fun observeIsStageBookmarked(
        cancerName: String,
        tLevel: String,
        nLevel: String,
        mLevel: String,
        gLevel: String
    ): Flow<Boolean>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertStage(entity: BookmarkedStageEntity)

    @Query(
        "DELETE FROM bookmarked_stages WHERE cancerName = :cancerName AND tLevel = :tLevel AND nLevel = :nLevel AND mLevel = :mLevel AND gLevel = :gLevel"
    )
    suspend fun deleteStage(
        cancerName: String,
        tLevel: String,
        nLevel: String,
        mLevel: String,
        gLevel: String
    )
}

@Database(
    entities = [
        BookmarkedCancerEntity::class,
        BookmarkedCtcaeEntity::class,
        BookmarkedStageEntity::class
    ],
    version = 1,
    exportSchema = false
)
abstract class BookmarksDatabase : RoomDatabase() {
    abstract fun bookmarksDao(): BookmarksDao

    companion object {
        @Volatile
        private var INSTANCE: BookmarksDatabase? = null

        fun getInstance(context: Context): BookmarksDatabase =
            INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    BookmarksDatabase::class.java,
                    "cancer_staging_bookmarks.db"
                ).build().also { INSTANCE = it }
            }
    }
}
