package com.example.data

import android.util.Log
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import java.util.regex.Pattern

object DriveScraper {
    private val client = OkHttpClient.Builder().build()

    suspend fun fetchImagesFromFolder(folderUrl: String): List<String> = withContext(Dispatchers.IO) {
        return@withContext try {
            val cleanUrl = folderUrl.trim()
            val request = Request.Builder()
                .url(cleanUrl)
                .header("User-Agent", "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/91.0.4472.124 Safari/537.36")
                .build()

            client.newCall(request).execute().use { response ->
                val html = response.body?.string() ?: ""
                Log.d("DriveScraper", "Fetched HTML of length ${html.length}")

                val ids = mutableSetOf<String>()

                // Primary Regex Pattern: Matches ["ID", "Name", "image/..."]
                // Typically Google Drive folder JSON matches `["ID", "Name", "image/..."]`
                val regex = """\["([a-zA-Z0-9_-]{28,45})",\s*"([^"]+)",\s*"(image/[^"]+)""""
                val pattern = Pattern.compile(regex)
                val matcher = pattern.matcher(html)

                while (matcher.find()) {
                    val fileId = matcher.group(1)
                    val fileName = matcher.group(2)
                    val mimeType = matcher.group(3)
                    Log.d("DriveScraper", "Found file match: id=$fileId, name=$fileName, mime=$mimeType")
                    if (fileId != null) {
                        ids.add(fileId)
                    }
                }

                // Secondary Regex Pattern: Matches `["ID"` followed shortly by a filename and mime-type or image tag
                if (ids.isEmpty()) {
                    Log.d("DriveScraper", "Primary match empty, trying secondary match...")
                    val secondaryRegex = """\["([a-zA-Z0-9_-]{28,45})"\s*,\s*"([^"]+)"\s*,\s*"[^"]+""""
                    val secondaryPattern = Pattern.compile(secondaryRegex)
                    val secondaryMatcher = secondaryPattern.matcher(html)
                    while (secondaryMatcher.find()) {
                        val fileId = secondaryMatcher.group(1)
                        if (fileId != null) {
                            ids.add(fileId)
                        }
                    }
                }

                // Fallback Pattern: Extract potential 33-character alphanumeric keys representing file ids
                if (ids.isEmpty()) {
                    Log.d("DriveScraper", "Secondary match empty, extracting generic file ID candidates...")
                    val broadRegex = """[a-zA-Z0-9_-]{33}"""
                    val broadPattern = Pattern.compile(broadRegex)
                    val broadMatcher = broadPattern.matcher(html)
                    
                    val folderId = if (cleanUrl.contains("/folders/")) {
                        cleanUrl.substringAfter("/folders/").substringBefore("?").trim()
                    } else ""
                    
                    while (broadMatcher.find()) {
                        val candidate = broadMatcher.group()
                        // Ensure it's not the folder ID itself or standard HTML tokens
                        if (candidate != folderId && 
                            candidate != "viewport" && 
                            candidate != "text/html" &&
                            !candidate.contains("Google") &&
                            !candidate.contains("drive")
                        ) {
                            ids.add(candidate)
                        }
                    }
                }

                Log.d("DriveScraper", "Extracted ${ids.size} unique image IDs")
                ids.map { "https://drive.google.com/uc?export=view&id=$it" }
            }
        } catch (e: Exception) {
            Log.e("DriveScraper", "Error fetching/scraping Google Drive folder", e)
            emptyList()
        }
    }
}
