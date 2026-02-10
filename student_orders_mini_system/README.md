# Students and Orders

The application requires a MySQL database. 
db.env file exists in the root directory and db connection details are configurable in here.

# How to run

## With script: 

- Open a bash terminal in the root directory and run: ./start-all.sh

## Without script:

- Open 3 seperate bash terminals 

### How to run the backend (terminal 1):
cd backend
javac -cp "lib/mysql-connector-j-9.5.0.jar" -d out $(find src -name "*.java")
java -cp "out;lib/mysql-connector-j-9.5.0.jar" Main

### How to run the frontend (terminal 2):
cd frontend
npx tsc
javac server/FrontendServer.java
java server/FrontendServer

### How to create the MySQL database (terminal 3):
mysql -u "$DB_USER" -p < db/schema.sql
"$DB_PASSWORD" (you will be prompted to enter your password)

### How to import the MySQL database (terminal 3):
mysql -u "$DB_USER" -p < db/seed.sql
"$DB_PASSWORD" (you will be prompted to enter your password)

When the terminal says `Frontend Server running on http://localhost:3000` it means we can access the site.

## Note:
The bash (start-all.sh) script implements a logic check using a hidden file (`.seed_ran`). It executes the seed.sql script only on the first run to prevent duplicate data entry.

# Tools & Frameworks Used
**Backend Languages:** Java (Standard JDK Library)
**Frontend Languages:**: TypeScript (compiled to JavaScript), HTML5, CSS3. 
**Server:**: com.sun.net.httpserver.HttpServer used for both the API backend and serving frontend static assets.
**Database:** MySQL.
**Build Tools:** javac (Java Compiler), npx tsc (TypeScript Compiler), Bash scripting.
**Libraries:** `mysql-connector-j-9.5.0.jar` (JDBC Driver).

## Architecture Notes
- A key design choice in this project is the use of Java for the frontend server (FrontendServer.java). Although the frontend logic is written in TypeScript, HTML, and CSS, the files are served to the browser using a custom Java implementation of HttpServer. This removes the need for Node.js/Express for file serving, keeping the server technology (**Java Httpserver**) consistent across the stack for both backend and frontend.
- Students: An index exists on the name column to optimize the default sorting behavior (alphabetical order).
- Orders: A foreign key constraint FOREIGN KEY (student_id) REFERENCES students(id) ON DELETE CASCADE is implemented. This implicitly indexes student_id, ensuring efficient retrieval of all orders belonging to a specific student.

## Assumptions and shortcuts
- A student with same name, school and grade CAN exist. The differentiating factor (primary key) in the students table is the auto generated student ID. 
- No External Frameworks: Standard libraries were used instead of frameworks like Spring Boot or React.js.
- This project is actually a single page application. The students and orders are on the same page but main.ts makes it seem multipage by changing the url. When the tabs are switched between students and orders html elements are hidden/displayed. This makes the application more seemless! No need to trigger backend when swapping tabs, or reload/load a new page.

## Future Improvements
With additional time, the following optimizations would be implemented to handle larger datasets:

### Advanced Student Filtering

- As the student list grows, retrieving the entire dataset becomes inefficient. We can implement server-side filtering to query students by school and grade.
- How? Create a composite index on (school, grade) to optimize these specific search queries.

### Order Date Range Filtering

- The orders table will grow indefinitely, making it difficult to view relevant history. Add functionality to filter orders by a date range.
- How? Add an index on the created_at column in the orders table to speed up time-based queries.

## Time Spent: 
5 hours 