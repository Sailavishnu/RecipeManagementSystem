@echo off
cd /d %~dp0
call compile.bat
if %ERRORLEVEL% neq 0 exit /b %ERRORLEVEL%

echo Compiling unit tests...
javac -encoding UTF-8 -cp bin -d bin -source 8 -target 8 ^
  test/service/RecipeServiceTest.java ^
  test/service/AuthenticationServiceTest.java

if %ERRORLEVEL% neq 0 (
    echo Test compilation failed!
    exit /b 1
)

echo Running unit tests...
java -cp bin service.RecipeServiceTest
if %ERRORLEVEL% neq 0 exit /b %ERRORLEVEL%

java -cp bin service.AuthenticationServiceTest
if %ERRORLEVEL% neq 0 exit /b %ERRORLEVEL%

echo All tests passed!
