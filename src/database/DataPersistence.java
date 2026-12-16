package database;

import model.Recipe;
import model.UserSession;
import java.io.*;
import java.util.*;

public class DataPersistence {
    private static final String DATA_DIR = "data";
    private static final String RECIPES_FILE = DATA_DIR + File.separator + "recipes.dat";
    private static final String USERS_FILE = DATA_DIR + File.separator + "users.properties";

    static {
        new File(DATA_DIR).mkdirs();
        initializeFiles();
    }

    private static void initializeFiles() {
        try {
            // Create recipes file if missing
            if (!new File(RECIPES_FILE).exists()) {
                saveRecipesToFile(new ArrayList<>());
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
            System.err.println("❌ Error initializing data files: " + e.getMessage());
        }
    }

    // RECIPES OPERATIONS - Using Java Serialization
    public static List<Recipe> loadRecipes() {
        List<Recipe> recipes = new ArrayList<>();
        try {
            File file = new File(RECIPES_FILE);
            if (file.exists() && file.length() > 0) {
                try (ObjectInputStream ois = new ObjectInputStream(new FileInputStream(file))) {
                    recipes = (List<Recipe>) ois.readObject();
                }
            }
            System.out.println("✅ Recipes loaded: " + recipes.size());
        } catch (Exception e) {
            System.err.println("❌ Error loading recipes: " + e.getMessage());
            recipes = new ArrayList<>();
        }
        return recipes;
    }

    private static void saveRecipesToFile(List<Recipe> recipes) {
        try {
            try (ObjectOutputStream oos = new ObjectOutputStream(new FileOutputStream(RECIPES_FILE))) {
                oos.writeObject(recipes);
            }
        } catch (IOException e) {
            System.err.println("❌ Error saving recipes: " + e.getMessage());
        }
    }

    public static boolean addRecipe(Recipe recipe) {
        try {
            List<Recipe> recipes = loadRecipes();
            recipes.add(recipe);
            saveRecipesToFile(recipes);
            System.out.println("✅ Recipe added: " + recipe.name);
            return true;
        } catch (Exception e) {
            System.err.println("❌ Error adding recipe: " + e.getMessage());
            return false;
        }
    }

    public static boolean updateRecipe(Recipe recipe) {
        try {
            List<Recipe> recipes = loadRecipes();
            for (int i = 0; i < recipes.size(); i++) {
                if (recipes.get(i).id.equals(recipe.id)) {
                    recipes.set(i, recipe);
                    saveRecipesToFile(recipes);
                    System.out.println("✅ Recipe updated: " + recipe.name);
                    return true;
                }
            }
        } catch (Exception e) {
            System.err.println("❌ Error updating recipe: " + e.getMessage());
        }
        return false;
    }

    public static boolean deleteRecipe(String recipeId) {
        try {
            List<Recipe> recipes = loadRecipes();
            for (int i = 0; i < recipes.size(); i++) {
                if (recipes.get(i).id.equals(recipeId)) {
                    recipes.remove(i);
                    saveRecipesToFile(recipes);
                    System.out.println("✅ Recipe deleted: " + recipeId);
                    return true;
                }
            }
        } catch (Exception e) {
            System.err.println("❌ Error deleting recipe: " + e.getMessage());
        }
        return false;
    }

    public static boolean updateFavorite(String recipeId, boolean isFavorite) {
        try {
            List<Recipe> recipes = loadRecipes();
            for (Recipe recipe : recipes) {
                if (recipe.id.equals(recipeId)) {
                    recipe.isFavorite = isFavorite;
                    saveRecipesToFile(recipes);
                    return true;
                }
            }
        } catch (Exception e) {
            System.err.println("❌ Error updating favorite: " + e.getMessage());
        }
        return false;
    }

    // USER OPERATIONS
    public static Optional<UserSession.Role> validateUser(String userId, String password) {
        try {
            Properties users = new Properties();
            try (FileInputStream fis = new FileInputStream(USERS_FILE)) {
                users.load(fis);
            }

            if (users.containsKey(userId)) {
                String stored = users.getProperty(userId);
                String[] parts = stored.split(":");
                if (parts.length == 2 && parts[0].equals(password)) {
                    return Optional.of(UserSession.Role.valueOf(parts[1]));
                }
            }
        } catch (Exception e) {
            System.err.println("❌ Error validating user: " + e.getMessage());
        }
        return Optional.empty();
    }
}
