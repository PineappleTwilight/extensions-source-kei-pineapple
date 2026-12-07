package eu.kanade.tachiyomi.extension.ko.kakaopage

import eu.kanade.tachiyomi.source.model.FilterList
import keiyoushi.annotation.Source
import keiyoushi.network.Fetch
import keiyoushi.network.get
import keiyoushi.source.KeiSource
import keiyoushi.source.model.MangasPage
import keiyoushi.source.model.Page
import keiyoushi.source.model.SChapter
import keiyoushi.source.model.SManga
import keiyoushi.source.model.SMangaUpdate
import keiyoushi.utils.parseAs
import keiyoushi.utils.stringOrNull
import keiyoushi.utils.tryParse
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.put
import okhttp3.Headers
import okhttp3.HttpUrl
import kotlin.time.Instant

@Source
abstract class Kakaopage : KeiSource() {

    private val apiBase = "https://bff-page.kakao.com/api/gateway"

    private val apiHeaders: Headers
        get() = headers.newBuilder()
            .set("Origin", "https://page.kakao.com")
            .build()

    override suspend fun getPopularMangaList(page: Int): MangasPage = searchMangaList(page - 1, sortType = "POPULAR")

    override suspend fun getLatestMangaList(page: Int): MangasPage = searchMangaList(page - 1, sortType = "UPDATE")

    override suspend fun getSearchMangaList(
        page: Int,
        query: String,
        filters: FilterList,
    ): MangasPage = searchMangaList(page - 1, query = query, sortType = "POPULAR")

    private suspend fun searchMangaList(
        page: Int,
        query: String = "",
        sortType: String = "POPULAR",
    ): MangasPage {
        val apiUrl = "$apiBase/api/v1/search/filter" +
            "?filter_list=&page=$page&size=25" +
            (if (query.isNotBlank()) "&query=$query" else "") +
            "&sort_type=$sortType"

        val response = client.get(apiUrl, apiHeaders, Fetch.XHR).parseAs<SearchFilterResponse>()
        return MangasPage(
            response.result.list.map { item ->
                SManga.create().apply {
                    url = item.seriesId.toString()
                    title = item.title
                    thumbnailUrl = item.thumbnail
                }
            },
            !response.result.isEnd,
        )
    }

    override suspend fun getMangaByUrl(url: HttpUrl): SManga? {
        val seriesId = url.pathSegments.lastOrNull()?.toLongOrNull() ?: return null
        return getMangaDetails(seriesId)?.apply {
            setUrlWithoutDomain(url.toString())
        }
    }

    override suspend fun getMangaUpdate(
        manga: SManga,
        chapters: List<SChapter>,
        fetchDetails: Boolean,
        fetchChapters: Boolean,
    ): SMangaUpdate {
        val seriesId = manga.url.toLongOrNull() ?: return SMangaUpdate(manga, chapters)

        var updatedManga = manga
        if (fetchDetails) {
            updatedManga = getMangaDetails(seriesId) ?: manga
        }

        var updatedChapters = chapters
        if (fetchChapters) {
            updatedChapters = getChapterList(seriesId)
        }

        return SMangaUpdate(updatedManga.apply { url = manga.url }, updatedChapters)
    }

    override suspend fun getPageList(chapter: SChapter): List<Page> {
        val seriesId = chapter.memo["series_id"]?.stringOrNull?.toLongOrNull()
            ?: return emptyList()
        val productId = chapter.url.toLongOrNull() ?: return emptyList()

        val response = client.get(
            "$apiBase/api/v1/viewer/data?series_id=$seriesId&product_id=$productId",
            apiHeaders,
            Fetch.XHR,
        ).parseAs<ViewerDataResponse>()

        return response.viewerData?.imageDownloadData?.files?.mapIndexed { index, file ->
            Page(index, imageUrl = file.secureUrl)
        } ?: emptyList()
    }

    private suspend fun getMangaDetails(seriesId: Long): SManga? {
        val response = client.get(
            "$apiBase/api/v1/content/overview?series_id=$seriesId",
            apiHeaders,
            Fetch.XHR,
        ).parseAs<ContentOverviewResponse>()

        val content = response.result.content ?: return null

        return SManga.create().apply {
            url = content.seriesId.toString()
            title = content.title
            thumbnailUrl = content.thumbnail
            genre = buildList {
                content.category?.let { add(it) }
                content.subCategory?.let { add(it) }
            }.joinToString(", ")
            description = content.description
            status = when (content.state) {
                "ST61" -> SManga.Status.ONGOING
                else -> SManga.Status.UNKNOWN
            }
            author = content.authors
            memo = buildJsonObject {
                put("series_id", content.seriesId)
            }
        }
    }

    private suspend fun getChapterList(seriesId: Long): List<SChapter> {
        val response = client.get(
            "$apiBase/api/v2/content/product/list?series_id=$seriesId",
            apiHeaders,
            Fetch.XHR,
        ).parseAs<ContentProductListResponse>()

        return response.result.list.map { listItem ->
            val item = listItem.item
            SChapter.create().apply {
                url = item.productId.toString()
                name = item.title ?: "Chapter ${listItem.cursorIndex}"
                dateUpload = item.lastReleaseDt?.let {
                    Instant.tryParse(it)
                } ?: 0L
                memo = buildJsonObject {
                    put("series_id", seriesId)
                }
            }
        }
    }

    override fun getMangaUrl(manga: SManga): String = "$baseUrl/content/${manga.url}"

    override fun getChapterUrl(chapter: SChapter): String {
        val seriesId = chapter.memo["series_id"]?.stringOrNull ?: "0"
        return "$baseUrl/content/$seriesId/viewer/${chapter.url}"
    }
}
