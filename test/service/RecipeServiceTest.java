package service;

import model.Recipe;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;

/**
 * Standalone unit tests for RecipeService (no external test framework required).
 */
public class RecipeServiceTest {

    public static void main(String[] args) {
        testMinimumRatingFilter();
        testNullSafeSearch();
        testFilterAndSortByCalories();
        System.out.println("RecipeServiceTest: ALL PASSED");
    }

    private static void testMinimumRatingFilter() {
        RecipeService service = new RecipeService();
        List<Recipe> fourPlus = service.filterAndSortRecipes(
                Collections.<String>emptyList(),
                Collections.<String>emptyList(),
                Collections.<String>emptyList(),
                Collections.<String>emptyList(),
                Collections.singletonList("4"),
                "Rating (High to Low)");

        if (fourPlus.isEmpty()) {
            throw new AssertionError("Expected seeded recipes with rating >= 4");
        }
        for (Recipe r : fourPlus) {
            if (r.rating < 4) {
                throw new AssertionError("Recipe " + r.name + " has rating < 4: " + r.rating);
            }
        }
    }

    private static void testNullSafeSearch() {
        RecipeService service = new RecipeService();
        List<Recipe> all = service.searchRecipes(null);
        if (all.size() != service.getAllRecipes().size()) {
            throw new AssertionError("Null search query should return all recipes");
        }
        List<Recipe> dosaResults = service.searchRecipes("dosa");
        boolean foundDosa = dosaResults.stream().anyMatch(r -> r.name != null && r.name.contains("Dosa"));
        if (!foundDosa) {
            throw new AssertionError("Expected 'dosa' search to match Masala Dosa");
        }
    }

    private static void testFilterAndSortByCalories() {
        RecipeService service = new RecipeService();
        List<Recipe> breakfast = service.filterAndSortRecipes(
                Arrays.asList("Breakfast"),
                Collections.<String>emptyList(),
                Collections.<String>emptyList(),
                Collections.<String>emptyList(),
                Collections.<String>emptyList(),
                "Calories (Low to High)");

        for (int i = 1; i < breakfast.size(); i++) {
            if (breakfast.get(i).calories < breakfast.get(i - 1).calories) {
                throw new AssertionError("Recipes not sorted ascending by calories");
            }
        }
    }
}
