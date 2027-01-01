package com.gas.questify.repositori

import android.content.Context
import android.net.Uri
import android.provider.OpenableColumns
import com.gas.questify.apiservice.ServiceApiQuestify
import com.gas.questify.modeldata.DataModul
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.withContext
import kotlinx.serialization.json.Json
import okhttp3.MediaType.Companion.toMediaTypeOrNull
import okhttp3.MultipartBody
import okhttp3.RequestBody.Companion.asRequestBody
import okhttp3.RequestBody.Companion.toRequestBody
import retrofit2.HttpException
import java.io.File
import java.io.FileOutputStream
import java.io.IOException

interface RepositoryModul {
    suspend fun getAllModuls(search: String? = null, nidn: String? = null): List<DataModul>
    suspend fun getModulById(id: Int): DataModul
    suspend fun createModul(judulModul: String, deskripsi: String, fileUri: Uri): DataModul
    suspend fun updateModul(id: Int, judulModul: String?, deskripsi: String?, fileUri: Uri?): DataModul
    suspend fun deleteModul(id: Int): String

    // Local File Storage (context.filesDir/modul/)
    suspend fun downloadModulToLocal(modul: DataModul): File
    fun getLocalModulFile(modul: DataModul): File?
    fun isModulDownloaded(modul: DataModul): Boolean
    fun deleteLocalModulFile(idModul: Int)

    // Temporary Preview Storage (context.cacheDir/modul_preview/)
    suspend fun downloadModulForPreview(modul: DataModul): File
    fun deletePreviewModulFile(idModul: Int)
}

class JaringanRepositoryModul(
    private val serviceApi: ServiceApiQuestify,
    private val context: Context,
    private val json: Json
) : RepositoryModul {

    private val maxPdfSizeBytes = 10L * 1024L * 1024L // 10 MB sesuai backend

    private val modulDir: File
        get() = File(context.filesDir, "modul").apply { if (!exists()) mkdirs() }

    private val previewDir: File
        get() = File(context.cacheDir, "modul_preview").apply { if (!exists()) mkdirs() }

    private fun buildPreviewFile(modul: DataModul): File =
        File(previewDir, "preview_${modul.idModul}_${sanitizeFileName(modul.namaFile)}")

    private fun sanitizeFileName(rawName: String): String {
        val base = rawName.replace(Regex("[^a-zA-Z0-9._-]"), "_")
        return if (base.lowercase().endsWith(".pdf")) base else "$base.pdf"
    }

    private fun buildTargetFile(modul: DataModul): File =
        File(modulDir, "modul_${modul.idModul}_${sanitizeFileName(modul.namaFile)}")

    override suspend fun getAllModuls(search: String?, nidn: String?): List<DataModul> =
        safeApiCall(json) {
            val cleanSearch = search?.trim()?.takeIf { it.isNotEmpty() }
            val cleanNidn = nidn?.trim()?.takeIf { it.isNotEmpty() }
            serviceApi.getAllModuls(search = cleanSearch, nidn = cleanNidn).data
        }

    override suspend fun getModulById(id: Int): DataModul = safeApiCall(json) {
        val response = serviceApi.getModulById(id)
        response.data ?: throw Exception("Modul pembelajaran tidak ditemukan.")
    }

    override suspend fun createModul(
        judulModul: String,
        deskripsi: String,
        fileUri: Uri
    ): DataModul = withContext(Dispatchers.IO) {
        safeApiCall(json) {
            val tempFile = copyUriToTempPdf(fileUri)
            try {
                val filePart = MultipartBody.Part.createFormData(
                    name = "file",
                    filename = tempFile.first,
                    body = tempFile.second.asRequestBody("application/pdf".toMediaTypeOrNull())
                )
                val judulBody = judulModul.trim().toRequestBody("text/plain".toMediaTypeOrNull())
                val deskripsiBody = deskripsi.trim().toRequestBody("text/plain".toMediaTypeOrNull())

                val response = serviceApi.createModul(judulBody, deskripsiBody, filePart)
                response.data ?: throw Exception(response.message.ifBlank { "Gagal mengunggah modul." })
            } finally {
                tempFile.second.delete()
            }
        }
    }

    override suspend fun updateModul(
        id: Int,
        judulModul: String?,
        deskripsi: String?,
        fileUri: Uri?
    ): DataModul = withContext(Dispatchers.IO) {
        safeApiCall(json) {
            val tempFile = fileUri?.let { copyUriToTempPdf(it) }
            try {
                val filePart = tempFile?.let {
                    MultipartBody.Part.createFormData(
                        name = "file",
                        filename = it.first,
                        body = it.second.asRequestBody("application/pdf".toMediaTypeOrNull())
                    )
                }
                val judulBody = judulModul?.trim()?.takeIf { it.isNotEmpty() }
                    ?.toRequestBody("text/plain".toMediaTypeOrNull())
                val deskripsiBody = deskripsi?.trim()?.takeIf { it.isNotEmpty() }
                    ?.toRequestBody("text/plain".toMediaTypeOrNull())

                val response = serviceApi.updateModul(id, judulBody, deskripsiBody, filePart)
                val updated = response.data ?: throw Exception(response.message.ifBlank { "Gagal memperbarui modul." })

                // Hapus file lokal lama bila file PDF diganti baru
                if (fileUri != null) {
                    deleteLocalModulFile(id)
                    deletePreviewModulFile(id)
                }
                updated
            } finally {
                tempFile?.second?.delete()
            }
        }
    }

    override suspend fun deleteModul(id: Int): String = safeApiCall(json) {
        val message = serviceApi.deleteModul(id).message
        deleteLocalModulFile(id)
        deletePreviewModulFile(id)
        message
    }

    override suspend fun downloadModulToLocal(modul: DataModul): File = downloadPdfToFile(
        modul = modul,
        targetDir = modulDir,
        targetFile = buildTargetFile(modul),
        filePrefix = "modul_${modul.idModul}_",
        incompleteMessage = "Unduhan berkas PDF tidak lengkap. Silakan ulangi kembali."
    )

    override fun getLocalModulFile(modul: DataModul): File? {
        val file = buildTargetFile(modul)
        val isValid = file.exists() && file.length() > 0L
        return if (isValid) file else null
    }

    override fun isModulDownloaded(modul: DataModul): Boolean =
        getLocalModulFile(modul) != null

    override fun deleteLocalModulFile(idModul: Int) {
        modulDir.listFiles { file ->
            file.name.startsWith("modul_${idModul}_")
        }?.forEach { it.delete() }
    }

    override suspend fun downloadModulForPreview(modul: DataModul): File = downloadPdfToFile(
        modul = modul,
        targetDir = previewDir,
        targetFile = buildPreviewFile(modul),
        filePrefix = "preview_${modul.idModul}_",
        incompleteMessage = "Unduhan pratinjau PDF tidak lengkap. Silakan ulangi kembali."
    )

    override fun deletePreviewModulFile(idModul: Int) {
        val dir = File(context.cacheDir, "modul_preview")
        if (!dir.exists()) return
        dir.listFiles { file ->
            file.name.startsWith("preview_${idModul}_")
        }?.forEach { it.delete() }
    }

    /**
     * Helper terpusat untuk mengunduh PDF ke file sementara, memvalidasi kelengkapan
     * berdasarkan Content-Length, dan memindahkannya secara aman ke file tujuan.
     */
    private suspend fun downloadPdfToFile(
        modul: DataModul,
        targetDir: File,
        targetFile: File,
        filePrefix: String,
        incompleteMessage: String
    ): File = withContext(Dispatchers.IO) {
        safeApiCall(json) {
            val tempFile = File(targetDir, "${targetFile.name}.tmp")
            var movedToTarget = false
            try {
                val response = serviceApi.downloadModulPdf(modul.idModul)
                if (!response.isSuccessful) {
                    throw HttpException(response)
                }
                val body = response.body() ?: throw IOException("Berkas modul kosong dari server.")

                val expectedLength = body.contentLength()
                var totalBytesWritten = 0L

                body.use { responseBody ->
                    responseBody.byteStream().use { input ->
                        FileOutputStream(tempFile).use { output ->
                            val buffer = ByteArray(DEFAULT_BUFFER_SIZE)
                            var read: Int
                            while (input.read(buffer).also { read = it } != -1) {
                                currentCoroutineContext().ensureActive()
                                output.write(buffer, 0, read)
                                totalBytesWritten += read
                            }
                            output.flush()
                        }
                    }
                }

                // Validasi kelengkapan unduhan memakai Content-Length HTTP dari server
                if (totalBytesWritten <= 0L || (expectedLength > 0L && totalBytesWritten != expectedLength)) {
                    throw IOException(incompleteMessage)
                }

                if (!tempFile.renameTo(targetFile)) {
                    tempFile.copyTo(targetFile, overwrite = true)
                    tempFile.delete()
                }
                movedToTarget = true

                // Bersihkan salinan lama (mis. bila nama file di server berubah)
                targetDir.listFiles { file ->
                    file.name.startsWith(filePrefix) && file.name != targetFile.name
                }?.forEach { it.delete() }

                targetFile
            } finally {
                if (!movedToTarget && tempFile.exists()) {
                    tempFile.delete()
                }
            }
        }
    }

    private fun copyUriToTempPdf(uri: Uri): Pair<String, File> {
        val resolver = context.contentResolver
        val displayName = resolveDisplayName(uri)
        val mimeType = resolver.getType(uri)

        if (mimeType != "application/pdf" && !displayName.lowercase().endsWith(".pdf")) {
            throw IOException("Format berkas tidak valid. Hanya dokumen PDF (.pdf) yang diperbolehkan.")
        }

        val safeName = sanitizeFileName(displayName)
        val tempFile = File(context.cacheDir, "upload_${System.currentTimeMillis()}_$safeName")

        var totalBytes = 0L
        val inputStream = resolver.openInputStream(uri)
            ?: throw IOException("Tidak dapat membaca berkas PDF yang dipilih.")

        inputStream.use { input ->
            FileOutputStream(tempFile).use { output ->
                val buffer = ByteArray(DEFAULT_BUFFER_SIZE)
                var read: Int
                while (input.read(buffer).also { read = it } != -1) {
                    totalBytes += read
                    if (totalBytes > maxPdfSizeBytes) {
                        tempFile.delete()
                        throw IOException("Ukuran berkas PDF melebihi batas maksimal 10 MB.")
                    }
                    output.write(buffer, 0, read)
                }
                output.flush()
            }
        }

        if (totalBytes == 0L) {
            tempFile.delete()
            throw IOException("Berkas PDF yang dipilih kosong.")
        }

        return safeName to tempFile
    }

    private fun resolveDisplayName(uri: Uri): String {
        context.contentResolver.query(uri, arrayOf(OpenableColumns.DISPLAY_NAME), null, null, null)
            ?.use { cursor ->
                if (cursor.moveToFirst()) {
                    val idx = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME)
                    if (idx >= 0) {
                        val name = cursor.getString(idx)
                        if (!name.isNullOrBlank()) return name
                    }
                }
            }
        return "modul_${System.currentTimeMillis()}.pdf"
    }
}
