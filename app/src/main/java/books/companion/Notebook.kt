package books.companion

import android.app.Application
import android.content.ContentValues
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper
import java.util.UUID

internal data class Draft(val id: String = UUID.randomUUID().toString(), val text: String = "",
                          val time: Long = System.currentTimeMillis())

internal class Notebook(app: Application) : SQLiteOpenHelper(app, "notebook.db", null, 1) {
    override fun onCreate(db: SQLiteDatabase) {
        db.execSQL("CREATE TABLE drafts(id TEXT PRIMARY KEY, body TEXT NOT NULL, changed INTEGER NOT NULL)")
    }
    override fun onUpgrade(db: SQLiteDatabase, old: Int, new: Int) = error("Unsupported notebook version")
    fun load(): List<Draft> = readableDatabase.rawQuery(
        "SELECT id,body,changed FROM drafts ORDER BY changed DESC", null
    ).use { cursor ->
        buildList { while(cursor.moveToNext()) add(Draft(cursor.getString(0), cursor.getString(1), cursor.getLong(2))) }
    }
    fun write(draft: Draft) {
        val data = ContentValues().apply {
            put("id", draft.id)
            put("body", draft.text)
            put("changed", draft.time)
        }
        writableDatabase.replaceOrThrow("drafts", null, data)
    }
    fun delete(id: String) { writableDatabase.delete("drafts", "id=?", arrayOf(id)) }
}
