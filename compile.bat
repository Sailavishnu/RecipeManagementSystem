@echo off
REM Batch script to compile Recipe Management System
REM This script compiles all Java files into the bin directory

echo Compiling Recipe Management System...
echo.

if not exist bin (
    echo Creating bin directory...
    mkdir bin
)

cd /d %~dp0

echo Compiling Java files...
javac -encoding UTF-8 -d bin -source 8 -target 8 ^
  src/main/RecipeApp.java ^
  src/model/Recipe.java ^
  src/model/UserSession.java ^
  src/service/RecipeService.java ^
  src/service/AuthenticationService.java ^
  src/service/BackupService.java ^
  src/database/DataPersistence.java ^
  src/database/SampleRecipeSeeder.java ^
  src/util/ThemeManager.java ^
  src/util/Logger.java ^
  src/ui/component/RoundedPanel.java ^
  src/ui/component/RecipeCard.java ^
  src/ui/panel/SidebarPanel.java ^
  src/ui/panel/MainContentPanel.java ^
  src/ui/panel/FilterPanel.java ^
  src/ui/panel/EditRecipePanel.java ^
  src/ui/panel/RecipeListPanel.java ^
  src/ui/panel/UserProfilePanel.java ^
  src/ui/dialog/LoginDialog.java ^
  src/ui/dialog/RecipeDetailDialog.java ^
  src/ui/dialog/RecipeEditorDialog.java

if %ERRORLEVEL% equ 0 (
    echo.
    echo ✓ Compilation successful!
    echo.
    echo Next step: Run the application with 'run.bat'
) else (
    echo.
    echo ✗ Compilation failed! Check errors above.
)

pause
