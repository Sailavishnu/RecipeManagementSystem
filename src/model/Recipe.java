package model;

import java.io.Serializable;

public class Recipe implements Serializable {
    private static final long serialVersionUID = 1L;
    public String id;
    public String name;
    public String type;
    public String category;
    public String taste;
    public String ageSuitability;
    public String imageUrl;
    public String detailImageUrl1;
    public String detailImageUrl2;
    public String ingredients;
    public String steps;
    public String preparationTime;
    public String cookingTime;
    public String servings;
    public int rating;
    public boolean isFavorite;

    public int calories;
    public int protein;
    public int carbs;
    public int fiber;
    public int fat;
    public String healthSuggestion;

    public Recipe(String id, String name, String type, String category, String taste, String ageSuitability,
            String imageUrl, String detailImageUrl1, String detailImageUrl2, String ingredients,
            String steps, String preparationTime, String cookingTime, String servings, int rating,
            int calories, int protein, int carbs, int fiber, int fat, String healthSuggestion) {
        this.id = id;
        this.name = name;
        this.type = type;
        this.category = category;
        this.taste = taste;
        this.ageSuitability = ageSuitability;
        this.imageUrl = imageUrl;
        this.detailImageUrl1 = detailImageUrl1;
        this.detailImageUrl2 = detailImageUrl2;
        this.ingredients = ingredients;
        this.steps = steps;
        this.preparationTime = preparationTime;
        this.cookingTime = cookingTime;
        this.servings = servings;
        this.rating = rating;
        this.isFavorite = false;
        this.calories = calories;
        this.protein = protein;
        this.carbs = carbs;
        this.fiber = fiber;
        this.fat = fat;
        this.healthSuggestion = healthSuggestion;
    }

    public Recipe(Recipe other) {
        this.id = other.id;
        this.name = other.name;
        this.type = other.type;
        this.category = other.category;
        this.taste = other.taste;
        this.ageSuitability = other.ageSuitability;
        this.imageUrl = other.imageUrl;
        this.detailImageUrl1 = other.detailImageUrl1;
        this.detailImageUrl2 = other.detailImageUrl2;
        this.ingredients = other.ingredients;
        this.steps = other.steps;
        this.preparationTime = other.preparationTime;
        this.cookingTime = other.cookingTime;
        this.servings = other.servings;
        this.rating = other.rating;
        this.isFavorite = other.isFavorite;

        this.calories = other.calories;
        this.protein = other.protein;
        this.carbs = other.carbs;
        this.fiber = other.fiber;
        this.fat = other.fat;
        this.healthSuggestion = other.healthSuggestion;
    }

    public String getNutritionalInfoDisplay() {
        return String.format("%d Cal | P:%dg | C:%dg", calories, protein, carbs);
    }

    public String toTextFormat() {
        return String.format(
                "NAME:%s\nTYPE:%s\nCATEGORY:%s\nTASTE:%s\nAGE:%s\nPREP_TIME:%s\nCOOK_TIME:%s\nSERVINGS:%s\nCALORIES:%d\nPROTEIN:%d\nCARBS:%d\nFIBER:%d\nFAT:%d\nHEALTH_SUGGESTION:%s\nRATING:%d\nINGREDIENTS:%s\nSTEPS:%s",
                safeStr(name), safeStr(type), safeStr(category), safeStr(taste), safeStr(ageSuitability),
                safeStr(preparationTime), safeStr(cookingTime), safeStr(servings),
                calories, protein, carbs, fiber, fat, safeStr(healthSuggestion),
                rating,
                safeStr(ingredients).replace("\n", "|"),
                safeStr(steps).replace("\n", "|"));
    }

    private String safeStr(String value) {
        return value != null ? value : "";
    }
}
