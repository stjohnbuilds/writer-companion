package books.companion

import android.app.Application
import android.content.ContentValues
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper
import java.util.UUID

internal data class Draft(val id: String = UUID.randomUUID().toString(), val text: String = "",
                          val time: Long = System.currentTimeMillis())

internal class Notebook(app: Application) : SQLiteOpenHelper(app, "notebook.db", null, 2) {
    override fun onCreate(db: SQLiteDatabase) {
        db.execSQL("CREATE TABLE drafts(id TEXT PRIMARY KEY, body TEXT NOT NULL, changed INTEGER NOT NULL)")
        createHistory(db)
    }
    private fun createHistory(db: SQLiteDatabase) {
        db.execSQL("CREATE TABLE exchanges(seq INTEGER PRIMARY KEY, question TEXT NOT NULL, answer TEXT NOT NULL, model TEXT NOT NULL, account TEXT NOT NULL)")
    }
    override fun onUpgrade(db: SQLiteDatabase, old: Int, new: Int) {
        check(old == 1 && new == 2)
        createHistory(db)
    }
    fun history(): List<Exchange> = readableDatabase.rawQuery(
        "SELECT question,answer,model,account FROM exchanges ORDER BY seq DESC LIMIT 100", null
    ).use { c ->
        buildList { while(c.moveToNext()) add(Exchange(c.getString(0), c.getString(1), c.getString(2), c.getString(3))) }.reversed()
    }
    fun complete(turn: Exchange, empty: Draft) {
        val db = writableDatabase
        db.beginTransaction()
        try {
            db.execSQL("INSERT INTO exchanges(question,answer,model,account) VALUES(?,?,?,?)",
                arrayOf(turn.question, turn.answer, turn.model, turn.account))
            write(empty)
            db.setTransactionSuccessful()
        } finally { db.endTransaction() }
    }
    fun current(): Draft? = readableDatabase.rawQuery(
        "SELECT id,body,changed FROM drafts ORDER BY changed DESC, rowid DESC LIMIT 1", null
    ).use { cursor ->
        if (cursor.moveToNext()) Draft(cursor.getString(0), cursor.getString(1), cursor.getLong(2)) else null
    }
    fun write(draft: Draft) {
        val data = ContentValues().apply {
            put("id", draft.id)
            put("body", draft.text)
            put("changed", draft.time)
        }
        writableDatabase.replaceOrThrow("drafts", null, data)
    }
    fun clearHistory() { writableDatabase.delete("exchanges", null, null) }
}
