# Academic ERP - 3.2 Faculty Details Modify
Spring Boot 3 + MySQL 8 + Thymeleaf + Google OAuth (ADMIN / USER roles)

## Run
1. Edit the 3 emails in sql/insert_faculty.sql (1 admin, 2 faculty).
2. mysql -u root -p < sql/create_faculty.sql ; alter_faculty.sql ; insert_faculty.sql
3. Google Cloud Console -> OAuth client (Web). Redirect URI: http://localhost:8080/login/oauth2/code/google
   Add all your test emails under OAuth consent screen -> Test users.
4. export GOOGLE_CLIENT_ID=... GOOGLE_CLIENT_SECRET=... DB_USER=root DB_PASS=...
5. mvn spring-boot:run  ->  http://localhost:8080
