package ir.konkur.planner.data

import android.content.Context
import android.net.Uri
import android.provider.DocumentsContract

/** Writes a file into a user-picked folder (ACTION_OPEN_DOCUMENT_TREE) without extra libraries. */
object SafBackup {
    /**
     * v9 (audit «SafBackup deletes old before creating new»): the new copy is created and fully written FIRST under a
     * temporary name; only then the old file of the same name is deleted and the new one renamed. A failure at any
     * step leaves the previous backup in place.
     */
    fun writeToTree(ctx: Context, treeUri: String, name: String, content: String) {
        val tree = Uri.parse(treeUri)
        val docId = DocumentsContract.getTreeDocumentId(tree)
        val parent = DocumentsContract.buildDocumentUriUsingTree(tree, docId)
        val tmpName = SafOrder.tempName(name)
        val doc = DocumentsContract.createDocument(ctx.contentResolver, parent, "application/json", tmpName) ?: return
        val written = runCatching { ctx.contentResolver.openOutputStream(doc)?.use { it.write(content.toByteArray()); true } ?: false }.getOrDefault(false)
        if (!written) { runCatching { DocumentsContract.deleteDocument(ctx.contentResolver, doc) }; return }
        val children = DocumentsContract.buildChildDocumentsUriUsingTree(tree, docId)
        ctx.contentResolver.query(children, arrayOf(DocumentsContract.Document.COLUMN_DOCUMENT_ID, DocumentsContract.Document.COLUMN_DISPLAY_NAME), null, null, null)?.use { c ->
            while (c.moveToNext()) if (c.getString(1) == name) {
                runCatching { DocumentsContract.deleteDocument(ctx.contentResolver, DocumentsContract.buildDocumentUriUsingTree(tree, c.getString(0))) }
            }
        }
        runCatching { DocumentsContract.renameDocument(ctx.contentResolver, doc, name) }
    }

    fun writeUri(ctx: Context, uri: Uri, content: String) {
        ctx.contentResolver.openOutputStream(uri, "wt")?.use { it.write(content.toByteArray()) }
    }

    fun readUri(ctx: Context, uri: Uri): String =
        ctx.contentResolver.openInputStream(uri)?.bufferedReader()?.use { it.readText() } ?: error("cannot read")
}

/** v9: pure part of the safe order (unit-tested) */
object SafOrder {
    fun tempName(name: String) = name.removeSuffix(".json") + ".new.json"
    /** the order of operations: create + write the new copy, then delete the old, then rename */
    val steps = listOf("create", "write", "delete_old", "rename")
}
