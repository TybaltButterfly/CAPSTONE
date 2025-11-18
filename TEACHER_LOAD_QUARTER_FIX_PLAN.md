# Teacher Load Quarter Management Fix - Complete Implementation Plan

## Overview
This plan addresses three critical issues in the quarter management system:
1. Teacher load reports not reflecting active quarter
2. Ensuring editable quarter months are properly utilized
3. Teacher class fetching filtered by active quarter and school year

## Current System Analysis

### Backend Models
- `SchoolYearQuarter` has `customMonths: Set<Int>` field ✅
- WebSocket real-time updates implemented ✅
- Active quarter retrieval working ✅

### Issues Identified
1. **Teacher Load Missing Quarter**: `ReportsServiceImplementation.getTeacherLoadReport()` doesn't filter by active quarter
2. **Quarter Months Not Used**: Custom months exist but not used in teacher data filtering
3. **Teacher Class Fetching**: `SelectClassSubjectComponent` fetches all teacher schedules without quarter filtering

## Phase 1: Backend API Enhancements

### 1.1 Update Reports Service
- Modify `getTeacherLoadReport()` to accept and use quarter parameter
- Filter teacher schedules by active quarter months
- Update repository queries to join with quarter data

### 1.2 Update Schedule Service
- Add method to get teacher schedules filtered by quarter
- Implement month-based filtering using custom months
- Ensure proper joins with school year quarter data

### 1.3 Update Settings Service
- Add utility methods to get current quarter months
- Enhance quarter validation logic

## Phase 2: Database Query Updates

### 2.1 Teacher Load Queries
- Update `getTeacherLoadSummary()` to filter by quarter
- Add joins with `school_year_quarters` table
- Use custom months for date range filtering

### 2.2 Schedule Queries
- Modify schedule retrieval to include quarter filtering
- Add month-based filtering logic
- Ensure performance with proper indexing

## Phase 3: Frontend Service Updates

### 3.1 Settings Service
- Update `getActiveQuarter()` to include custom months in response
- Add method to get current quarter months

### 3.2 Schedule Service
- Add `getTeacherSchedulesByQuarter()` method
- Update existing methods to accept quarter parameter

### 3.3 Reports Service
- Update teacher load report calls to include quarter context

## Phase 4: Component Updates

### 4.1 SelectClassSubjectComponent
- Modify to fetch schedules filtered by active quarter
- Display quarter information in UI
- Handle quarter changes dynamically

### 4.2 TeacherDashboard
- Pass quarter context to child components
- Update quarter selector to affect data fetching

### 4.3 Reports Components
- Update teacher load reports to use quarter filtering
- Display quarter-specific data

## Phase 5: Testing & Validation

### 5.1 Unit Tests
- Test quarter filtering logic
- Validate custom months handling
- Test date range calculations

### 5.2 Integration Tests
- Test teacher schedule filtering by quarter
- Validate WebSocket quarter updates
- Test report generation with quarter context

### 5.3 End-to-End Testing
- Admin sets custom quarter months
- Teacher views only relevant classes
- Reports reflect correct quarter data

## Implementation Details

### API Changes
```kotlin
// New endpoint for quarter-filtered teacher schedules
GET /api/schedules/teacher/{teacherId}/quarter/{quarterId}

// Updated teacher load report
GET /api/reports/teacher-load?year={year}&quarter={quarter}&teacherId={teacherId}
```

### Database Changes
- Ensure proper foreign key relationships
- Add indexes on quarter-related columns
- Update existing migration if needed

### Frontend Changes
- Update TypeScript interfaces for quarter parameters
- Modify service calls to include quarter context
- Update component props and state management

## Files to Modify

### Backend
- `ReportsServiceImplementation.kt` - Add quarter filtering
- `ScheduleServiceImplementation.kt` - Add quarter methods
- `ReportsController.kt` - Update endpoints
- `ScheduleController.kt` - Add new endpoints
- Repository classes - Update queries

### Frontend
- `SelectClassSubjectComponent.tsx` - Quarter filtering
- `TeacherDashboard.tsx` - Quarter context passing
- `settings.service.ts` - Quarter methods
- `schedules.service.ts` - Quarter filtering
- `reports.service.ts` - Quarter parameters

## Success Criteria
1. Teachers only see classes for the active quarter
2. Teacher load reports are filtered by active quarter
3. Custom quarter months are properly used in filtering
4. Real-time quarter changes update teacher views immediately
5. Admin can modify quarter months and see immediate effects

## Rollback Plan
- Keep original methods alongside new ones
- Feature flags for gradual rollout
- Database backup before schema changes
- Monitor error rates during deployment

## Timeline
- Phase 1: 2 days
- Phase 2: 1 day
- Phase 3: 1 day
- Phase 4: 2 days
- Phase 5: 2 days
- Total: 8 days
