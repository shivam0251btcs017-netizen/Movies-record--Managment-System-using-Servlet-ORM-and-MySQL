# ReelDesk Movie Management

The project provides a JDBC Movie Hub console menu and a Servlet/JSP website on Apache Tomcat 10.1. The console uses JDBC; the website uses Hibernate. Both use the same `movies` table. The old student/course console menu was replaced, but its entity classes and database tables are not deleted.

## Database

The Hibernate configuration connects to the local MySQL server and creates the `movie_list` database if the configured account has permission. Before starting Tomcat, set the MySQL account in the same PowerShell terminal:

```powershell
$env:MOVIE_DB_USERNAME = "your_mysql_username"
$env:MOVIE_DB_PASSWORD = "your_mysql_password"
```

The app does not store database credentials in source files. Hibernate uses `hbm2ddl.auto=update`, which creates or updates the mapped table without dropping existing tables or rows.

The web application maps this table:

| Table | Columns |
| --- | --- |
| `movies` | `id BIGINT AUTO_INCREMENT`, `movie_name VARCHAR(150)`, `genre VARCHAR(80)`, `rating DECIMAL(3,1)`, `director VARCHAR(200)`, `release_year INT`, `description VARCHAR(1000)` |

`movie_name`, `genre`, `rating`, `director`, and `release_year` are required for new records. `description` is optional. The existing `students`, `course`, and `student_courses` tables are left untouched.

## Run the JDBC Movie Hub

Set the environment variables above in the same terminal, then from the repository root run:

```powershell
mvn exec:java
```

The database is `movie_list`. In the menu, choose **1** to create the `movies` table, then **2** to insert the 20 sample movies. Sample movies are only inserted when the table is empty, so existing rows are not overwritten. The menu supports add, list, search by ID, update, delete, Top 10 by IMDb rating, and exit.

## Build and deploy

From the repository root:

```powershell
mvn package
$env:CATALINA_HOME = "C:\path\to\apache-tomcat-10.1"
$env:CATALINA_BASE = $env:CATALINA_HOME
Copy-Item "target\movie-management.war" "$env:CATALINA_HOME\webapps\movie-management.war"
& "$env:CATALINA_HOME\bin\catalina.bat" run
```

Set the database environment variables in the same terminal before starting Tomcat. Open `http://localhost:8080/movie-management/`.

On Windows, run `launch-frontend.bat` from the repository root to launch the frontend. If `CATALINA_HOME` is not set, the script uses the standard user-profile installation path or prompts for the Tomcat 10.1 directory. Set `MOVIE_DB_USERNAME` and `MOVIE_DB_PASSWORD` in the environment before running it. The script builds the WAR, deploys it to Tomcat, starts Tomcat only if port 8080 is not already in use, waits for the frontend to respond, and opens it in your browser. Maven must be available on `PATH`.

In VS Code, install the **Community Server Connectors** extension, add the Tomcat 10.1 installation as a server, and use **Add Deployment...** to choose `target\movie-management.war`. Start Tomcat from the Servers view. The environment variables must be present in VS Code's environment before launching the server.

## Routes

- `/movies` — dashboard and complete collection
- `/movies?action=list&q=...` — search by movie name
- `/movies?action=top10` — top ten IMDb ratings
- `/movies?action=new` — add form
- `/movies?action=edit&id=...` — edit form

Create, update, and delete use POST requests and Hibernate transactions.
