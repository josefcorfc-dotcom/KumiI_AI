package com.example.kumiengine.data

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.io.BufferedReader
import java.io.InputStreamReader
import java.net.HttpURLConnection
import java.net.URL

data class GithubRepoStats(
    val stars: Int? = null,
    val forks: Int? = null,
    val latestCommitDate: String? = null,
    val latestCommitSha: String? = null,
    val isLoading: Boolean = true,
    val error: String? = null
)

class GithubRepository(
    val repoOwner: String = "aleph-sigma",
    val repoName: String = "Kumi-engine"
) {
    val repoUrl: String = "https://github.com/$repoOwner/$repoName"

    suspend fun fetchStats(): Result<GithubRepoStats> = withContext(Dispatchers.IO) {
        try {
            val repoJsonText = httpGet("https://api.github.com/repos/$repoOwner/$repoName")
            val repoJson = JSONObject(repoJsonText)

            val stars = if (repoJson.has("stargazers_count")) repoJson.optInt("stargazers_count", 0) else 0
            val forks = if (repoJson.has("forks_count")) repoJson.optInt("forks_count", 0) else 0
            var commitDate: String? = repoJson.optString("pushed_at").takeIf { it.isNotBlank() }
                ?: repoJson.optString("updated_at").takeIf { it.isNotBlank() }
            var commitSha: String? = null

            try {
                val commitsText = httpGet("https://api.github.com/repos/$repoOwner/$repoName/commits?per_page=1")
                val commitsArray = JSONArray(commitsText)
                if (commitsArray.length() > 0) {
                    val latest = commitsArray.getJSONObject(0)
                    val commitObj = latest.optJSONObject("commit")
                    val committerDate = commitObj?.optJSONObject("committer")?.optString("date")
                    val authorDate = commitObj?.optJSONObject("author")?.optString("date")
                    commitDate = committerDate?.takeIf { it.isNotBlank() }
                        ?: authorDate?.takeIf { it.isNotBlank() }
                        ?: commitDate
                    commitSha = latest.optString("sha").takeIf { it.length >= 7 }?.substring(0, 7)
                }
            } catch (_: Exception) {
                // Keep pushed_at / updated_at if the commits endpoint fails or is rate-limited.
            }

            Result.success(
                GithubRepoStats(
                    stars = stars,
                    forks = forks,
                    latestCommitDate = commitDate,
                    latestCommitSha = commitSha,
                    isLoading = false,
                    error = null
                )
            )
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    private fun httpGet(urlString: String): String {
        val connection = (URL(urlString).openConnection() as HttpURLConnection).apply {
            requestMethod = "GET"
            connectTimeout = 8000
            readTimeout = 8000
            setRequestProperty("Accept", "application/vnd.github.v3+json")
            setRequestProperty("User-Agent", "KumiEngineAndroid/1.0")
        }
        return try {
            val code = connection.responseCode
            val stream = if (code in 200..299) connection.inputStream else connection.errorStream
            val body = stream?.let { BufferedReader(InputStreamReader(it)).use(BufferedReader::readText) }.orEmpty()
            if (code !in 200..299) {
                throw IllegalStateException("HTTP $code ${connection.responseMessage.orEmpty()}".trim())
            }
            body
        } finally {
            connection.disconnect()
        }
    }
}
