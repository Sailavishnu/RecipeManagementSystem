package database;

import model.Recipe;
import model.UserSession;
import util.Logger;

import java.io.*;
import java.nio.file.Files;
import java.nio.file.StandardCopyOption;
import java.util.*;

public class DataPersistence {
    private static final String DATA_DIR = "data";
    private static final String RECIPES_FILE = DATA_DIR + File.separator + "recipes.dat";
    private static final String USERS_FILE = DATA_DIR + File.separator + "users.properties";
    private static String lastError = "";

    static {
        new File(DATA_DIR).mkdirs();
        initializeFiles();
    }

    public static String getLastError() {
        return lastError;
    }

    private static void setLastError(String message, Throwable error) {
        lastError = message + (error != null && error.getMessage() != null ? ": " + error.getMessage() : "");
        Logger.error(message, error);
    }

    private static void initializeFiles() {
        try {
            new File(DATA_DIR).mkdirs();
            // Create recipes file with sample data if missing or empty
            File recipesFile = new File(RECIPES_FILE);
            if (!recipesFile.exists() || recipesFile.length() == 0) {
                saveRecipesToFile(SampleRecipeSeeder.createDefaultRecipes());
            }
            // Create users file if missing
            if (!new File(USERS_FILE).exists()) {
                Properties users = new Properties();
                users.setProperty("admin", "admin:ADMIN");
                try (FileOutputStream fos = new FileOutputStream(USERS_FILE)) {
                    users.store(fos, "User credentials format: username=password:role");
                }
            }
        } catch (IOException e) {
            setLastError("Error initializing data files", e);
        }
    }

    // RECIPES OPERATIONS - Using Java Serialization
    @SuppressWarnings("unchecked")
    public static List<Recipe> loadRecipes() {
        List<Recipe> recipes = new ArrayList<>();
        lastError = "";
        try {
            File file = new File(RECIPES_FILE);
            if (file.exists() && file.length() > 0) {
                try (ObjectInputStream ois = new ObjectInputStream(new FileInputStream(file))) {
                    Object obj = ois.readObject();
                    if (obj instanceof List<?>) {
                        recipes = (List<Recipe>) obj;
                    }
                }
            }
            if (recipes.isEmpty()) {
                recipes = SampleRecipeSeeder.createDefaultRecipes();
                saveRecipesToFile(recipes);
                Logger.info("Seeded default South Indian recipes: " + recipes.size());
            } else {
                Logger.info("Recipes loaded: " + recipes.size());
            }
        } catch (Exception e) {
            setLastError("Error loading recipes", e);
            recipes = new ArrayList<>();
        }
        return recipes;
    }

    private static void saveRecipesToFile(List<Recipe> recipes) throws IOException {
        new File(DATA_DIR).mkdirs();
        File targetFile = new File(RECIPES_FILE);
        File tempFile = new File(RECIPES_FILE + ".tmp");
        try (ObjectOutputStream oos = new ObjectOutputStream(new FileOutputStream(tempFile))) {
            oos.writeObject(recipes);
        }
        try {
            Files.move(tempFile.toPath(), targetFile.toPath(),
                    StandardCopyOption.REPLACE_EXISTING, StandardCopyOption.ATOMIC_MOVE);
        } catch (IOException atomicEx) {
            Files.move(tempFile.toPath(), targetFile.toPath(), StandardCopyOption.REPLACE_EXISTING);
        }
    }

    public static boolean saveAllRecipes(List<Recipe> recipes) {
        lastError = "";
        try {
            saveRecipesToFile(recipes != null ? recipes : new ArrayList<Recipe>());
            return true;
        } catch (IOException e) {
            setLastError("Error saving recipes", e);
            return false;
        }
    }

    public static boolean addRecipe(Recipe recipe) {
        lastError = "";
        try {
            List<Recipe> recipes = loadRecipes();
            recipes.add(recipe);
            saveRecipesToFile(recipes);
            Logger.info("Recipe added: " + recipe.name);
            return true;
        } catch (Exception e) {
            setLastError("Error adding recipe", e);
            return false;
        }
    }

    public static boolean updateRecipe(Recipe recipe) {
        lastError = "";
        try {
            List<Recipe> recipes = loadRecipes();
            for (int i = 0; i < recipes.size(); i++) {
                if (recipes.get(i).id.equals(recipe.id)) {
                    recipes.set(i, recipe);
                    saveRecipesToFile(recipes);
                    Logger.info("Recipe updated: " + recipe.name);
                    return true;
                }
            }
            setLastError("Recipe not found for update: " + recipe.id, null);
        } catch (Exception e) {
            setLastError("Error updating recipe", e);
        }
        return false;
    }

    public static boolean deleteRecipe(String recipeId) {
        lastError = "";
        try {
            List<Recipe> recipes = loadRecipes();
            for (int i = 0; i < recipes.size(); i++) {
                if (recipes.get(i).id.equals(recipeId)) {
                    recipes.remove(i);
                    saveRecipesToFile(recipes);
                    Logger.info("Recipe deleted: " + recipeId);
                    return true;
                }
            }
            setLastError("Recipe not found for deletion: " + recipeId, null);
        } catch (Exception e) {
            setLastError("Error deleting recipe", e);
        }
        return false;
    }

    public static boolean updateFavorite(String recipeId, boolean isFavorite) {
        lastError = "";
        try {
            List<Recipe> recipes = loadRecipes();
            for (Recipe recipe : recipes) {
                if (recipe.id.equals(recipeId)) {
                    recipe.isFavorite = isFavorite;
                    saveRecipesToFile(recipes);
                    return true;
                }
            }
            setLastError("Recipe not found for favorite update: " + recipeId, null);
        } catch (Exception e) {
            setLastError("Error updating favorite", e);
        }
        return false;
    }

    // USER OPERATIONS
    private static Properties loadUsersProperties() throws IOException {
        Properties users = new Properties();
        File userFile = new File(USERS_FILE);
        if (!userFile.exists()) {
            initializeFiles();
        }
        try (FileInputStream fis = new FileInputStream(userFile)) {
            users.load(fis);
        }
        return users;
    }

    public static boolean userExists(String userId) {
        if (userId == null || userId.trim().isEmpty()) {
            return false;
        }
        try {
            Properties users = loadUsersProperties();
            return users.containsKey(userId.trim());
        } catch (Exception e) {
            setLastError("Error checking user existence", e);
            return false;
        }
    }

    public static boolean registerUser(String userId, String password, UserSession.Role role) {
        lastError = "";
        if (userId == null || userId.trim().isEmpty() || password == null || role == null) {
            return false;
        }
        try {
            Properties users = loadUsersProperties();
            String trimmedId = userId.trim();
            if (users.containsKey(trimmedId)) {
                return false;
            }
            users.setProperty(trimmedId, password + ":" + role.name());
            try (FileOutputStream fos = new FileOutputStream(USERS_FILE)) {
                users.store(fos, "User credentials format: username=password:role");
            }
            Logger.info("Registered user: " + trimmedId + " (" + role.name() + ")");
            return true;
        } catch (Exception e) {
            setLastError("Error registering user", e);
            return false;
        }
    }

    public static Optional<UserSession.Role> validateUser(String userId, String password) {
        lastError = "";
        if (userId == null || password == null) {
            return Optional.empty();
        }
        try {
            Properties users = loadUsersProperties();
            String trimmedId = userId.trim();
            if (users.containsKey(trimmedId)) {
                String stored = users.getProperty(trimmedId);
                String[] parts = stored.split(":", 2);
                if (parts.length == 2 && parts[0].equals(password)) {
                    return Optional.of(UserSession.Role.valueOf(parts[1]));
                }
            }
        } catch (Exception e) {
            setLastError("Error validating user", e);
        }
        return Optional.empty();
    }
}
