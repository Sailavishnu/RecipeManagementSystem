package database;

import model.Recipe;

import java.util.ArrayList;
import java.util.List;

/**
 * Provides default South Indian recipes for first-time initialization when the recipe store is empty.
 */
public final class SampleRecipeSeeder {

    private SampleRecipeSeeder() {
    }

    public static List<Recipe> createDefaultRecipes() {
        List<Recipe> recipes = new ArrayList<>();

        recipes.add(new Recipe(
                "r1", "Masala Dosa", "Breakfast", "South Indian", "Spicy", "Aged",
                "M1", "M1a", "M1b",
                "2 cups parboiled rice\n1/2 cup urad dal\n1/2 tsp fenugreek seeds\n3 boiled potatoes\n2 onions, sliced\n1 tsp mustard seeds\n2 green chillies\nCurry leaves and turmeric",
                "1. Soak rice, urad dal, and fenugreek seeds for 4 hours.\n2. Grind to a smooth batter and ferment overnight.\n3. Prepare spiced potato filling by tempering mustard seeds, onions, chillies, and mashed potatoes.\n4. Spread batter thinly on a hot tawa, place filling inside, fold, and serve hot.",
                "20 mins", "15 mins", "4", 5,
                280, 7, 48, 4, 6,
                "Fermented batter aids digestion; pair with sambar for balanced protein."));

        recipes.add(new Recipe(
                "r2", "Idli and Sambar", "Breakfast", "South Indian", "Neutral", "Kids",
                "I2", "I2a", "I2b",
                "2 cups idli rice\n1 cup urad dal\n1/2 cup toor dal\n1 cup mixed vegetables (drumstick, carrot, pumpkin)\n2 tbsp sambar powder\nSmall lemon-sized tamarind\nMustard seeds, asafoetida, curry leaves",
                "1. Steam fermented idli batter in greased idli molds for 10-12 minutes.\n2. Pressure cook toor dal until soft.\n3. Boil vegetables in tamarind extract with sambar powder and salt.\n4. Combine dal with vegetables and finish with mustard and curry leaf tempering.",
                "15 mins", "25 mins", "4", 5,
                210, 9, 38, 5, 2,
                "Steamed, low-fat meal suitable for all ages including children and elders."));

        recipes.add(new Recipe(
                "r3", "Ven Pongal", "Breakfast", "South Indian", "Neutral", "Aged",
                "V3", "V3a", "V3b",
                "1 cup raw rice\n1/2 cup yellow moong dal\n1 tsp black peppercorns\n1 tsp cumin seeds\n1 inch ginger, grated\n2 tbsp ghee\n10 cashews and curry leaves",
                "1. Dry roast moong dal lightly and wash with rice.\n2. Pressure cook rice and dal together with 4.5 cups water until mushy.\n3. Heat ghee, fry cashews, crushed peppercorns, cumin, ginger, and curry leaves.\n4. Fold tempering into hot pongal and serve with coconut chutney.",
                "10 mins", "20 mins", "3", 4,
                320, 10, 44, 3, 11,
                "Easy to digest and rich in protein from moong dal; adjust ghee for low-fat diets."));

        recipes.add(new Recipe(
                "r4", "Tomato Rasam", "Lunch", "South Indian", "Spicy", "Aged",
                "T4", "T4a", "T4b",
                "3 ripe tomatoes\n1 tbsp tamarind pulp\n1 tsp black pepper\n1 tsp cumin seeds\n3 garlic cloves\n1/4 tsp turmeric\nCoriander leaves, mustard seeds, curry leaves",
                "1. Crush tomatoes with tamarind extract, turmeric, and salt.\n2. Coarsely grind pepper, cumin, and garlic.\n3. Simmer tomato mixture until raw smell fades, then add crushed spices.\n4. Temper mustard seeds and curry leaves in ghee and garnish with coriander.",
                "10 mins", "15 mins", "4", 5,
                75, 2, 11, 2, 2,
                "Light, soothing soup rich in antioxidants and digestive spices."));

        recipes.add(new Recipe(
                "r5", "Curd Rice", "Lunch", "South Indian", "Neutral", "Kids",
                "C5", "C5a", "C5b",
                "1 cup cooked soft rice\n1.5 cups fresh plain yogurt\n1/4 cup milk\n1 tsp mustard seeds\n1/2 tsp urad dal\n1 green chilli, finely chopped\nPomegranate seeds and curry leaves",
                "1. Mash warm cooked rice with milk and let it cool slightly.\n2. Whisk in fresh yogurt and salt until creamy.\n3. Temper mustard seeds, urad dal, green chilli, and curry leaves in oil.\n4. Pour tempering over rice and top with pomegranate seeds.",
                "10 mins", "10 mins", "2", 4,
                230, 8, 36, 1, 6,
                "Probiotic-rich cooling meal ideal for gut health and summer lunches."));

        recipes.add(new Recipe(
                "r6", "Medu Vada", "Snack", "South Indian", "Spicy", "Kids",
                "M6", "M6a", "M6b",
                "1 cup whole urad dal\n2 green chillies, chopped\n1 inch ginger, finely diced\n1 tsp whole black pepper\nCurry leaves and chopped coriander\nOil for deep frying",
                "1. Soak urad dal for 3 hours and drain thoroughly.\n2. Grind to a thick, fluffy batter adding minimal cold water.\n3. Fold in chillies, ginger, pepper, curry leaves, and salt.\n4. Shape into rings with wet hands and fry until golden and crisp.",
                "15 mins", "20 mins", "4", 4,
                260, 10, 29, 4, 12,
                "High plant protein snack; enjoy in moderation due to deep frying."));

        recipes.add(new Recipe(
                "r7", "Rava Kesari", "Snack", "South Indian", "Sweet", "Kids",
                "R7", "R7a", "R7b",
                "1 cup fine semolina (rava)\n1 cup sugar\n2.5 cups water\n1/3 cup ghee\nPinch of saffron strands\n1/4 tsp cardamom powder\nCashews and raisins",
                "1. Roast cashews and raisins in ghee and set aside.\n2. Roast semolina in remaining ghee on low heat until aromatic.\n3. Boil water with saffron, then slowly stir in semolina without lumps.\n4. Add sugar, remaining ghee, cardamom, and nuts; cook until glossy.",
                "5 mins", "15 mins", "4", 4,
                340, 4, 52, 1, 13,
                "Traditional festive sweet; enjoy as an occasional treat due to sugar content."));

        recipes.add(new Recipe(
                "r8", "South Indian Filter Coffee", "Breakfast", "South Indian", "Sweet", "Aged",
                "S8", "S8a", "S8b",
                "3 tbsp filter coffee powder (80% coffee, 20% chicory)\n1/2 cup boiling water\n1.5 cups hot whole milk\n2 tsp sugar (optional)",
                "1. Pack coffee powder into the upper chamber of a brass or steel coffee filter.\n2. Pour boiling water, cover, and let decoction drip for 15 minutes.\n3. Mix 2-3 tbsp decoction with hot frothy milk and sugar.\n4. Pour back and forth between davara and tumbler to create foam.",
                "15 mins", "5 mins", "2", 5,
                95, 4, 10, 0, 4,
                "Rich aromatic beverage; limit sugar and caffeine intake in the evening."));

        return recipes;
    }
}
