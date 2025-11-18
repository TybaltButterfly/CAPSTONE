# TODO: Implement Teacher and Adviser Workflow – Encode, Submit & Validate Academic Records

## Overview
Implement the complete workflow for teachers to encode grades/feedback and submit quarter packages, and for advisers to validate and approve/return packages with remarks.

## Tasks

### Backend API Enhancements
- [ ] **Grade Entity & Repository**: Create GradeEntity with student, subject, quarter, score fields
- [ ] **Feedback Entity & Repository**: Create FeedbackEntity with student, subject, quarter, content fields
- [ ] **Attendance Summary Integration**: Add attendance compilation logic to quarter packages
- [ ] **Enhanced Quarter Package**: Update QuarterPackageEntity to include grades, feedback, attendance summary
- [ ] **Adviser Validation Endpoints**: Add endpoints for advisers to review packages, approve/return with remarks
- [ ] **Status Transition Logic**: Implement proper workflow status changes (Draft → Submitted → For Adviser → Approved/Returned → Published)
- [ ] **Role-based Access Control**: Ensure teachers can only submit their own packages, advisers can only validate their advisory sections

### Frontend Components
- [ ] **Grade Encoding Component**: Create component for teachers to input quarterly grades per student/subject
- [ ] **Feedback Encoding Component**: Create component for teachers to add written feedback per student
- [ ] **Adviser Validation Dashboard**: Create component for advisers to review pending packages
- [ ] **Package Review Modal**: Create modal for advisers to view package details and approve/return with remarks
- [ ] **Adviser Sidebar Navigation**: Add adviser-specific navigation items (Validate Records, View Advisory Class, etc.)
- [ ] **Status Tracking UI**: Update ManageQuarterPackagesComponent to show detailed status with remarks history

### Integration & Workflow
- [ ] **Attendance Compilation**: Integrate daily attendance logs into quarterly summaries
- [ ] **Package Compilation**: Auto-compile grades, feedback, and attendance when submitting package
- [ ] **Adviser Assignment Logic**: Ensure packages are routed to correct adviser based on section
- [ ] **Notification System**: Add notifications for status changes (submitted, approved, returned)
- [ ] **Audit Trail**: Track all approval actions with timestamps and user info

### Testing & Validation
- [ ] **Workflow Testing**: Test complete teacher → adviser → admin workflow
- [ ] **Role Permissions**: Verify proper access controls for each role
- [ ] **Data Integrity**: Ensure grades/feedback are locked after submission
- [ ] **UI/UX Testing**: Test all components and modals for proper functionality

## Expected Outcomes
- Streamlined workflow between teachers, advisers, and administrators
- Prevention of unauthorized grade edits after submission
- Transparent revision tracking with controlled access
- Efficient communication and academic oversight
