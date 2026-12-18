# Vehicle Management System — Registration Workflow

Non-Maven Eclipse Dynamic Web Project, updated from the existing VehicleManagementSystem(2).zip. Java 21, Apache Tomcat 9 (javax.servlet, Servlet 4.0), JSP/JSTL, JDBC and MySQL 8.0.16 or newer. The existing project structure, account registration, role-based navigation and bundled JDBC/JSTL libraries are retained.

## Setup in Eclipse

1. Extract this ZIP. Import the **VehicleManagement** folder using File > Import > General > Existing Projects into Workspace. If an old project with the same name is already imported, back it up and remove it from the workspace (do NOT select delete contents on disk), then import this folder.
2. Configure JDK 21 and Apache Tomcat v9.0 in Window > Preferences > Java > Installed JREs and Server > Runtime Environments. If needed, right-click project > Properties > Targeted Runtimes and select Tomcat 9. Do not use Tomcat 10/11: this project uses javax.servlet. No Maven is required.
3. Open MySQL Workbench. Choose **ONE** setup:
   - Already running the previous updated ZIP with working scheduling: stop Tomcat, back up and run **upgrade_completed_status.sql**. Do not rerun the other migration scripts.
   - New installation / no previous vehicles table: run all of database.sql.
   - Existing database from the previous ZIP: stop Tomcat, back up vehicle_db (Data Export), then run migrate_existing_database.sql **once**. It changes the old table in place, preserving IDs, vehicle details and original date in legacy_registration_date. Old owner IDs were not stored; old vehicles appear only to admins until the correct owner is manually assigned using the commented sample SQL. The new appointment starts Pending.
4. In src/main/java/com/demo/util/DBConnection.java set URL, USER and PASSWORD to match your local MySQL server. Default URL: jdbc:mysql://localhost:3306/vehicle_db, default username: root. Replace YOUR_MYSQL_PASSWORD. Do not publish your real password to GitHub.
5. In Eclipse: Project > Clean, then right-click project > Run As > Run on Server > Tomcat 9. If replacing an old deployed project, clean/re-publish the server.
6. Open http://localhost:8080/VehicleManagement/ (adjust port/context if different).

## Demo login (fresh setup)

| Role | Username | Password |
|---|---|---|
| Admin | admin | Admin@123 |
| User | user | User@123 |

Existing usernames keep their current passwords and roles. Registration creates only USER accounts. Demo accounts are for local coursework, not public deployment.

## User workflow

1. Register or sign in as a user.
2. Click **Submit vehicle** and enter number, brand, model and type.
3. Submit. The record is linked to the signed-in user's ID and starts Pending, with both date and time unset.
4. View **My requests** to see only your own records, status, registration date and time (IST). Search/filter by type or status.
5. After an admin approves, the assigned appointment is visible. A rejected request has no appointment. A duplicate vehicle number is prevented; contact the admin to reconsider a rejection or correct details.

## Admin workflow

1. Sign out and log in as admin.
2. **All requests** displays submissions and owner name/ID, with Pending/Approved/Rejected/Completed counts.
3. Select **Review / Schedule**, choose a future date, enter a 12-hour time (HH:MM), select AM or PM (IST), then **Approve & schedule**.
4. Alternatively click **Reject**; the status changes to Rejected and any appointment is cleared.
5. Review again to reschedule or reconsider decisions. Once the registration and documents are ready, choose **Mark completed** on an Approved request and confirm. This retains the existing appointment and makes the collection message visible to the owner; Completed cannot be rescheduled or rejected. **Edit** changes vehicle metadata only; **Delete** removes a record after confirmation. Admin cannot submit a new vehicle on behalf of a user.
6. The Users page lists registered user accounts.

## Database

vehicles: id (PK), user_id (FK to users.id), vehicle_number (unique), brand, model, type, registration_date (nullable DATE), registration_time (nullable TIME), status (Pending/Approved/Rejected/Completed), legacy_registration_date (for migration only). Owner may be null for historical records; new requests always use the session owner. Approved and Completed requests must have both appointment fields; Pending/Rejected requests must have neither. Appointment fields use Indian Standard Time (Asia/Kolkata) as local date/time, not UTC timestamps.

## Main components

- VehicleServlet.java: list scoped to the signed-in account, submission, admin review/schedule/edit/delete.
- RequestFilter.java: authentication, role-based endpoint permissions, CSRF validation on POST.
- VehicleServiceImpl.java: validates metadata, unique-number errors and future registration appointment; rejection clears date/time.
- VehicleDaoImpl.java: prepared JDBC statements, owner-scoped SELECT, new request INSERT and atomic schedule/status UPDATE.
- Vehicle.java: JavaBean for owner, vehicle details, registration date/time and status.
- AuthServlet.java / UserServiceImpl.java / UserDaoImpl.java: database-backed authentication, registration, password hashing.
- AdminServlet.java / UserServlet.java: role-specific dashboard routing, registered users and profile.
- WEB-INF/views/vehicle-form.jsp: user submission or admin metadata edit.
- WEB-INF/views/vehicle-review.jsp: admin-only approval, rejection and scheduling.
- WEB-INF/views/vehicle-list.jsp: role-specific dashboard and request status.
- css/style.css: existing visual style plus status colors.

## Authorization

The server-side filter rejects user requests to /vehicles/review, /vehicles/schedule, /vehicles/edit, /vehicles/update, /vehicles/delete or /admin/* with HTTP 403. Admins cannot submit via /vehicles/new or /vehicles/create. Both roles can access /vehicles/list, but the user query contains WHERE v.user_id=? using the authenticated session ID. Form-supplied user IDs, statuses or dates are never used by the create route. JSPs are inside WEB-INF and cannot be accessed directly. All POST operations require the session's CSRF token. SQL uses parameterized statements.

## Manual integration test in Tomcat + MySQL

- Sign in as user, submit a new vehicle with unique number. Verify Pending and blank date/time.
- Create a second account, verify it cannot see the first user's vehicle even using search.
- As user, directly open /VehicleManagement/vehicles/review?id=1 and /VehicleManagement/vehicles/edit?id=1; expect HTTP 403. Attempt POST to /vehicles/schedule with a valid session CSRF token; expect 403.
- As admin, find the request, verify owner, enter a future appointment and approve. Check the date and time in the user's dashboard. Try invalid/past date/time and verify no update.
- Reject the request and confirm both appointment fields become null. Approve again with new date/time to test rescheduling. Verify 12:00 AM means midnight and 12:00 PM means noon. Then mark Completed and confirm the appointment is preserved and the correct user sees the RC/documents collection instruction.
- Test invalid vehicle fields, duplicate number, logout, bad CSRF token and unauthorized direct access.
- For an existing database, confirm old dates remain in legacy_registration_date and old rows are visible only to admin until verified ownership is assigned.

This is a local coursework application. Production deployment requires HTTPS, secure database credentials, removal of demo accounts, rate limiting and further security testing.

## Verification performed for this ZIP

Java 21 compilation with temporary Servlet API test doubles and workflow tests were performed. Live JSP compilation and Tomcat/MySQL integration must still be verified locally. The AM/PM presentation is a display/input feature; MySQL stores TIME in 24-hour format.
