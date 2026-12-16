package service;

import database.DataPersistence;
import model.Recipe;
import util.Logger;

import java.io.*;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Exports and imports recipe collections to/from portable UTF-8 backup files.
 */
public class BackupService {
    private static final String BLOCK_START = "===RECIPE===";
    private static final String BLOCK_END = "===END===";

    public boolean exportRecipes(List<Recipe> recipes, File destinationFile) {
        if (recipes == null || destinationFile == null) {
            return false;
        }
        try {
            File parent = destinationFile.getParentFile();
            if (parent != null && !parent.exists()) {
                parent.mkdirs();
            }
            try (BufferedWriter writer = new BufferedWriter(
                    new OutputStreamWriter(new FileOutputStream(destinationFile), StandardCharsets.UTF_8))) {
                for (Recipe recipe : recipes) {
                    writer.write(BLOCK_START);
                    writer.newLine();
                    writeField(writer, "ID", recipe.id);
                    writeField(writer, "FAVORITE", String.valueOf(recipe.isFavorite));
                    writeField(writer, "IMAGE_URL", recipe.imageUrl);
                    writeField(writer, "DETAIL_IMAGE_1", recipe.detailImageUrl1);
                    writeField(writer, "DETAIL_IMAGE_2", recipe.detailImageUrl2);
                    writer.write(recipe.toTextFormat());
                    writer.newLine();
                    writer.write(BLOCK_END);
                    writer.newLine();
                }
            }
            Logger.info("Exported " + recipes.size() + " recipes to " + destinationFile.getAbsolutePath());
            return true;
        } catch (IOException e) {
            Logger.error("Failed to export recipe backup", e);
            return false;
        }
    }

    public List<Recipe> parseBackup(File sourceFile) throws IOException {
        List<Recipe> imported = new ArrayList<>();
        Map<String, String> fields = null;

        try (BufferedReader reader = new BufferedReader(
                new InputStreamReader(new FileInputStream(sourceFile), StandardCharsets.UTF_8))) {
            String line;
            while ((line = reader.readLine()) != null) {
                if (BLOCK_START.equals(line)) {
                    fields = new HashMap<>();
                } else if (BLOCK_END.equals(line)) {
                    if (fields != null && fields.containsKey("NAME")) {
                        imported.add(buildRecipe(fields));
                    }
                    fields = null;
                } else if (fields != null) {
                    int idx = line.indexOf(':');
                    if (idx > 0) {
                        String key = line.substring(0, idx).trim();
                        String value = line.substring(idx + 1);
                        fields.put(key, value);
                    }
                }
            }
        }
        return imported;
    }

    public int importAndSaveBackup(File sourceFile) throws IOException {
        List<Recipe> imported = parseBackup(sourceFile);
        if (imported.isEmpty()) {
            return 0;
        }
        if (DataPersistence.saveAllRecipes(imported)) {
            Logger.info("Imported " + imported.size() + " recipes from " + sourceFile.getAbsolutePath());
            return imported.size();
        }
        throw new IOException(DataPersistence.getLastError());
    }

    private void writeField(BufferedWriter writer, String key, String value) throws IOException {
        writer.write(key + ":" + (value != null ? value.replace("\n", " ") : ""));
        writer.newLine();
    }

    private Recipe buildRecipe(Map<String, String> fields) {
        String ingredients = fields.getOrDefault("INGREDIENTS", "").replace("|", "\n");
        String steps = fields.getOrDefault("STEPS", "").replace("|", "\n");

        Recipe recipe = new Recipe(
                fields.getOrDefault("ID", "r1"),
                fields.getOrDefault("NAME", "Untitled Recipe"),
                fields.getOrDefault("TYPE", "Dinner"),
                fields.getOrDefault("CATEGORY", "South Indian"),
                fields.getOrDefault("TASTE", "Neutral"),
                fields.getOrDefault("AGE", "Aged"),
                fields.getOrDefault("IMAGE_URL", ""),
                fields.getOrDefault("DETAIL_IMAGE_1", ""),
                fields.getOrDefault("DETAIL_IMAGE_2", ""),
                ingredients,
                steps,
                fields.getOrDefault("PREP_TIME", "10 mins"),
                fields.getOrDefault("COOK_TIME", "15 mins"),
                fields.getOrDefault("SERVINGS", "2"),
                parseIntSafe(fields.get("RATING"), 4),
                parseIntSafe(fields.get("CALORIES"), 0),
                parseIntSafe(fields.get("PROTEIN"), 0),
                parseIntSafe(fields.get("CARBS"), 0),
                parseIntSafe(fields.get("FIBER"), 0),
                parseIntSafe(fields.get("FAT"), 0),
                fields.getOrDefault("HEALTH_SUGGESTION", "")
        );
        recipe.isFavorite = Boolean.parseBoolean(fields.getOrDefault("FAVORITE", "false"));
        return recipe;
    }

    private int parseIntSafe(String raw, int fallback) {
        if (raw == null || raw.trim().isEmpty()) {
            return fallback;
        }
        try {
            return Integer.parseInt(raw.trim());
        } catch (NumberFormatException e) {
            return fallback;
        }
    }
}
