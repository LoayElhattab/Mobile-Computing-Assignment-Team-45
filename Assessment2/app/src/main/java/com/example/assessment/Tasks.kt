import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "tasks")
data class Tasks(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,

    val taskName: String,

    val createdDate: String   // you can use String or Long depending on how you store dates
)
