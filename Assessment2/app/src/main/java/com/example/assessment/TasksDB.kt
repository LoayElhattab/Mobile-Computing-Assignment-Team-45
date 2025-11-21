import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import android.content.Context
import kotlin.jvm.java

@Database(
    entities = [Tasks::class],
    version = 1,
    exportSchema = false
)
abstract class TasksDB : RoomDatabase() {

    abstract fun taskDao(): TasksDao

    companion object {
        @Volatile
        private var INSTANCE: TasksDB? = null

        fun getDatabase(context: Context): TasksDB {
            if (INSTANCE == null) {
                synchronized(TasksDB::class.java) {
                    INSTANCE = Room.databaseBuilder(
                        context.applicationContext,
                        TasksDB::class.java,
                        "tasks_db"
                    ).build()

                }

            }
            return INSTANCE!!

        }
    }
}
