# Quick Reference: API Endpoints

## Resource Management Endpoints

### Initialize Resources
```bash
GET /api/resources/init
```
Creates default ER Beds (10 total, 10 available)

### Check Availability
```bash
GET /api/resources/check/{name}
```
Returns: `true` if available beds > 0, else `false`

### Get Available Count
```bash
GET /api/resources/count/{name}
```
Returns: Number of available beds

### Add Resource
```bash
POST /api/resources/add
Body: {
  "resourceName": "ICU Bed",
  "totalCount": 5,
  "availableCount": 5
}
```

### Occupy Bed (Assign a bed)
```bash
POST /api/resources/occupy/{name}
```
✅ Returns `true` if successfully occupied
❌ Returns `false` if no beds available
- **Validation**: Prevents availableCount from going below 0

### Free Bed (Release a bed)
```bash
DELETE /api/resources/free/{name}
```
✅ Returns `true` if successfully freed
❌ Returns `false` if already at max capacity
- **Validation**: Prevents availableCount from exceeding totalCount

---

## Diagnostic & Repair Endpoints

### Check Database Consistency ⭐ (NEW)
```bash
GET /api/resources/consistency-check
```
Scans all resources and reports:
- ✓ OK records
- ❌ CORRUPTED records (availableCount > totalCount or negative)
- Summary of inconsistencies
- Recommended repair actions

### Fix Individual Resource
```bash
POST /api/resources/fix/{name}
```
If corrupted: Resets availableCount to totalCount
If valid: Returns OK status

### Fix All Corrupted Resources ⭐ (NEW)
```bash
POST /api/resources/fix-all
```
Automatically repairs all corrupted records in one call
Shows detailed report of what was fixed

### Reset Resource (All beds available)
```bash
POST /api/resources/reset/{name}
```
Sets availableCount = totalCount

### Get Status
```bash
GET /api/resources/status/{name}
```
Shows status: ✓ OK or ❌ CORRUPTED with counts

---

## Typical Workflow

1. **Check Status**
   ```bash
   curl http://localhost:8080/api/resources/consistency-check
   ```

2. **If Corruption Found, Auto-Fix**
   ```bash
   curl -X POST http://localhost:8080/api/resources/fix-all
   ```

3. **Verify**
   ```bash
   curl http://localhost:8080/api/resources/consistency-check
   ```

4. **Monitor Operations**
   - Use `POST /api/resources/occupy/{name}` to assign beds
   - Use `DELETE /api/resources/free/{name}` to release beds
   - Use `GET /api/resources/consistency-check` periodically to verify integrity
