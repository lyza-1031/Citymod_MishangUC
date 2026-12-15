@echo off
setlocal
set "LOCAL_GRADLE=E:\workspace\.gradle-cmcompat\wrapper\dists\gradle-8.11.1-bin\bpt9gzteqjrbo1mjrsomdt32c\gradle-8.11.1\bin\gradle.bat"
set "GRADLE_EXE=gradlew.bat"
if exist "%LOCAL_GRADLE%" set "GRADLE_EXE=%LOCAL_GRADLE%"
call "%GRADLE_EXE%" runclient-1.21.1
