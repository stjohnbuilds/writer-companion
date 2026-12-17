package books.companion

import android.app.Application
import android.content.ContentValues
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper
import java.util.UUID

internal data class Draft(val id: String = UUID.randomUUID().toString(), val text: String = "",
                          val time: Long = System.currentTimeMillis())
internal data class Recent(val id: String, val title: String)

internal class Notebook(app: Application) : SQLiteOpenHelper(app, "notebook.db", null, 4) {
    override fun onCreate(db: SQLiteDatabase) {
        db.execSQL("CREATE TABLE drafts(id TEXT PRIMARY KEY, body TEXT NOT NULL, changed INTEGER NOT NULL)")
        createHistory(db)
        createTitles(db)
    }
    // A name the user gave a chat. Chats without one are named after their first message.
    private fun createTitles(db: SQLiteDatabase) {
        db.execSQL("CREATE TABLE titles(chat TEXT PRIMARY KEY, title TEXT NOT NULL)")
    }
    private fun createHistory(db: SQLiteDatabase) {
        db.execSQL("CREATE TABLE exchanges(seq INTEGER PRIMARY KEY, question TEXT NOT NULL, answer TEXT NOT NULL, model TEXT NOT NULL, account TEXT NOT NULL, chat TEXT NOT NULL)")
        indexChats(db)
    }
    private fun indexChats(db: SQLiteDatabase) {
        db.execSQL("CREATE INDEX chat_order ON exchanges(chat,seq)")
    }
    override fun onUpgrade(db: SQLiteDatabase, old: Int, new: Int) {
        check(new == 4 && old in 1..3)
        if (old == 1) createHistory(db) else if (old == 2) {
            val id = db.rawQuery("SELECT id FROM drafts ORDER BY changed DESC,rowid DESC LIMIT 1", null)
                .use { if (it.moveToFirst()) it.getString(0) else UUID.randomUUID().toString() }
            db.execSQL("INSERT OR IGNORE INTO drafts VALUES(?,?,?)", arrayOf(id,"",System.currentTimeMillis()))
            db.execSQL("ALTER TABLE exchanges ADD COLUMN chat TEXT NOT NULL DEFAULT ''")
            db.execSQL("UPDATE exchanges SET chat=?", arrayOf(id))
            indexChats(db)
        }
        createTitles(db)
    }
    fun recent(): List<Recent> = readableDatabase.rawQuery("""
        SELECT id, coalesce((SELECT title FROM titles WHERE chat=drafts.id),
            (SELECT substr(question,1,90) FROM exchanges WHERE chat=drafts.id ORDER BY seq LIMIT 1),
            substr(body,1,90)) AS title
        FROM drafts WHERE length(trim(body))>0 OR EXISTS(SELECT 1 FROM exchanges WHERE chat=drafts.id)
        ORDER BY changed DESC,rowid DESC
    """, null).use { c ->
        buildList { while (c.moveToNext()) add(Recent(c.getString(0), c.getString(1))) }
    }
    fun history(id: String) = historyBefore(id, Long.MAX_VALUE)
    fun historyBefore(id: String, seq: Long): List<Exchange> = readableDatabase.rawQuery(
        "SELECT question,answer,model,account,seq FROM exchanges WHERE chat=? AND seq<? ORDER BY seq DESC LIMIT 100", arrayOf(id,seq.toString())
    ).use { c ->
        buildList {
            while(c.moveToNext()) add(Exchange(c.getString(0), c.getString(1), c.getString(2), c.getString(3), c.getLong(4)))
        }.reversed()
    }
    fun submit(turn: Exchange, empty: Draft): Exchange {
        val db = writableDatabase
        db.beginTransaction()
        try {
            val row = ContentValues().apply {
                put("question",turn.question)
                put("answer","")
                put("model",turn.model)
                put("account",turn.account)
                put("chat",empty.id)
            }
            val seq = db.insertOrThrow("exchanges",null,row)
            write(empty)
            db.setTransactionSuccessful()
            return turn.copy(seq = seq)
        } finally { db.endTransaction() }
    }
    fun complete(chat: String, seq: Long, answer: String) {
        require(answer.isNotBlank())
        val data = ContentValues().apply { put("answer",answer) }
        check(writableDatabase.update("exchanges", data, "chat=? AND seq=? AND answer=''", arrayOf(chat,seq.toString())) == 1)
    }
    fun current(id: String): Draft = readableDatabase.rawQuery(
        "SELECT body,changed FROM drafts WHERE id=?", arrayOf(id)
    ).use { cursor ->
        if (cursor.moveToNext()) Draft(id, cursor.getString(0), cursor.getLong(1)) else Draft(id)
    }
    fun write(draft: Draft) {
        val data = ContentValues().apply {
            put("id", draft.id)
            put("body", draft.text)
            put("changed", draft.time)
        }
        writableDatabase.replaceOrThrow("drafts", null, data)
    }
    // An empty name goes back to the automatic one.
    fun rename(id: String, title: String) {
        if (title.isBlank()) writableDatabase.delete("titles", "chat=?", arrayOf(id))
        else writableDatabase.replaceOrThrow("titles", null, ContentValues().apply { put("chat", id); put("title", title) })
    }
    // Removes the chat, its messages and its name from this phone.
    fun deleteChat(id: String) {
        val db = writableDatabase
        db.beginTransaction()
        try {
            db.delete("exchanges", "chat=?", arrayOf(id))
            db.delete("titles", "chat=?", arrayOf(id))
            db.delete("drafts", "id=?", arrayOf(id))
            db.setTransactionSuccessful()
        } finally { db.endTransaction() }
    }
    fun clearHistory(id: String) { writableDatabase.delete("exchanges", "chat=?", arrayOf(id)) }
}
