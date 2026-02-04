# Minimum Fix Testing Plan

## 🎯 Objective
Systematically test which changes are **actually necessary** to fix the Kotlin compiler bug by testing each change in isolation.

---

## 📊 Baseline Configuration (FAILS)

**Branch**: `reproduce-browserstack-gradle-issue`

| Component | Version |
|-----------|---------|
| Java | 21 |
| AGP | 8.6.1 |
| Kotlin | 1.9.23 |
| BrowserStack gradle-tool | 1.2.0 |
| BrowserStack SDK | 1.50.2 |
| Explicit kotlin-stdlib | ❌ No |

**Error**:
```
❌ Backend Internal error: Exception during IR lowering
❌ couldn't find inline method Lkotlin/collections/CollectionsKt__CollectionsKt;.listOf()Ljava/util/List;
```

---

## 🧪 Test Cases

### TEST 1: Java 17 Only
**Branch**: `test-java17-only`

**Changes**:
- ✅ Java 21 → 17
- ❌ AGP 8.6.1 (unchanged)
- ❌ Kotlin 1.9.23 (unchanged)
- ❌ No explicit stdlib

**Command**:
```bash
git checkout test-java17-only
gradle clean :app:assembleDebugAndroidTest
```

**Expected**: Likely ❌ FAIL (Java version alone shouldn't fix Kotlin compiler internals)

---

### TEST 2: AGP 8.5.0 Only
**Branch**: `test-agp85-only`

**Changes**:
- ❌ Java 21 (unchanged)
- ✅ AGP 8.6.1 → 8.5.0
- ❌ Kotlin 1.9.23 (unchanged)
- ❌ No explicit stdlib

**Command**:
```bash
git checkout test-agp85-only
gradle clean :app:assembleDebugAndroidTest
```

**Expected**: Likely ❌ FAIL (AGP version affects build tools, not Kotlin compiler internals)

---

### TEST 3: Kotlin 2.0.21 Only ⭐
**Branch**: `test-kotlin20-only`

**Changes**:
- ❌ Java 21 (unchanged)
- ❌ AGP 8.6.1 (unchanged)
- ✅ Kotlin 1.9.23 → 2.0.21
- ❌ No explicit stdlib

**Command**:
```bash
git checkout test-kotlin20-only
gradle clean :app:assembleDebugAndroidTest
```

**Expected**: Likely ✅ **SUCCESS** or ⚠️ PARTIAL (K2 compiler with better inline function handling)

**This is the most critical test** - Kotlin 2.0.21's K2 compiler is the primary suspect for fixing the inline function resolution bug.

---

### TEST 4: Kotlin 2.0.21 + Explicit Stdlib ⭐⭐
**Branch**: `test-kotlin20-stdlib`

**Changes**:
- ❌ Java 21 (unchanged)
- ❌ AGP 8.6.1 (unchanged)
- ✅ Kotlin 1.9.23 → 2.0.21
- ✅ Added `kotlin-stdlib:2.0.21` (explicit)

**Command**:
```bash
git checkout test-kotlin20-stdlib
gradle clean :app:assembleDebugAndroidTest
```

**Expected**: Highly likely ✅ **SUCCESS** (K2 compiler + no classpath conflicts)

**This is likely the minimum fix** - Kotlin 2.0.21 + explicit stdlib to prevent BrowserStack SDK from pulling in incompatible Kotlin versions.

---

### TEST 5: Full Fix (All Changes)
**Branch**: `test-full-fix`

**Changes**:
- ✅ Java 21 → 17
- ✅ AGP 8.6.1 → 8.5.0
- ✅ Kotlin 1.9.23 → 2.0.21
- ✅ Added `kotlin-stdlib:2.0.21` (explicit)

**Command**:
```bash
git checkout test-full-fix
gradle clean :app:assembleDebugAndroidTest
```

**Expected**: ✅ **SUCCESS** (this matches the working kotlin-sdk-setup-fix branch)

---

## 📝 Testing Procedure

Run each test in order and record results:

```bash
# Test 1
git checkout test-java17-only
gradle clean :app:assembleDebugAndroidTest
# Record: PASS ✅ or FAIL ❌

# Test 2
git checkout test-agp85-only
gradle clean :app:assembleDebugAndroidTest
# Record: PASS ✅ or FAIL ❌

# Test 3 (CRITICAL)
git checkout test-kotlin20-only
gradle clean :app:assembleDebugAndroidTest
# Record: PASS ✅ or FAIL ❌

# Test 4 (LIKELY MINIMUM FIX)
git checkout test-kotlin20-stdlib
gradle clean :app:assembleDebugAndroidTest
# Record: PASS ✅ or FAIL ❌

# Test 5 (FULL FIX - SHOULD PASS)
git checkout test-full-fix
gradle clean :app:assembleDebugAndroidTest
# Record: PASS ✅ or FAIL ❌
```

---

## 🎯 Hypothesis: Minimum Viable Fix

Based on the engineering fix analysis, the **minimum fix** is likely:

### Primary Fix (Required):
1. **Kotlin 2.0.21** - K2 compiler with improved inline function resolution
2. **Explicit kotlin-stdlib:2.0.21** - Prevents classpath conflicts with BrowserStack SDK

### Secondary Changes (Nice-to-have):
3. **Java 17** - Stability (but likely not required for the fix)
4. **AGP 8.5.0** - Stability (but likely not required for the fix)

---

## 📊 Results Template

Fill in after testing:

| Test | Branch | Java | AGP | Kotlin | Explicit stdlib | Result | Notes |
|------|--------|------|-----|--------|----------------|--------|-------|
| 0 (Baseline) | reproduce-browserstack-gradle-issue | 21 | 8.6.1 | 1.9.23 | ❌ | ❌ FAIL | listOf() compiler error |
| 1 | test-java17-only | 17 | 8.6.1 | 1.9.23 | ❌ | ? | |
| 2 | test-agp85-only | 21 | 8.5.0 | 1.9.23 | ❌ | ? | |
| 3 | test-kotlin20-only | 21 | 8.6.1 | 2.0.21 | ❌ | ? | CRITICAL TEST |
| 4 | test-kotlin20-stdlib | 21 | 8.6.1 | 2.0.21 | ✅ | ? | LIKELY MIN FIX |
| 5 | test-full-fix | 17 | 8.5.0 | 2.0.21 | ✅ | ✅ PASS (expected) | Full fix |

---

## 🔍 Analysis After Testing

Based on test results, determine:

### If TEST 3 passes:
**Minimum fix = Kotlin 2.0.21 only**
- Java 17, AGP 8.5.0, explicit stdlib are **optional** for stability

### If TEST 3 fails but TEST 4 passes:
**Minimum fix = Kotlin 2.0.21 + explicit stdlib**
- Java 17 and AGP 8.5.0 are **optional** for stability

### If TEST 3 and TEST 4 both fail:
**Minimum fix = Full combination required**
- All changes are necessary (unlikely based on engineering fix)

---

## 🚀 Next Steps

After identifying the minimum fix:

1. **Document findings** in bug report
2. **Update recommended fix** for SDK engineers
3. **Simplify fix** by removing unnecessary changes
4. **Test on BrowserStack** with the minimal configuration

---

## 📌 Important Notes

- All tests use the same `ComplexTest.kt` that triggers the bug
- BrowserStack gradle-tool 1.2.0 + SDK 1.50.2 remain constant
- Only one variable changes per test (except TEST 5)
- Results will definitively identify the root cause

---

## 💡 Expected Outcome

**Most Likely**: TEST 4 (`test-kotlin20-stdlib`) will be the minimum fix.

**Why**: 
1. Kotlin 2.0.21's K2 compiler fixes inline function resolution
2. Explicit stdlib prevents BrowserStack SDK's bundled Kotlin from interfering
3. Java 17 and AGP 8.5.0 are stability improvements, not bug fixes

**If correct**, the minimum fix recommendation becomes:
- ✅ Upgrade to Kotlin 2.0.21
- ✅ Add explicit `kotlin-stdlib:2.0.21` dependencies
- ⚠️ Consider Java 17 and AGP 8.5.0 for stability (optional)
