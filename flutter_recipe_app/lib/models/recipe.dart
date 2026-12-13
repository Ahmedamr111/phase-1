class Recipe {
  final String title;
  final String category;
  final int prepTimeMinutes;
  final String ingredients;
  final String instructions;
  final String? imageUrl;
  bool isFavorite;

  Recipe({
    required this.title,
    required this.category,
    required this.prepTimeMinutes,
    required this.ingredients,
    required this.instructions,
    this.imageUrl,
    this.isFavorite = false,
  });
}

List<Recipe> getInitialSampleRecipes() {
  return [
    Recipe(
      title: 'Egyptian Koshary',
      category: 'Egyptian',
      prepTimeMinutes: 45,
      ingredients: 'Rice, Brown Lentils, Macaroni, Chickpeas, Tomato Garlic Sauce, Crispy Onions',
      instructions:
          '1. Boil pasta and lentils separately.\n2. Cook rice with vermicelli.\n3. Simmer spiced tomato garlic sauce.\n4. Layer rice, lentils, pasta, sauce, and top with crispy onions.',
      imageUrl: 'https://www.themealdb.com/images/media/meals/4er7mj1598733193.jpg',
      isFavorite: true,
    ),
    Recipe(
      title: 'Molokhia with Garlic',
      category: 'Egyptian',
      prepTimeMinutes: 25,
      ingredients: 'Finely chopped Molokhia leaves, Chicken Broth, Minced Garlic, Ground Coriander, Ghee',
      instructions:
          '1. Bring broth to a gentle simmer.\n2. Whisk in molokhia leaves without boiling.\n3. Saute garlic and coriander in ghee (Tasha) and pour on top.',
      imageUrl: 'https://www.themealdb.com/images/media/meals/x372ug1598733932.jpg',
    ),
    Recipe(
      title: 'Ful Medames',
      category: 'Breakfast',
      prepTimeMinutes: 15,
      ingredients: 'Cooked Fava Beans, Olive Oil, Lemon Juice, Cumin, Garlic, Salt',
      instructions:
          '1. Warm fava beans with a splash of water.\n2. Mash lightly with garlic, cumin, and salt.\n3. Drizzle with olive oil and fresh lemon juice.',
      imageUrl: 'https://www.themealdb.com/images/media/meals/lvn2d51598732465.jpg',
    ),
    Recipe(
      title: 'Grilled Beef Kofta',
      category: 'Dinner',
      prepTimeMinutes: 35,
      ingredients: 'Minced Beef, Grated Onion, Fresh Parsley, Allspice, Black Pepper, Salt',
      instructions:
          '1. Knead minced beef with grated onion, parsley, and spices.\n2. Shape onto skewers.\n3. Grill for 10-12 minutes turning occasionally.',
      imageUrl: 'https://www.themealdb.com/images/media/meals/04axct1763793018.jpg',
    ),
    Recipe(
      title: 'Umm Ali Dessert',
      category: 'Dessert',
      prepTimeMinutes: 30,
      ingredients: 'Baked Puff Pastry, Hot Milk, Sugar, Whipped Cream, Pistachios, Coconut, Raisins',
      instructions:
          '1. Break puff pastry into a baking dish and mix with nuts.\n2. Pour sweetened hot milk over pastry.\n3. Top with cream and broil until golden brown.',
      imageUrl: 'https://www.themealdb.com/images/media/meals/xvsurr1511719182.jpg',
      isFavorite: true,
    ),
  ];
}
