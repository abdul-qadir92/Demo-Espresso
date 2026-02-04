#!/bin/bash

# Minimum Fix Testing Script
# Run this to test all configurations and identify the minimum viable fix

echo "🧪 Starting Minimum Fix Testing..."
echo "=================================="
echo ""

# Function to run test and record result
run_test() {
    local test_num=$1
    local branch=$2
    local description=$3
    
    echo "━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━"
    echo "🔬 TEST $test_num: $description"
    echo "Branch: $branch"
    echo "━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━"
    
    git checkout $branch
    
    if [ $? -ne 0 ]; then
        echo "❌ Failed to checkout branch $branch"
        return 1
    fi
    
    echo ""
    echo "Building..."
    gradle clean :app:assembleDebugAndroidTest
    
    if [ $? -eq 0 ]; then
        echo ""
        echo "✅ TEST $test_num: SUCCESS"
        echo "✅ $description → PASSES"
    else
        echo ""
        echo "❌ TEST $test_num: FAILED"
        echo "❌ $description → FAILS"
    fi
    
    echo ""
    read -p "Press Enter to continue to next test..."
    echo ""
}

# Baseline (should fail)
echo "📋 BASELINE TEST"
echo "━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━"
run_test "0" "reproduce-browserstack-gradle-issue" "Baseline (Java 21, AGP 8.6.1, Kotlin 1.9.23)"

# Test 1: Java 17 only
run_test "1" "test-java17-only" "Java 17 only"

# Test 2: AGP 8.5.0 only
run_test "2" "test-agp85-only" "AGP 8.5.0 only"

# Test 3: Kotlin 2.0.21 only (CRITICAL)
echo "⭐ CRITICAL TEST - Kotlin version is primary suspect"
run_test "3" "test-kotlin20-only" "Kotlin 2.0.21 only"

# Test 4: Kotlin 2.0.21 + explicit stdlib (LIKELY MINIMUM FIX)
echo "⭐⭐ LIKELY MINIMUM FIX"
run_test "4" "test-kotlin20-stdlib" "Kotlin 2.0.21 + explicit stdlib"

# Test 5: Full fix (should pass)
echo "🎯 FULL FIX (Expected to pass)"
run_test "5" "test-full-fix" "Full fix (all changes)"

echo ""
echo "=================================="
echo "🎉 Testing Complete!"
echo "=================================="
echo ""
echo "📊 Review MINIMUM_FIX_TESTING.md and fill in the results table"
echo ""
echo "🔍 Analysis:"
echo "  - If TEST 3 passed: Minimum fix = Kotlin 2.0.21 only"
echo "  - If TEST 3 failed but TEST 4 passed: Minimum fix = Kotlin 2.0.21 + explicit stdlib"
echo "  - If both failed: Full fix required"
echo ""
