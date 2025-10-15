# TODO: Implement Full Monitor Records Module

## Information Gathered
- Frontend currently shows maintenance page with placeholder features.
- Backend has no Monitor Records entities or endpoints.
- Existing entities: SectionEntity (with adviser ProfileEntity), ProfileEntity, UserEntity.
- No GradeEntity, AttendanceEntity, FeedbackEntity exist - need to create them.
- Workflow: Teacher submits quarter package -> Reviewer approves/returns -> Admin publishes -> Locks records.
- Authentication: JWT-based, admin-only for publish.
- Database: PostgreSQL with relations.

## Plan
### Backend Implementation
- [x] Add enums: QuarterEnum (Q1/Q2/Q3/Q4), PackageStatusEnum (PENDING/APPROVED/RETURNED/PUBLISHED), ApprovalActionEnum (APPROVE/RETURN).
- [x] Create GradeEntity: Relations to Student (ProfileEntity), Subject, Quarter, Section, grade value, status.
- [x] Create AttendanceEntity: Relations to Student (ProfileEntity), Section, Quarter, attendance records (dates, status).
- [x] Create FeedbackEntity: Relations to Student (ProfileEntity), Section, Quarter, teacher feedback text.
- [x] Create QuarterPackage entity: Relations to Section, Quarter, status, submission date, adviser (ProfileEntity).
- [x] Create RecordApproval entity: Relations to QuarterPackage, approver (ProfileEntity), action, remarks, timestamp.
- [x] Create RecordRepository: Queries for packages and approvals.
- [x] Create RecordService: Business logic for package operations, validation, locking.
- [x] Create RecordController with endpoints:
  - GET /api/records/pending: List pending packages for review.
  - GET /api/records/{sectionId}/{quarter}: Get specific package details.
  - PATCH /api/records/{packageId}/approve: Approve package.
  - PATCH /api/records/{packageId}/return: Return with remarks.
  - PATCH /api/records/{packageId}/publish: Publish package (admin only).
  - GET /api/records/published: List published packages.
- [x] Update API_ENDPOINTS.md with new endpoints documentation.

### Frontend Implementation
- [x] Update MonitorRecordsComponent.tsx: Replace maintenance page with functional UI.
- [x] Add data table with columns: Section, Adviser, Quarter, Date Submitted, Status, Actions.
- [x] Add status badges (Pending: yellow, Approved: green, Returned: red, Published: blue).
- [x] Add View Details modal: Show grades, attendance, feedback summary.
- [x] Add Approve/Return actions: Modal for remarks on return.
- [x] Add Publish button for admins: Confirmation modal.
- [x] Add filters/search: By quarter, status, adviser/section.
- [x] Integrate with existing UI components (data-table, modals, buttons).
- [x] Add API service functions in services/records.service.ts.
- [x] Handle loading states, errors, real-time updates.

## Dependent Files to Edit
- Backend: New files for entities, controller, service, repository.
- Frontend: MonitorRecordsComponent.tsx, new service file, possibly new modal components.

## Followup Steps
- [ ] Test backend endpoints with Postman.
- [ ] Test frontend navigation and UI interactions.
- [ ] Test workflow: Submit -> Approve/Return -> Publish.
- [ ] Ensure locking: Published packages cannot be edited.
- [ ] Update any references to old "grade-monitoring".
- [ ] Deploy and verify integration.
