package com.example.ucppam.data.local

import android.content.ContentUris
import android.content.ContentValues
import android.content.Context
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Typeface
import android.net.Uri
import android.os.Build
import android.os.Environment
import android.provider.MediaStore
import com.example.ucppam.data.model.DeckDto
import java.io.File
import java.io.FileOutputStream
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

data class LocalDecklistFile(
    val id: Long,
    val displayName: String,
    val uri: Uri,
    val dateModified: Long
)

class LocalDecklistStorage(private val context: Context) {

    fun exportDeckToPng(deck: DeckDto, trainerName: String): Result<LocalDecklistFile> {
        return try {
            val bitmap = renderDeckBitmap(deck, trainerName)
            val timestamp = SimpleDateFormat("yyyyMMdd_HHmmss", Locale.getDefault()).format(Date())
            val safeName = deck.deckName.replace(Regex("[^A-Za-z0-9_-]"), "_")
            val fileName = "TCGDeck_${safeName}_$timestamp.png"

            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                val values = ContentValues().apply {
                    put(MediaStore.Images.Media.DISPLAY_NAME, fileName)
                    put(MediaStore.Images.Media.MIME_TYPE, "image/png")
                    put(MediaStore.Images.Media.RELATIVE_PATH, "${Environment.DIRECTORY_PICTURES}/TCGDeckTracker")
                    put(MediaStore.Images.Media.IS_PENDING, 1)
                }
                val resolver = context.contentResolver
                val uri = resolver.insert(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, values)
                    ?: return Result.failure(Exception("Gagal membuat berkas di MediaStore"))

                resolver.openOutputStream(uri)?.use { out ->
                    bitmap.compress(Bitmap.CompressFormat.PNG, 100, out)
                }

                values.clear()
                values.put(MediaStore.Images.Media.IS_PENDING, 0)
                resolver.update(uri, values, null, null)

                val id = ContentUris.parseId(uri)
                Result.success(LocalDecklistFile(id, fileName, uri, System.currentTimeMillis() / 1000))
            } else {
                val dir = File(context.getExternalFilesDir(Environment.DIRECTORY_PICTURES), "TCGDeckTracker")
                if (!dir.exists()) dir.mkdirs()
                val file = File(dir, fileName)
                FileOutputStream(file).use { out ->
                    bitmap.compress(Bitmap.CompressFormat.PNG, 100, out)
                }
                Result.success(LocalDecklistFile(file.hashCode().toLong(), fileName, Uri.fromFile(file), file.lastModified() / 1000))
            }
        } catch (e: Exception) {
            Result.failure(Exception("Gagal mengekspor PNG: ${e.localizedMessage}"))
        }
    }

    fun getSavedDecklists(query: String = ""): List<LocalDecklistFile> {
        val resultList = mutableListOf<LocalDecklistFile>()
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            val collection = MediaStore.Images.Media.EXTERNAL_CONTENT_URI
            val projection = arrayOf(
                MediaStore.Images.Media._ID,
                MediaStore.Images.Media.DISPLAY_NAME,
                MediaStore.Images.Media.DATE_MODIFIED
            )
            val selection = "${MediaStore.Images.Media.RELATIVE_PATH} LIKE ?"
            val selectionArgs = arrayOf("%TCGDeckTracker%")
            val sortOrder = "${MediaStore.Images.Media.DATE_MODIFIED} DESC"

            context.contentResolver.query(collection, projection, selection, selectionArgs, sortOrder)?.use { cursor ->
                val idCol = cursor.getColumnIndexOrThrow(MediaStore.Images.Media._ID)
                val nameCol = cursor.getColumnIndexOrThrow(MediaStore.Images.Media.DISPLAY_NAME)
                val dateCol = cursor.getColumnIndexOrThrow(MediaStore.Images.Media.DATE_MODIFIED)

                while (cursor.moveToNext()) {
                    val id = cursor.getLong(idCol)
                    val name = cursor.getString(nameCol) ?: "decklist.png"
                    val date = cursor.getLong(dateCol)
                    if (query.isBlank() || name.contains(query.trim(), ignoreCase = true)) {
                        val contentUri = ContentUris.withAppendedId(collection, id)
                        resultList.add(LocalDecklistFile(id, name, contentUri, date))
                    }
                }
            }
        } else {
            val dir = File(context.getExternalFilesDir(Environment.DIRECTORY_PICTURES), "TCGDeckTracker")
            dir.listFiles()?.sortedByDescending { it.lastModified() }?.forEach { file ->
                if (query.isBlank() || file.name.contains(query.trim(), ignoreCase = true)) {
                    resultList.add(
                        LocalDecklistFile(file.hashCode().toLong(), file.name, Uri.fromFile(file), file.lastModified() / 1000)
                    )
                }
            }
        }
        return resultList
    }

    fun renameDecklist(item: LocalDecklistFile, newNameInput: String): Result<Unit> {
        val cleanName = newNameInput.trim().replace(Regex("[^A-Za-z0-9_.-]"), "_")
        if (cleanName.isEmpty()) return Result.failure(Exception("Nama berkas tidak boleh kosong"))
        val finalName = if (cleanName.endsWith(".png", ignoreCase = true)) cleanName else "$cleanName.png"

        return try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                val values = ContentValues().apply {
                    put(MediaStore.Images.Media.DISPLAY_NAME, finalName)
                }
                val updated = context.contentResolver.update(item.uri, values, null, null)
                if (updated > 0) Result.success(Unit)
                else Result.failure(Exception("Gagal mengubah nama berkas lokal"))
            } else {
                val oldFile = File(item.uri.path ?: "")
                val newFile = File(oldFile.parentFile, finalName)
                if (oldFile.renameTo(newFile)) Result.success(Unit)
                else Result.failure(Exception("Gagal mengubah nama berkas"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    fun deleteDecklist(item: LocalDecklistFile): Result<Unit> {
        return try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                val deleted = context.contentResolver.delete(item.uri, null, null)
                if (deleted > 0) Result.success(Unit)
                else Result.failure(Exception("Gagal menghapus berkas lokal"))
            } else {
                val file = File(item.uri.path ?: "")
                if (file.delete()) Result.success(Unit)
                else Result.failure(Exception("Gagal menghapus berkas"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    private fun renderDeckBitmap(deck: DeckDto, trainerName: String): Bitmap {
        val width = 1080
        val rowHeight = 68
        val headerHeight = 290
        val footerHeight = 110
        val grouped = deck.cardsComposition.groupBy { it.supertype }
        val totalRows = deck.cardsComposition.size + (grouped.keys.size * 2)
        val height = (headerHeight + (totalRows * rowHeight) + footerHeight).coerceAtLeast(720)

        val bitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)
        canvas.drawColor(Color.parseColor("#111827"))

        val headerBg = Paint().apply { color = Color.parseColor("#1E3A8A") }
        canvas.drawRect(0f, 0f, width.toFloat(), 240f, headerBg)

        val titlePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.WHITE
            textSize = 52f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        }
        val subPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#DBEAFE")
            textSize = 32f
        }
        val sectionPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#60A5FA")
            textSize = 36f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        }
        val itemPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#F3F4F6")
            textSize = 32f
        }

        canvas.drawText(deck.deckName, 56f, 95f, titlePaint)
        canvas.drawText("Format: ${deck.format}  |  Total: ${deck.totalCards}/60 Kartu", 56f, 155f, subPaint)
        canvas.drawText("Trainer: $trainerName", 56f, 205f, subPaint)

        var y = 310f
        listOf("Pokémon", "Trainer", "Energy").forEach { category ->
            val cardsInCat = grouped[category].orEmpty()
            if (cardsInCat.isNotEmpty()) {
                val catTotal = cardsInCat.sumOf { it.quantity }
                canvas.drawText("$category ($catTotal)", 56f, y, sectionPaint)
                y += 56f
                cardsInCat.forEach { card ->
                    canvas.drawText("${card.quantity}x  ${card.name}  [${card.cardCode}]", 72f, y, itemPaint)
                    y += 56f
                }
                y += 24f
            }
        }

        val footerPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#9CA3AF")
            textSize = 26f
        }
        canvas.drawText("Diekspor melalui TCG DeckTracker • Pokémon TCG Tournament List", 56f, (height - 45).toFloat(), footerPaint)
        return bitmap
    }
}
