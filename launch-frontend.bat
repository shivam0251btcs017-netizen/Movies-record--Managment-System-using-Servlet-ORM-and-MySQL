@echo off
setlocal

if not defined CATALINA_HOME (
    if exist "%USERPROFILE%\apache-tomcat-10.1.62\bin\catalina.bat" (
        set "CATALINA_HOME=%USERPROFILE%\apache-tomcat-10.1.62"
    ) else (
        set /p "CATALINA_HOME=Enter your Apache Tomcat 10.1 installation directory: "
    )
)

if not defined CATALINA_HOME (
    echo ERROR: A Tomcat installation directory is required.
    exit /b 1
)

if not exist "%CATALINA_HOME%\bin\catalina.bat" (
    echo ERROR: Could not find "%CATALINA_HOME%\bin\catalina.bat".
    echo Check that CATALINA_HOME points to your Tomcat 10.1 installation.
    exit /b 1
)

if not defined MOVIE_DB_USERNAME (
    echo ERROR: MOVIE_DB_USERNAME is not set.
    echo Set MOVIE_DB_USERNAME and MOVIE_DB_PASSWORD before running this file.
    exit /b 1
)

if not defined MOVIE_DB_PASSWORD (
    echo ERROR: MOVIE_DB_PASSWORD is not set.
    echo Set MOVIE_DB_USERNAME and MOVIE_DB_PASSWORD before running this file.
    exit /b 1
)

where mvn >nul 2>nul
if errorlevel 1 (
    echo ERROR: Maven was not found on PATH.
    exit /b 1
)

if not defined CATALINA_BASE set "CATALINA_BASE=%CATALINA_HOME%"
pushd "%~dp0"
if errorlevel 1 (
    echo ERROR: Could not open the project directory.
    exit /b 1
)

echo Building the frontend WAR...
call mvn package
if errorlevel 1 (
    echo ERROR: Maven build failed.
    popd
    exit /b 1
)

if not exist "target\movie-management.war" (
    echo ERROR: The build did not produce target\movie-management.war.
    popd
    exit /b 1
)

echo Deploying the frontend to Tomcat...
copy /Y "target\movie-management.war" "%CATALINA_HOME%\webapps\movie-management.war" >nul
if errorlevel 1 (
    echo ERROR: Could not copy the WAR into Tomcat's webapps directory.
    echo Check that the Tomcat installation is writable and not locking the WAR.
    popd
    exit /b 1
)
popd

netstat -ano | findstr ":8080" | findstr "LISTENING" >nul
if errorlevel 1 (
    echo Starting Tomcat. Keep its window open while using the app.
    start "Movie Management Tomcat" "%CATALINA_HOME%\bin\catalina.bat" run
) else (
    echo Tomcat is already listening on port 8080; reusing the existing server.
)

echo Waiting for the frontend to deploy...
for /L %%i in (1,1,30) do (
    call :check_frontend
    if not errorlevel 1 goto frontend_ready
    timeout /t 2 /nobreak >nul
)
echo ERROR: The frontend did not become available at http://localhost:8080/movie-management/.
echo Check Tomcat logs in "%CATALINA_HOME%\logs".
exit /b 1

:frontend_ready
start "" "http://localhost:8080/movie-management/"
echo Frontend URL: http://localhost:8080/movie-management/
endlocal
exit /b 0

:check_frontend
powershell -NoProfile -Command "try { $r = Invoke-WebRequest -UseBasicParsing -Uri 'http://localhost:8080/movie-management/' -TimeoutSec 3; if ($r.StatusCode -lt 400) { exit 0 } } catch { if ($_.Exception.Response -and [int]$_.Exception.Response.StatusCode -lt 400) { exit 0 } }; exit 1" >nul 2>nul
exit /b %errorlevel%
