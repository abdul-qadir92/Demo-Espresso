# BrowserStack SDK Bug Report: Kotlin Compiler Error with Inline Functions

## Summary
**Issue**: Kotlin compiler backend error occurs when using BrowserStack Gradle Tool (1.2.0) + Java SDK (1.50.2) with androidTest code containing complex inline function patterns.

**Error**: `java.lang.IllegalStateException: couldn't find inline method Lkotlin/collections/CollectionsKt__CollectionsKt;.listOf()Ljava/util/List;`

**Severity**: **Critical** - Blocks androidTest compilation completely

**Affected Components**: 
- `com.browserstack:gradle-tool:1.2.0`
- `com.browserstack:browserstack-java-sdk:1.50.2`

---

## Environment

### Build Configuration
- **Android Gradle Plugin (AGP)**: 8.6.1
- **Gradle**: 8.13
- **Kotlin**: 1.9.23
- **Java**: 21 (OpenJDK 21.0.9)
- **minSdk**: 28
- **targetSdk**: 35
- **compileSdk**: 35

### BrowserStack Configuration
```groovy
// Root build.gradle
buildscript {
    dependencies {
        classpath 'com.android.tools.build:gradle:8.6.1'
        classpath "org.jetbrains.kotlin:kotlin-gradle-plugin:1.9.23"
        classpath 'com.browserstack:gradle-tool:1.2.0'
    }
}

// app/build.gradle
plugins {
    id 'com.android.application'
    id 'org.jetbrains.kotlin.android'
    id 'com.browserstack.gradle-tool'
}

configurations.all {
    exclude group: 'com.google.code.findbugs', module: 'jsr305'
}

dependencies {
    androidTestImplementation('com.browserstack:browserstack-java-sdk:1.50.2') {
        exclude group: 'com.google.code.findbugs', module: 'jsr305'
    }
}
```

### Test Dependencies
```groovy
androidTestImplementation 'androidx.test.ext:junit:1.2.1'
androidTestImplementation 'androidx.test.espresso:espresso-core:3.6.1'
androidTestImplementation 'androidx.test.espresso:espresso-web:3.6.1'
androidTestImplementation 'androidx.test:runner:1.6.2'
androidTestImplementation 'androidx.test:rules:1.6.1'
```

---

## Steps to Reproduce

### 1. Project Setup
```bash
git clone https://github.com/[repository]/Demo-espresso-a11y.git
cd Demo-espresso-a11y
git checkout reproduce-browserstack-gradle-issue
```

### 2. Gradle Configuration
Ensure `build.gradle` files are configured as shown in Environment section above.

### 3. Create AndroidTest with Complex Patterns
Create a test file with patterns that trigger the bug:

```kotlin
package com.example.espressoa11y

import android.content.Context
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import org.junit.Assert.*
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
        // Multiple listOf() calls
        val cssList = listOf("translation_alert.css")
        val jsList = listOf("script1.js", "script2.js")
        val classList = listOf("dark-mode", "mobile-view")

        // Complex context access with Elvis operators
        instrumentationContext.resources?.configuration?.uiMode = 16

        // Method call with inline function parameters
        val result = processContent(
            context = instrumentationContext,
            content = "<html><body>Test</body></html>",
            cssList = cssList,
            jsList = listOf(),      // Empty listOf() as parameter
            classList = listOf()    // Empty listOf() as parameter
        )

        assertTrue(result.contains("Test"))
        assertFalse(listOf("error", "fail").any { result.contains(it) })
    }

    private fun processContent(
        context: Context,
        content: String,
        cssList: List<String>,
        jsList: List<String>?,
        classList: List<String>?
    ): String {
        return """
            $content
            CSS: ${cssList.joinToString(",")}
            JS: ${jsList?.joinToString(",") ?: ""}
        """.trimIndent()
    }
}
```

### 4. Trigger the Build
```bash
gradle clean :app:assembleDebugAndroidTest
```

---

## Expected Behavior
The androidTest APK should compile successfully without errors.

---

## Actual Behavior

### Compilation Fails with Kotlin Backend Error

```
> Task :app:compileDebugAndroidTestKotlin FAILED

e: org.jetbrains.kotlin.backend.common.BackendException: Backend Internal error: Exception during IR lowering
File being compiled: /path/to/ComplexTest.kt
The root cause java.lang.RuntimeException was thrown at: org.jetbrains.kotlin.backend.jvm.codegen.FunctionCodegen.generate(FunctionCodegen.kt:51)

Caused by: java.lang.RuntimeException: Exception while generating code for:
FUN name:testWithMultipleInlineFunctions visibility:public modality:FINAL <> ($this:com.example.espressoa11y.ComplexTest) returnType:kotlin.Unit

Caused by: org.jetbrains.kotlin.codegen.CompilationException: Back-end (JVM) Internal error: Couldn't inline method call: CALL 'public final fun listOf <T> (): kotlin.collections.List<T of kotlin.collections.CollectionsKt.listOf> [inline] declared in kotlin.collections.CollectionsKt' type=kotlin.collections.List<kotlin.String> origin=null

Caused by: java.lang.IllegalStateException: couldn't find inline method Lkotlin/collections/CollectionsKt__CollectionsKt;.listOf()Ljava/util/List;
        at org.jetbrains.kotlin.codegen.inline.SourceCompilerForInlineKt.getMethodNode(SourceCompilerForInline.kt:118)
        at org.jetbrains.kotlin.codegen.inline.SourceCompilerForInlineKt.loadCompiledInlineFunction(SourceCompilerForInline.kt:96)
        at org.jetbrains.kotlin.backend.jvm.codegen.IrSourceCompilerForInline.compileInlineFunction(IrSourceCompilerForInline.kt:91)

* What went wrong:
Execution failed for task ':app:compileDebugAndroidTestKotlin'.
> Internal compiler error. See log for more details
```

---

## Root Cause Analysis

### Investigation Summary
Through systematic elimination testing, we identified:

1. **✅ Confirmed Cause**: `gradle-tool:1.2.0` + `browserstack-java-sdk:1.50.2`
2. **❌ NOT the Cause**: `browserstack-gradle-plugin:3.0.0` (works fine standalone)

### Test Configurations Matrix

| Configuration | gradle-tool 1.2.0 | SDK 1.50.2 | gradle-plugin 3.0.0 | Build Result |
|---------------|-------------------|------------|---------------------|--------------|
| **Test 1**    | ❌ No             | ❌ No      | ✅ Yes             | ✅ **SUCCESS** |
| **Test 2**    | ✅ Yes            | ✅ Yes     | ❌ No              | ❌ **FAILED** |
| **Test 3**    | ✅ Yes            | ✅ Yes     | ✅ Yes             | ❌ **FAILED** |

### Code Patterns That Trigger the Bug

The error occurs specifically when androidTest code contains:

1. **Multiple `listOf()` inline function calls**
   ```kotlin
   val list1 = listOf("item1")
   val list2 = listOf("item2", "item3")
   val list3 = listOf()  // Empty list
   ```

2. **Empty `listOf()` as method parameters**
   ```kotlin
   processContent(
       data = someData,
       items = listOf(),  // Triggers error
       others = listOf()  // Triggers error
   )
   ```

3. **Complex nullable property chains with context access**
   ```kotlin
   instrumentationContext.resources?.configuration?.uiMode = 16
   val config = context.resources?.configuration
   ```

4. **Inline functions with lambda predicates**
   ```kotlin
   listOf("a", "b").any { it.contains("x") }
   ```

### Technical Analysis

The BrowserStack SDK appears to:
1. Modify or bundle Kotlin stdlib components
2. Interfere with Kotlin compiler's inline function resolution
3. Cause the compiler to fail finding `CollectionsKt__CollectionsKt.listOf()` during IR → JVM bytecode generation

This manifests during:
- **Phase**: IR (Intermediate Representation) lowering
- **Stage**: Code generation (after compilation, during bytecode emission)
- **Scope**: Only androidTest source set (not main or test)

---

## Workarounds

### Option 1: Use BrowserStack Gradle Plugin 3.0.0 Only (Recommended)
```groovy
// Root build.gradle
buildscript {
    dependencies {
        classpath 'com.android.tools.build:gradle:8.6.1'
        classpath "org.jetbrains.kotlin:kotlin-gradle-plugin:1.9.23"
        classpath "gradle.plugin.com.browserstack.gradle:browserstack-gradle-plugin:3.0.0"
        // Remove: classpath 'com.browserstack:gradle-tool:1.2.0'
    }
}

// app/build.gradle
// Remove: id 'com.browserstack.gradle-tool'
// Remove: androidTestImplementation 'com.browserstack:browserstack-java-sdk:1.50.2'

apply plugin: "com.browserstack.gradle"

browserStackConfig {
    // Your config
}
```
**Status**: ✅ Verified working

### Option 2: Simplify Test Code (Not Recommended)
Avoid complex inline function patterns in androidTest code.
**Status**: Workaround only, not a solution

### Option 3: Downgrade Kotlin (Not Tested)
Try Kotlin 1.8.x or 1.7.x
**Status**: Untested, may have other compatibility issues

---

## Impact Assessment

### Severity: Critical
- **Blocks**: All androidTest compilation when using gradle-tool + SDK
- **Scope**: Projects using Kotlin 1.9.x + BrowserStack gradle-tool 1.2.0 + SDK 1.50.2
- **Reproducibility**: 100% reproducible with specific code patterns

### Affected Use Cases
1. Any androidTest code with multiple `listOf()` calls
2. Espresso tests with complex assertions using collections
3. Tests accessing Android Context with nullable property chains
4. Tests using Kotlin standard library inline functions extensively

---

## Additional Context

### Similar Issues
This appears related to classpath conflicts where:
- BrowserStack SDK bundles or shades Kotlin stdlib
- The shaded/bundled version doesn't include inline function metadata
- Kotlin compiler can't locate inline method bodies during bytecode generation

### Reproduction Repository
A minimal reproduction case is available at:
- **Repository**: [Demo-espresso-a11y](https://github.com/[your-org]/Demo-espresso-a11y)
- **Branch**: `reproduce-browserstack-gradle-issue`
- **Test File**: `app/src/androidTest/java/com/example/espressoa11y/ComplexTest.kt`

### Environment Details
```
OS: macOS 14.6.0 (Darwin 24.6.0)
Shell: zsh
JDK: OpenJDK 21.0.9 (2025-10-21 LTS)
```

---

## Requested Actions

1. **Fix SDK Packaging**: Ensure `browserstack-java-sdk` doesn't interfere with Kotlin stdlib inline functions
2. **Update Documentation**: Clarify compatibility matrix for gradle-tool vs gradle-plugin
3. **Version Compatibility**: Test and document which Kotlin versions work with current SDK
4. **Release Fix**: Publish updated SDK version that resolves this issue

---

## Contact Information
- **Reported By**: [Your Name]
- **Date**: January 19, 2026
- **Email**: [Your Email]
- **GitHub**: [Your GitHub Username]

---

## Attachments
- Full build logs: Available in reproduction repository
- Test code: `ComplexTest.kt` in reproduction repository
- Build configurations: Available in `build.gradle` files

---

**END OF REPORT**
