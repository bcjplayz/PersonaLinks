package com.example

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import org.junit.Assert.assertEquals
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
    assertEquals("S.Link", appName)
  }

  @Test
  fun `all 62 bundled audio assets exist in sfx directory`() {
    val context = ApplicationProvider.getApplicationContext<Context>()
    val files = context.assets.list("sfx")?.toSet() ?: emptySet()
    assertEquals(62, files.size)
    listOf(
      "bgm.mp3", "maxbgm.mp3", "rank1.mp3", "rankbetter.mp3", "rankbig.mp3",
      "card.mp3", "star.mp3", "rk.mp3", "streak.mp3", "press.mp3",
      "menuopen2.mp3", "menuclose.mp3", "switch.mp3", "back1.mp3", "home.mp3",
      "new_0.mp3", "new_21.mp3", "max_1.mp3", "max_r2.mp3", "max_21.mp3"
    ).forEach { expected ->
      assertEquals("Missing $expected", true, files.contains(expected))
    }
  }
}
