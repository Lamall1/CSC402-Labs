package sa.edu.iau.cshj.studyplanner.util

import android.content.ClipData
import android.content.Context
import android.content.Intent
import android.net.Uri
import sa.edu.iau.cshj.studyplanner.BuildConfig

fun shareTask(context: Context, title: String, course: String) {
    val sendIntent = Intent(Intent.ACTION_SEND).apply {
        putExtra(Intent.EXTRA_TEXT, "I'm studying: $title\nCourse: $course")
        type = "text/plain"
    }
    context.startActivity(Intent.createChooser(sendIntent, "Share task"))
}

/** Shares a read-only CSV stream through the app's Content Provider (Lab 11). */
fun shareTaskList(context: Context) {
    val contentUri = Uri.parse("content://${BuildConfig.APPLICATION_ID}.provider/tasks.csv")
    val sendIntent = Intent(Intent.ACTION_SEND).apply {
        type = "text/csv"
        putExtra(Intent.EXTRA_STREAM, contentUri)
        clipData = ClipData.newUri(context.contentResolver, "Study Planner tasks", contentUri)
        addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
    }
    context.startActivity(Intent.createChooser(sendIntent, "Share study tasks"))
}
