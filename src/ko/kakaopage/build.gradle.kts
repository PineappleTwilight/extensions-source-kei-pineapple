import io.github.keiyoushi.gradle.api.ContentWarning

plugins {
    alias(kei.plugins.extension)
}

keiyoushi {
    name = "KakaoPage"
    versionCode = 1
    contentWarning = ContentWarning.SAFE

    source {
        baseUrl = "https://page.kakao.com"
        lang = "ko"
    }

    deeplink {
        path("/..*")
    }
}
