# 🔧 FIX: Available Beds > Total Beds in Database

## Problem
```
Database shows:
Total Beds: 10
Available: 15  ❌ CORRUPTED!
```

This happens because beds were freed more times than they were occupied.

---

## Solution: 3 Quick Fixes

### **OPTION 1: Auto-Fix (Recommended)**

**Via Triage Service:**
```bash
curl http://localhost:8081/api/triage/fix
```

**Response:**
```
✓ FIXED: ER Bed | Available: 10 / Total: 10
```

**What it does:**
- Checks if availableCount > totalCount
- Resets availableCount to equal totalCount
- Data is now valid

---

### **OPTION 2: Reset All Beds to Available**

**Via Triage Service:**
```bash
curl http://localhost:8081/api/triage/reset
```

**Response:**
```
✓ RESET: ER Bed | Available beds set to: 10
```

**What it does:**
- Sets all beds to available
- availableCount = totalCount
- Same as fresh start

---

### **OPTION 3: Check Status First**

**Via Triage Service:**
```bash
curl http://localhost:8081/api/triage/status
```

**Possible Responses:**
```
✓ OK | ER Bed | Available: 10 / Total: 10
❌ CORRUPTED | ER Bed | Available: 15 / Total: 10
```

**What it does:**
- Shows current status
- Tells you if data is corrupted
- Then use fix or reset

---

## How to Use

### **Step 1: Check Status**
```bash
curl http://localhost:8081/api/triage/status
```

### **Step 2: If Corrupted, Fix It**
```bash
# Option A: Auto-fix (caps at totalCount)
curl http://localhost:8081/api/triage/fix

# Option B: Full reset (set to all available)
curl http://localhost:8081/api/triage/reset
```

### **Step 3: Verify Fixed**
```bash
curl http://localhost:8081/api/triage/status

# Should show: ✓ OK | ER Bed | Available: 10 / Total: 10
```

---

## Prevention Going Forward

The system now has validation:

```java
// When freeing a bed:
if (availableCount < totalCount) {
    availableCount++;  // Only if safe
}
// If already at max, won't increment
```

This prevents new corruption from happening.

---

## Available Endpoints

### **Resource Service (Direct)**
```
POST http://localhost:8082/api/resources/fix/ER%20Bed
POST http://localhost:8082/api/resources/reset/ER%20Bed
GET http://localhost:8082/api/resources/status/ER%20Bed
```

### **Triage Service (Easy Access)**
```
GET http://localhost:8081/api/triage/fix
GET http://localhost:8081/api/triage/reset
GET http://localhost:8081/api/triage/status
```

---

## Quick Command Reference

```bash
# Check if corrupted
curl http://localhost:8081/api/triage/status

# Fix automatically
curl http://localhost:8081/api/triage/fix

# Reset to full capacity
curl http://localhost:8081/api/triage/reset

# Check again to confirm
curl http://localhost:8081/api/triage/status
```

---

## What Each Command Does

| Command | Effect | Use Case |
|---------|--------|----------|
| **status** | Shows current state | Check if corrupted |
| **fix** | Caps at totalCount | Automatic repair |
| **reset** | Sets to full available | Start fresh |

---

## Example: Complete Fix Process

```
Step 1: Check
$ curl http://localhost:8081/api/triage/status
❌ CORRUPTED | ER Bed | Available: 15 / Total: 10

Step 2: Fix
$ curl http://localhost:8081/api/triage/fix
✓ FIXED: ER Bed | Available: 10 / Total: 10

Step 3: Verify
$ curl http://localhost:8081/api/triage/status
✓ OK | ER Bed | Available: 10 / Total: 10

Done! ✅
```

---

## Files Updated

✅ **ResourceController.java**
- Enhanced `/fix/{name}` with better messaging
- Added `/reset/{name}` endpoint
- Added `/status/{name}` endpoint

✅ **ResourceClient.java**
- Added `resetResource()` method
- Added `getStatus()` method

✅ **TriageController.java**
- Added `/reset` endpoint
- Added `/status` endpoint
- `/fix` already existed

✅ **All files compile: 0 errors**

---

## Status

✅ **Problem identified:** Available > Total in database
✅ **Fix applied:** Auto-fix prevents overflow
✅ **Reset option:** Full reset available
✅ **Validation added:** Won't happen again
✅ **Easy access:** Simple endpoints to fix

---

## Next Steps

1. **Run one of these commands to fix:**
   ```bash
   curl http://localhost:8081/api/triage/fix
   # or
   curl http://localhost:8081/api/triage/reset
   ```

2. **Verify it worked:**
   ```bash
   curl http://localhost:8081/api/triage/status
   ```

3. **Should see:**
   ```
   ✓ OK | ER Bed | Available: 10 / Total: 10
   ```

Done! Your bed count is now valid. 🎉
