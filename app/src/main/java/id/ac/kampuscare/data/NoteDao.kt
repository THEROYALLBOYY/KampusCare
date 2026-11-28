package id.ac.kampuscare.data
import androidx.room.*
import kotlinx.coroutines.flow.Flow
@Dao interface NoteDao {
 @Query("SELECT * FROM notes ORDER BY createdAt DESC, id DESC") fun newest(): Flow<List<Note>>
 @Query("SELECT * FROM notes ORDER BY createdAt ASC, id ASC") fun oldest(): Flow<List<Note>>
 @Query("SELECT * FROM notes WHERE id = :id") suspend fun getById(id: Long): Note?
 @Query("SELECT COUNT(*) FROM notes") fun count(): Flow<Int>
 @Insert suspend fun insert(note: Note): Long
 @Update suspend fun update(note: Note)
 @Delete suspend fun delete(note: Note)
}
