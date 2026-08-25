package com.offpolice.didi

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import com.offpolice.didi.adblock.AdBlockEngine
import com.offpolice.didi.model.SearchEngine
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class ExampleRobolectricTest {

  @Test
  fun `read string from context`() {
    val context = ApplicationProvider.getApplicationContext<Context>()
    val appName = context.getString(R.string.app_name)
    assertEquals("DiDi", appName)
  }

  @Test
  fun `adblocker correctly detects ad domains`() {
    assertTrue(AdBlockEngine.isAd("https://googleads.g.doubleclick.net/pagead/ads?client=ca-pub-123"))
    assertTrue(AdBlockEngine.isAd("https://an.yandex.ru/count/abc123"))
    assertTrue(AdBlockEngine.isAd("https://criteo.com/delivery/ajs.php"))
  }

  @Test
  fun `search engines build valid query urls`() {
    val query = "kotlin compose"
    val googleUrl = SearchEngine.GOOGLE.buildSearchUrl(query)
    assertTrue(googleUrl.contains("google.com/search?q=kotlin+compose") || googleUrl.contains("kotlin%20compose"))

    val didipicUrl = SearchEngine.DIDIPIC.buildSearchUrl(query)
    assertTrue(didipicUrl.startsWith("https://tgmediahub.ai.studio/?q="))
  }

  @Test
  fun `download folder path is DiDi download`() {
    val dir = com.offpolice.didi.util.DownloadHelper.getDownloadDir()
    assertTrue(dir.path.endsWith("DiDi/download") || dir.path.contains("DiDi/download"))
  }
}
