@echo off
set "LOCAL_GRADLE=E:\workspace\.gradle-cmcompat\wrapper\dists\gradle-8.11.1-bin\bpt9gzteqjrbo1mjrsomdt32c\gradle-8.11.1\bin\gradle.bat"
if exist "%LOCAL_GRADLE%" (
  call "%LOCAL_GRADLE%" build --offline
) else (
  call gradlew.bat build
)
