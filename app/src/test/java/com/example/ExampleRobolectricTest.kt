package com.example

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import com.example.ui.ProtectedAsset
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
    assertEquals("CreatorMind AI", appName)
  }

  @Test
  fun `verify protected asset metadata and hashing structure`() {
    val timestamp = System.currentTimeMillis()
    val asset = ProtectedAsset(
      id = "CMS-TEST-99",
      title = "Viral Gaming Hack",
      timestamp = timestamp,
      watermarkText = "© 2026 EliteCreator",
      hash = "abcdef1234567890",
      imageType = "preset_gaming"
    )

    assertEquals("CMS-TEST-99", asset.id)
    assertEquals("Viral Gaming Hack", asset.title)
    assertEquals(timestamp, asset.timestamp)
    assertEquals("© 2026 EliteCreator", asset.watermarkText)
    assertEquals("abcdef1234567890", asset.hash)
    assertEquals("preset_gaming", asset.imageType)
    assertTrue(asset.imagePresetRes == null)
    assertTrue(asset.imageUri == null)
  }

  @Test
  fun `verify custom intro idea serialization and fields`() {
    val idea = com.example.data.Idea(
      title = "My Epic Minecraft Intro",
      platform = "YouTube",
      concept = "A fast paced survival intro",
      niche = "Gaming",
      hooksJson = "[\"Hook 1: I survived...\",\"Hook 2: Can I beat...\"]",
      scriptText = "Welcome to my 100 days intro script!",
      isDraft = false
    )

    assertEquals("My Epic Minecraft Intro", idea.title)
    assertEquals("YouTube", idea.platform)
    assertEquals("A fast paced survival intro", idea.concept)
    assertEquals("Gaming", idea.niche)
    assertEquals("[\"Hook 1: I survived...\",\"Hook 2: Can I beat...\"]", idea.hooksJson)
    assertEquals("Welcome to my 100 days intro script!", idea.scriptText)
    org.junit.Assert.assertFalse(idea.isDraft)
  }

  @Test
  fun `verify media asset creation and data model fields`() {
    val asset = com.example.data.MediaAsset(
      title = "My Custom 3s Gaming Intro",
      category = "Intro Clip",
      fileType = "MP4",
      fileSize = "5.5 MB",
      notes = "Epic cyberpunk particle intro with bass drop",
      duration = "0:03",
      mockUri = "custom_path_ref",
      folder = "Intros"
    )

    assertEquals("My Custom 3s Gaming Intro", asset.title)
    assertEquals("Intro Clip", asset.category)
    assertEquals("MP4", asset.fileType)
    assertEquals("5.5 MB", asset.fileSize)
    assertEquals("Epic cyberpunk particle intro with bass drop", asset.notes)
    assertEquals("0:03", asset.duration)
    assertEquals("custom_path_ref", asset.mockUri)
    assertEquals("Intros", asset.folder)
  }
}
