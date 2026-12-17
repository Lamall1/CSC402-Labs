package sa.edu.iau.cshj.studyplanner.data

import android.content.ContentProvider
import android.content.ContentValues
import android.content.UriMatcher
import android.database.Cursor
import android.net.Uri
import android.os.ParcelFileDescriptor
import androidx.sqlite.db.SimpleSQLiteQuery
import java.io.File

/**
 * Read-only Content Provider used to share the user's task list with receiving apps (Lab 11).
 * URI: content://sa.edu.iau.cshj.studyplanner.provider/tasks
 * CSV stream: content://sa.edu.iau.cshj.studyplanner.provider/tasks.csv
 * The provider is not globally exported; a receiving app gets temporary read access through the share intent.
 */
class StudyTaskContentProvider : ContentProvider() {
    private var database: StudyDatabase? = null
    private var matcher: UriMatcher = UriMatcher(UriMatcher.NO_MATCH)

    override fun onCreate(): Boolean {
        val appContext = context ?: return false
        database = StudyDatabase.getDatabase(appContext)
        val authority = "${appContext.packageName}.provider"
        matcher = UriMatcher(UriMatcher.NO_MATCH).apply {
            addURI(authority, "tasks", TASKS)
            addURI(authority, "tasks.csv", TASKS_CSV)
        }
        return true
    }

    override fun getType(uri: Uri): String = when (matcher.match(uri)) {
        TASKS -> "vnd.android.cursor.dir/vnd.${context?.packageName}.study_tasks"
        TASKS_CSV -> "text/csv"
        else -> throw IllegalArgumentException("Unknown URI: $uri")
    }

    override fun query(
        uri: Uri,
        projection: Array<out String>?,
        selection: String?,
        selectionArgs: Array<out String>?,
        sortOrder: String?
    ): Cursor {
        require(matcher.match(uri) == TASKS) { "Unsupported URI: $uri" }
        val cursor = requireNotNull(database).openHelper.readableDatabase.query(
            SimpleSQLiteQuery(
                "SELECT id, title, course, is_done, location_name, latitude, longitude, created_at " +
                    "FROM study_tasks ORDER BY id DESC"
            )
        )
        cursor.setNotificationUri(requireNotNull(context).contentResolver, uri)
        return cursor
    }

    override fun openFile(uri: Uri, mode: String): ParcelFileDescriptor {
        require(matcher.match(uri) == TASKS_CSV) { "Unsupported URI: $uri" }
        require(mode.startsWith("r")) { "The shared task export is read-only" }
        val appContext = requireNotNull(context)
        val cursor = requireNotNull(database).openHelper.readableDatabase.query(
            SimpleSQLiteQuery(
                "SELECT title, course, is_done, location_name, latitude, longitude " +
                    "FROM study_tasks ORDER BY id DESC"
            )
        )
        val csv = buildString {
            appendLine("title,course,is_done,location_name,latitude,longitude")
            cursor.use {
                while (it.moveToNext()) {
                    val values = (0 until it.columnCount).map { index ->
                        if (it.isNull(index)) "" else it.getString(index)
                    }
                    appendLine(values.joinToString(",") { value -> csvEscape(value) })
                }
            }
        }
        val exportFile = File(appContext.cacheDir, "shared_study_tasks.csv")
        exportFile.writeText(csv)
        return ParcelFileDescriptor.open(exportFile, ParcelFileDescriptor.MODE_READ_ONLY)
    }

    override fun insert(uri: Uri, values: ContentValues?): Uri? =
        throw UnsupportedOperationException("The shared task provider is read-only")

    override fun delete(uri: Uri, selection: String?, selectionArgs: Array<out String>?): Int =
        throw UnsupportedOperationException("The shared task provider is read-only")

    override fun update(
        uri: Uri,
        values: ContentValues?,
        selection: String?,
        selectionArgs: Array<out String>?
    ): Int = throw UnsupportedOperationException("The shared task provider is read-only")

    private fun csvEscape(value: String): String = "\"${value.replace("\"", "\"\"")}\""

    companion object {
        private const val TASKS = 1
        private const val TASKS_CSV = 2
    }
}
