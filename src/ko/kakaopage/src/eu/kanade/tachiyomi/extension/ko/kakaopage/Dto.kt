package eu.kanade.tachiyomi.extension.ko.kakaopage

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
class SearchFilterResponse(
    @SerialName("result") val result: SearchFilterResult,
)

@Serializable
class SearchFilterResult(
    @SerialName("total_count") val totalCount: Int,
    @SerialName("is_end") val isEnd: Boolean,
    @SerialName("list") val list: List<SearchSeriesItem>,
)

@Serializable
class SearchSeriesItem(
    @SerialName("series_id") val seriesId: Long,
    @SerialName("title") val title: String,
    @SerialName("thumbnail") val thumbnail: String,
    @SerialName("category") val category: String,
    @SerialName("authors") val authors: String?,
    @SerialName("age_grade") val ageGrade: Int,
    @SerialName("is_waitfree") val isWaitfree: Boolean,
    @SerialName("free_slide_count") val freeSlideCount: Int,
    @SerialName("state") val state: String?,
)

@Serializable
class ContentOverviewResponse(
    @SerialName("result") val result: ContentOverviewResult,
)

@Serializable
class ContentOverviewResult(
    @SerialName("content") val content: ContentOverview?,
)

@Serializable
class ContentOverview(
    @SerialName("series_id") val seriesId: Long,
    @SerialName("title") val title: String,
    @SerialName("thumbnail") val thumbnail: String?,
    @SerialName("description") val description: String?,
    @SerialName("authors") val authors: String?,
    @SerialName("category") val category: String?,
    @SerialName("sub_category") val subCategory: String?,
    @SerialName("age_grade") val ageGrade: Int,
    @SerialName("state") val state: String?,
    @SerialName("is_waitfree") val isWaitfree: Boolean,
    @SerialName("free_slide_count") val freeSlideCount: Int,
    @SerialName("business_model") val businessModel: String?,
    @SerialName("preview") val preview: Preview?,
)

@Serializable
class Preview(
    @SerialName("item") val item: PreviewItem?,
    @SerialName("next_item") val nextItem: PreviewItem?,
)

@Serializable
class PreviewItem(
    @SerialName("product_id") val productId: Long,
    @SerialName("title") val title: String?,
    @SerialName("is_free") val isFree: Boolean,
    @SerialName("order_value") val orderValue: Int?,
)

@Serializable
class ContentProductListResponse(
    @SerialName("result") val result: ContentProductListResult,
)

@Serializable
class ContentProductListResult(
    @SerialName("series_item") val seriesItem: SeriesItem?,
    @SerialName("total_count") val totalCount: Int,
    @SerialName("has_next") val hasNext: Boolean,
    @SerialName("list") val list: List<ProductListItem>,
)

@Serializable
class SeriesItem(
    @SerialName("series_id") val seriesId: Long,
    @SerialName("title") val title: String?,
    @SerialName("thumbnail") val thumbnail: String?,
    @SerialName("description") val description: String?,
    @SerialName("authors") val authors: String?,
    @SerialName("category") val category: String?,
    @SerialName("sub_category") val subCategory: String?,
    @SerialName("age_grade") val ageGrade: Int,
    @SerialName("state") val state: String?,
    @SerialName("is_waitfree") val isWaitfree: Boolean,
    @SerialName("free_slide_count") val freeSlideCount: Int,
    @SerialName("waitfree_block_count") val waitfreeBlockCount: Int,
    @SerialName("waitfree_period_by_minute") val waitfreePeriodByMinute: Int?,
    @SerialName("sale_method") val saleMethod: String?,
    @SerialName("on_sale_count") val onSaleCount: Int?,
    @SerialName("first_product_id") val firstProductId: Long?,
    @SerialName("per_price_type") val perPriceType: String?,
    @SerialName("talk_viewer_type") val talkViewerType: String?,
)

@Serializable
class ProductListItem(
    @SerialName("cursor_index") val cursorIndex: Int,
    @SerialName("item") val item: ProductItem,
)

@Serializable
class ProductItem(
    @SerialName("product_id") val productId: Long,
    @SerialName("title") val title: String?,
    @SerialName("thumbnail") val thumbnail: String?,
    @SerialName("is_free") val isFree: Boolean,
    @SerialName("state") val state: String?,
    @SerialName("slide_type") val slideType: String?,
    @SerialName("last_release_dt") val lastReleaseDt: String?,
    @SerialName("size") val size: Double?,
    @SerialName("page_count") val pageCount: Int?,
    @SerialName("order_value") val orderValue: Int?,
    @SerialName("waitfree_blocked") val waitfreeBlocked: Boolean?,
)

@Serializable
class ViewerDataResponse(
    @SerialName("item") val item: ViewerItem?,
    @SerialName("series_item") val seriesItem: SeriesItem?,
    @SerialName("next_item") val nextItem: NextItem?,
    @SerialName("viewer_data") val viewerData: ViewerData?,
)

@Serializable
class ViewerItem(
    @SerialName("product_id") val productId: Long,
    @SerialName("title") val title: String?,
    @SerialName("is_free") val isFree: Boolean,
    @SerialName("page_count") val pageCount: Int?,
)

@Serializable
class NextItem(
    @SerialName("product_id") val productId: Long,
    @SerialName("title") val title: String?,
    @SerialName("is_free") val isFree: Boolean,
)

@Serializable
class ViewerData(
    @SerialName("imageDownloadData") val imageDownloadData: ImageDownloadData?,
)

@Serializable
class ImageDownloadData(
    @SerialName("files") val files: List<ImageFile>,
)

@Serializable
class ImageFile(
    @SerialName("no") val no: Int,
    @SerialName("secureUrl") val secureUrl: String,
    @SerialName("width") val width: Int,
    @SerialName("height") val height: Int,
)
