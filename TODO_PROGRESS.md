## Integration of Active Quarter into Teacher-Side Features - Progress

### Integration
- [ ] Make sure all teacher-side features (attendance, grades, feedback, timetable) use the active quarter returned here.
- [ ] Remove all mock data related to quarters across the system.

### Implementation Steps
- [ ] Update AttendanceComponent to use active quarter instead of mock date-based calculation.
- [ ] Update QuarterlyEncodingComponent to use active quarter instead of selectable quarter.
- [ ] Update TeacherDashboard to remove quarter selector and display active quarter only.
- [ ] Ensure all components use useQuarterUpdates for real-time sync with admin changes.

### Progress Tracking
- [x] Step 1: Update AttendanceComponent to use useQuarterUpdates hook
- [x] Step 2: Update QuarterlyEncodingComponent to use active quarter
- [x] Step 3: Update TeacherDashboard to remove quarter selector
- [ ] Step 4: Test real-time sync functionality

### Information Gathered
- `useQuarterUpdates` hook provides real-time quarter updates via WebSocket
- `settings.context.tsx` exposes `activeQuarter` from the hook
- `AttendanceComponent` currently uses `getCurrentQuarter(date)` function for mock quarter calculation
- `QuarterlyEncodingComponent` receives `selectedQuarter` as prop but uses it directly
- `TeacherDashboard` has quarter selector UI and displays active quarter info
- All components need to use `useQuarterUpdates` for real-time sync

### Plan
1. **Update AttendanceComponent**: Replace date-based quarter calculation with `activeQuarter` from `useQuarterUpdates`
2. **Update QuarterlyEncodingComponent**: Remove `selectedQuarter` prop dependency, use `activeQuarter` from `useQuarterUpdates`
3. **Update TeacherDashboard**: Remove quarter selector UI, keep only active quarter display
4. **Test Integration**: Verify real-time sync works across all components

### Dependent Files
- `CTU_DaanBantayan_UI/src/components/dashboard/pages/AttendanceComponent.tsx`
- `CTU_DaanBantayan_UI/src/components/dashboard/pages/QuarterlyEncodingComponent.tsx`
- `CTU_DaanBantayan_UI/src/components/dashboard/pages/TeacherDashboard.tsx`

### Followup Steps
- Test WebSocket real-time updates
- Verify attendance marking uses correct active quarter
- Verify grade encoding uses correct active quarter
- Remove any remaining mock quarter data
