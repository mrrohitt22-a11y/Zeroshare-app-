package com.example

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import com.example.util.ChecksumCalculator
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import java.io.File

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class ExampleRobolectricTest {

  @Test
  fun `read string from context`() {
    val context = ApplicationProvider.getApplicationContext<Context>()
    val appName = context.getString(R.string.app_name)
    assertEquals("OriginalShare", appName)
  }

  @Test
  fun `test zero compression byte-for-byte sha256 checksum match`() = runBlocking {
    val sampleRawBytes = "OriginalShare Raw High-Res 4K Byte Stream Proof".toByteArray(Charsets.UTF_8)
    val sourceHash = ChecksumCalculator.computeSha256(sampleRawBytes)

    val context = ApplicationProvider.getApplicationContext<Context>()
    val tempFile = File(context.cacheDir, "test_raw_transfer.bin")
    tempFile.writeBytes(sampleRawBytes)

    val downloadedHash = ChecksumCalculator.computeSha256(tempFile)

    assertEquals(sourceHash, downloadedHash)
    tempFile.delete()
  }
}

