package service;

import model.Recipe;
import database.DataPersistence;
import java.util.*;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.stream.Collectors;
import java.util.function.Predicate;

public class RecipeService {
    private final Map<String, Recipe> recipes = new HashMap<>();
    private final AtomicInteger recipeIdCounter = new AtomicInteger(22);

    public RecipeService() {
        loadInitialData();
    }

    public void loadInitialData() {
        List<Recipe> dbRecipes = DataPersistence.loadRecipes();
        recipes.clear();
        int maxId = 0;
        for (Recipe recipe : dbRecipes) {
            if (recipe == null || recipe.id == null) {
                continue;
            }
            recipes.put(recipe.id, recipe);
            if (recipe.id.length() > 1) {
                try {
                    int idNum = Integer.parseInt(recipe.id.substring(1));
                    if (idNum > maxId) {
                        maxId = idNum;
                    }
                } catch (NumberFormatException ignored) {
                }
            }
        }
        recipeIdCounter.set(maxId + 1);
    }

    private void setPlaceholders(Recipe recipe) {
        String safeName = recipe.name != null ? recipe.name.trim() : "Recipe";
        if (recipe.ingredients == null || recipe.ingredients.equals("...")) {
            recipe.ingredients = "Placeholder ingredients for " + safeName;
        }
        if (recipe.steps == null || recipe.steps.equals("...")) {
            recipe.steps = "Placeholder steps for " + safeName;
        }

        String initial = safeName.isEmpty() ? "R" : safeName.substring(0, 1).toUpperCase();
        String idNum = (recipe.id != null && recipe.id.length() > 1) ? recipe.id.substring(1) : "0";

        if (recipe.imageUrl == null || recipe.imageUrl.isEmpty() || recipe.imageUrl.equals(initial)) {
            recipe.imageUrl = initial + idNum;
        }
        if (recipe.detailImageUrl1 == null || recipe.detailImageUrl1.isEmpty()
                || recipe.detailImageUrl1.equals(initial + "a")) {
            recipe.detailImageUrl1 = recipe.imageUrl + "a";
        }
        if (recipe.detailImageUrl2 == null || recipe.detailImageUrl2.isEmpty()
                || recipe.detailImageUrl2.equals(initial + "b")) {
            recipe.detailImageUrl2 = recipe.imageUrl + "b";
        }
    }

    public boolean addNewRecipe(Recipe recipe) {
        String newId = "r" + recipeIdCounter.getAndIncrement();
        recipe.id = newId;

        setPlaceholders(recipe);

        if (DataPersistence.addRecipe(recipe)) {
            recipes.put(newId, recipe);
            return true;
        }
        return false;
    }

    public boolean updateRecipe(Recipe updatedRecipe) {
        if (DataPersistence.updateRecipe(updatedRecipe)) {
            recipes.put(updatedRecipe.id, updatedRecipe);
            return true;
        }
        return false;
    }

    public boolean deleteRecipe(String recipeId) {
        if (DataPersistence.deleteRecipe(recipeId)) {
            recipes.remove(recipeId);
            return true;
        }
        return false;
    }

    public String getLastError() {
        String err = DataPersistence.getLastError();
        return (err == null || err.isEmpty()) ? "Unable to complete storage operation." : err;
    }

    public List<Recipe> getAllRecipes() {
        return new ArrayList<>(recipes.values());
    }

    public Recipe getRecipeById(String id) {
        return recipes.get(id);
    }

    public boolean toggleFavorite(String recipeId) {
        Recipe recipe = recipes.get(recipeId);
        if (recipe != null) {
            boolean newState = !recipe.isFavorite;
            if (DataPersistence.updateFavorite(recipeId, newState)) {
                recipe.isFavorite = newState;
                return true;
            }
        }
        return false;
    }

    public List<Recipe> getFavoriteRecipes() {
        return recipes.values().stream()
                .filter(recipe -> recipe.isFavorite)
                .collect(Collectors.toList());
    }

    public List<Recipe> filterAndSortRecipes(List<String> types, List<String> tastes, List<String> ages,
            List<String> categories, List<String> ratings, String sortBy) {
        Predicate<Recipe> predicate = recipe -> true;

        if (types != null && !types.isEmpty()) {
            predicate = predicate.and(recipe -> types.contains(recipe.type));
        }
        if (tastes != null && !tastes.isEmpty()) {
            predicate = predicate.and(recipe -> tastes.contains(recipe.taste));
        }
        if (ages != null && !ages.isEmpty()) {
            predicate = predicate.and(recipe -> ages.contains(recipe.ageSuitability));
        }
        if (categories != null && !categories.isEmpty()) {
            predicate = predicate.and(recipe -> categories.contains(recipe.category));
        }

        if (ratings != null && !ratings.isEmpty()) {
            try {
                int minRating = Integer.parseInt(ratings.get(0));
                predicate = predicate.and(recipe -> recipe.rating >= minRating);
            } catch (NumberFormatException e) {
                // Ignore invalid rating filter values
            }
        }

        List<Recipe> filtered = recipes.values().stream()
                .filter(predicate)
                .collect(Collectors.toList());

        String safeSort = sortBy != null ? sortBy : "";
        Comparator<Recipe> comparator;

        switch (safeSort) {
            case "Rating (High to Low)":
                comparator = Comparator.comparingInt((Recipe r) -> r.rating).reversed();
                break;
            case "Calories (Low to High)":
                comparator = Comparator.comparingInt((Recipe r) -> r.calories);
                break;
            case "Protein (High to Low)":
                comparator = Comparator.comparingInt((Recipe r) -> r.protein).reversed();
                break;
            case "Carbs (Low to High)":
                comparator = Comparator.comparingInt((Recipe r) -> r.carbs);
                break;
            case "Fiber (High to Low)":
                comparator = Comparator.comparingInt((Recipe r) -> r.fiber).reversed();
                break;
            default:
                comparator = Comparator.comparing(r -> r.name != null ? r.name : "", String.CASE_INSENSITIVE_ORDER);
                break;
        }

        filtered.sort(comparator);
        return filtered;
    }

    public List<Recipe> searchRecipes(String query) {
        if (query == null || query.trim().isEmpty()) {
            return getAllRecipes();
        }
        String lowerCaseQuery = query.trim().toLowerCase();
        return recipes.values().stream()
                .filter(recipe -> containsIgnoreCase(recipe.name, lowerCaseQuery) ||
                        containsIgnoreCase(recipe.type, lowerCaseQuery) ||
                        containsIgnoreCase(recipe.category, lowerCaseQuery) ||
                        containsIgnoreCase(recipe.ingredients, lowerCaseQuery))
                .collect(Collectors.toList());
    }

    private boolean containsIgnoreCase(String value, String lowerCaseQuery) {
        return value != null && value.toLowerCase().contains(lowerCaseQuery);
    }
}
