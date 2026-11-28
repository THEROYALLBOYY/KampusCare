package id.ac.kampuscare.data
import androidx.room.Entity
import androidx.room.PrimaryKey
@Entity(tableName = "notes")
data class Note(@PrimaryKey(autoGenerate = true) val id: Long = 0, val title: String, val category: String, val location: String, val description: String, val createdAt: Long = System.currentTimeMillis())
