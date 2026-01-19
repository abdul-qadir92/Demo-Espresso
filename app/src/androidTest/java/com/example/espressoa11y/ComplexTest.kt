package com.example.espressoa11y

import android.content.Context
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import org.junit.Assert.assertTrue
import org.junit.Assert.assertFalse
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class ComplexTest {

    private lateinit var instrumentationContext: Context

    @Before
    fun setup() {
        instrumentationContext = InstrumentationRegistry.getInstrumentation().targetContext
    }

    @Test
    fun testWithMultipleInlineFunctions() {
        // Pattern 1: Multiple listOf() inline function calls
        val content = """
            <html>
            <body>Test Content</body>
            </html>
        """.trimIndent()

        val cssList = listOf("translation_alert.css")
        val jsList = listOf("script1.js", "script2.js")
        val classList = listOf("dark-mode", "mobile-view")

        // Pattern 2: Complex context access with Elvis operator and property chains
        instrumentationContext.resources?.configuration?.uiMode = 16

        // Pattern 3: Method call with multiple inline function parameters
        val result = processContent(
            context = instrumentationContext,
            content = content,
            cssList = cssList,
            jsList = listOf(),      // inline function as parameter
            classList = listOf()    // inline function as parameter
        )

        // Pattern 4: More inline functions in assertions
        assertTrue(result.contains("Test Content"))
        assertFalse(listOf("error", "fail").any { result.contains(it) })
    }

    @Test
    fun testWithNestedInlineCalls() {
        // Pattern 5: Nested inline function calls
        val items = listOf(
            listOf("item1", "item2"),
            listOf("item3", "item4"),
            listOf()  // empty list
        ).flatten()

        // Pattern 6: Context property access chain
        val resources = instrumentationContext.resources
        val config = resources?.configuration
        config?.let {
            it.uiMode = 32
        }

        // Pattern 7: Multiple inline operations
        val filtered = items
            .filter { it.isNotEmpty() }
            .map { it.toUpperCase(java.util.Locale.ROOT) }
            .also { list ->
                assertTrue(list.isNotEmpty())
            }

        assertTrue(filtered.size >= 0)
    }

    @Test
    fun testContextAccessPatterns() {
        // Pattern 8: Complex nullable chaining similar to failing test
        val uiMode = instrumentationContext.resources?.configuration?.uiMode ?: 0
        
        // Pattern 9: Multiple context accesses with inline functions
        val assets = listOf("asset1.css", "asset2.js")
        assets.forEach { asset ->
            val path = instrumentationContext.filesDir?.absolutePath
            assertTrue(path != null || asset.isNotEmpty())
        }

        // Pattern 10: Inline function with context parameter
        val processed = assets.map { asset ->
            instrumentationContext.resources?.let { res ->
                "${res.configuration.locale.language}_$asset"
            } ?: asset
        }

        assertFalse(processed.isEmpty())
    }

    private fun processContent(
        context: Context,
        content: String,
        cssList: List<String>,
        jsList: List<String>?,
        classList: List<String>?
    ): String {
        val css = cssList.joinToString(",")
        val js = jsList?.joinToString(",") ?: ""
        val classes = classList?.joinToString(" ") ?: ""
        
        return """
            $content
            CSS: $css
            JS: $js
            Classes: $classes
            Locale: ${context.resources.configuration.locale.language}
        """.trimIndent()
    }
}
