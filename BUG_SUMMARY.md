# BrowserStack SDK Bug - Executive Summary

## Issue
Kotlin compiler fails with `IllegalStateException: couldn't find inline method listOf()` when compiling androidTest code that uses BrowserStack gradle-tool 1.2.0 + SDK 1.50.2.

## Environment
- **Kotlin**: 1.9.23
- **AGP**: 8.6.1
- **Gradle**: 8.13
- **Java**: 21
- **BrowserStack**: gradle-tool 1.2.0 + SDK 1.50.2

## Root Cause
✅ **Confirmed**: `gradle-tool:1.2.0` + `browserstack-java-sdk:1.50.2` combination causes Kotlin compiler backend error during IR lowering

❌ **Not the cause**: `browserstack-gradle-plugin:3.0.0` works fine standalone

## Error
```
Caused by: java.lang.IllegalStateException: couldn't find inline method 
Lkotlin/collections/CollectionsKt__CollectionsKt;.listOf()Ljava/util/List;
```

## Test Results
| Configuration | Result |
|---------------|--------|
| gradle-plugin 3.0.0 ONLY | ✅ SUCCESS |
| gradle-tool 1.2.0 + SDK 1.50.2 | ❌ FAILED |

## Workaround
Use `browserstack-gradle-plugin:3.0.0` instead of `gradle-tool:1.2.0` + SDK.

## Reproduction
Available at: `reproduce-browserstack-gradle-issue` branch
Test file: `app/src/androidTest/java/com/example/espressoa11y/ComplexTest.kt`

## Request
Fix SDK packaging to avoid interference with Kotlin stdlib inline functions.

---

**Full details**: See `BUG_REPORT.md`
