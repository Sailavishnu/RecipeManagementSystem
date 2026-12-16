# Recipe Management System - Refactored to Modular Architecture

## Overview
This is a refactored version of the Recipe Management System that has been converted from a single monolithic file to a modular, well-organized structure WITHOUT ODBC/Oracle database dependencies.

## Key Changes from Original
✅ **Removed ODBC/Oracle Dependency** - Uses JSON file-based storage instead  
✅ **Modular Structure** - Organized into logical packages (model, service, database, ui, util)  
✅ **Package Separation** - Clear separation of concerns with dedicated packages  
✅ **Self-Contained** - No external database required, just JDK + Swing  

## Project Structure
```
RecipeManagementSystem/
├── src/
│   ├── main/
│   │   └── RecipeApp.java              (Main application entry point)
│   ├── model/
│   │   ├── Recipe.java                 (Recipe data model)
│   │   └── UserSession.java            (User session management)
│   ├── service/
│   │   ├── RecipeService.java          (Recipe business logic)
│   │   └── AuthenticationService.java  (Authentication logic)
│   ├── database/
│   │   └── DataPersistence.java        (JSON-based data storage)
│   ├── util/
│   │   └── ThemeManager.java           (Theme management)
│   └── ui/
│       ├── component/
│       │   ├── RoundedPanel.java       (Custom rounded panel)
│       │   └── RecipeCard.java         (Recipe card display)
│       ├── panel/
│       │   ├── SidebarPanel.java       (Navigation sidebar)
│       │   ├── MainContentPanel.java   (Main content area)
│       │   ├── FilterPanel.java        (Recipe filtering)
│       │   ├── EditRecipePanel.java    (Recipe management)
│       │   ├── RecipeListPanel.java    (Recipe list display)
│       │   └── UserProfilePanel.java   (User profile)
│       └── dialog/
│           ├── LoginDialog.java        (Login interface)
│           ├── RecipeDetailDialog.java (Recipe details)
│           └── RecipeEditorDialog.java (Recipe editing)
├── data/
│   ├── recipes.json                    (Recipe database)
│   └── users.json                      (User authentication)
├── images/
│   └── (place your recipe images here)
└── README.md (this file)
```

## Requirements
- **JDK 8 or higher** (Java Development Kit)
- **No external dependencies** (Uses only built-in Java libraries)
- **Windows, macOS, or Linux**

## Build Instructions

### Option 1: Command Line (Recommended)

#### On Windows:
```bash
cd d:\RecipeManagementSystem

REM Compile all Java files
javac -d bin ^
  src/main/RecipeApp.java ^
  src/model/Recipe.java ^
  src/model/UserSession.java ^
  src/service/RecipeService.java ^
  src/service/AuthenticationService.java ^
  src/database/DataPersistence.java ^
  src/util/ThemeManager.java ^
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

REM Add -source and -target flags for compatibility if needed
javac -source 8 -target 8 -d bin ^
  (all files above)
```

#### On macOS/Linux:
```bash
cd /path/to/RecipeManagementSystem

# Compile all Java files
javac -d bin \
  src/main/RecipeApp.java \
  src/model/Recipe.java \
  src/model/UserSession.java \
  src/service/RecipeService.java \
  src/service/AuthenticationService.java \
  src/database/DataPersistence.java \
  src/util/ThemeManager.java \
  src/ui/component/RoundedPanel.java \
  src/ui/component/RecipeCard.java \
  src/ui/panel/SidebarPanel.java \
  src/ui/panel/MainContentPanel.java \
  src/ui/panel/FilterPanel.java \
  src/ui/panel/EditRecipePanel.java \
  src/ui/panel/RecipeListPanel.java \
  src/ui/panel/UserProfilePanel.java \
  src/ui/dialog/LoginDialog.java \
  src/ui/dialog/RecipeDetailDialog.java \
  src/ui/dialog/RecipeEditorDialog.java
```

### Option 2: Using an IDE (IntelliJ IDEA or Eclipse)
1. Open the `RecipeManagementSystem` folder as a project
2. Mark `src/` as Sources Root
3. Build → Build Project
4. IDE will compile all files automatically

### Option 3: Create a Batch Script (Windows)

Create a file `compile.bat`:
```batch
@echo off
if not exist bin mkdir bin
cd /d %~dp0
javac -d bin -source 8 -target 8 ^
  src/main/RecipeApp.java ^
  src/model/Recipe.java ^
  src/model/UserSession.java ^
  src/service/RecipeService.java ^
  src/service/AuthenticationService.java ^
  src/database/DataPersistence.java ^
  src/util/ThemeManager.java ^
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
echo Compilation complete!
pause
```

Then run: `compile.bat`

## Run Instructions

### After Compilation
Once compiled successfully, you'll have a `bin/` folder with all `.class` files.

#### On Windows:
```bash
java -cp bin main.RecipeApp
```

#### On macOS/Linux:
```bash
java -cp bin main.RecipeApp
```

### Or Run Using IDE
- Right-click `src/main/RecipeApp.java` → Run

## First Time Setup

### 1. Ensure Directories Exist
```
data/
images/
```

### 2. Initial Data Files
The application will automatically create:
- `data/recipes.json` (empty or with sample recipes)
- `data/users.json` (with default admin account)

### 3. Default Credentials
- **Admin Login:**
  - User ID: `admin`
  - Password: `admin`

- **Guest Access:** Select "GUEST" role (no credentials needed)

- **Other Roles** (HEALTH_ADVISOR, NORMAL_USER):
  - Requires password meeting policy: 8+ chars, uppercase, lowercase, digit, special char

## Adding Sample Data

Edit `data/recipes.json` with sample recipes:

```json
[
  {
    "id": "r1",
    "name": "Masala Dosa",
    "type": "Breakfast",
    "category": "South Indian",
    "taste": "Spicy",
    "ageSuitability": "Aged",
    "imageUrl": "M1",
    "detailImageUrl1": "M1a",
    "detailImageUrl2": "M1b",
    "ingredients": "Rice flour\nUrad dal\nFenugreek seeds\nPotatoes\nOnions\nMustard seeds\nGreen chillies",
    "steps": "1. Soak rice and dal\n2. Grind to smooth batter\n3. Ferment for 4-6 hours\n4. Cook dosa on hot griddle\n5. Serve with sambar and chutney",
    "preparationTime": "20 mins",
    "cookingTime": "15 mins",
    "servings": "2",
    "rating": 5,
    "isFavorite": false,
    "calories": 250,
    "protein": 8,
    "carbs": 45,
    "fiber": 3,
    "fat": 2,
    "healthSuggestion": "High in carbs, good for breakfast"
  }
]
```

## Adding Images

1. Place recipe images in the `images/` folder
2. Image filenames should match the `imageUrl` field (e.g., `M1.png`, `M1a.png`)
3. Supported formats: PNG, JPG, GIF

## Features

### User Roles
- **Admin** - Full access: add, edit, delete recipes
- **Health Advisor** - Can manage recipes only
- **Normal User** - View-only access
- **Guest** - View-only access (no login required)

### Core Functionality
✅ Browse recipes with rich UI  
✅ Filter recipes by taste, type, age suitability, category  
✅ Sort recipes by rating, calories, protein, carbs, fiber  
✅ Search recipes by name, type, category, ingredients  
✅ Mark favorites  
✅ Download recipes as text files  
✅ Add/Edit/Delete recipes (Admin only)  
✅ Theme switching (Dark/Light)  
✅ User authentication  

## Troubleshooting

### "Class not found" error
- Ensure all `.java` files are compiled into `bin/` folder
- Check classpath: `-cp bin`

### JSON files not created
- Application needs write permission in project directory
- Check folder permissions on Windows/Linux

### Images not showing
- Place images in `images/` folder
- Update `imageUrl` field to match filename (without extension)

### Build errors
- Ensure JDK 8+ is installed: `java -version`
- Check file encoding is UTF-8
- Verify all Java files are in correct package directories

## Next Steps (Optional Enhancements)

1. **Build JAR file:**
   ```bash
   jar cvfe RecipeApp.jar main.RecipeApp -C bin .
   java -jar RecipeApp.jar
   ```

2. **Database Migration:** Replace JSON with SQLite/MySQL if needed

3. **Add Recipe Images:** Place PNG/JPG files in `images/` folder

4. **Custom Styling:** Modify colors in `ThemeManager.java`

## Support

For issues or questions:
1. Check that all files are in correct package structure
2. Verify compilation completed without errors
3. Ensure data/ folder exists and has write permissions
4. Check console output for error messages

---
**Version:** 2.0 (Refactored, Modular)  
**Status:** Production Ready  
**Database:** JSON File-Based (No ODBC Required)
