import 'package:flutter/material.dart';
import '../models/recipe.dart';
import 'add_recipe_screen.dart';
import 'detail_screen.dart';

class HomeScreen extends StatefulWidget {
  const HomeScreen({super.key});

  @override
  State<HomeScreen> createState() => _HomeScreenState();
}

class _HomeScreenState extends State<HomeScreen> {
  final List<Recipe> recipes = getInitialSampleRecipes();
  final TextEditingController searchController = TextEditingController();
  String searchQuery = '';
  bool showFavoritesOnly = false;

  List<Recipe> get filteredRecipes {
    return recipes.where((recipe) {
      final matchesFavorite = !showFavoritesOnly || recipe.isFavorite;
      final matchesSearch = searchQuery.isEmpty ||
          recipe.title.toLowerCase().contains(searchQuery.toLowerCase()) ||
          recipe.category.toLowerCase().contains(searchQuery.toLowerCase());
      return matchesFavorite && matchesSearch;
    }).toList();
  }

  void toggleFavorite(Recipe recipe) {
    setState(() {
      recipe.isFavorite = !recipe.isFavorite;
    });
    ScaffoldMessenger.of(context).showSnackBar(
      SnackBar(
        content: Text(
          recipe.isFavorite
              ? 'Added ${recipe.title} to favorites'
              : 'Removed ${recipe.title} from favorites',
        ),
        duration: const Duration(seconds: 1),
      ),
    );
  }

  Future<void> openAddRecipeScreen() async {
    final Recipe? newRecipe = await Navigator.push<Recipe>(
      context,
      MaterialPageRoute(builder: (context) => const AddRecipeScreen()),
    );
    if (newRecipe != null) {
      setState(() {
        recipes.insert(0, newRecipe);
      });
      if (mounted) {
        ScaffoldMessenger.of(context).showSnackBar(
          SnackBar(content: Text('Saved "${newRecipe.title}"')),
        );
      }
    }
  }

  @override
  void dispose() {
    searchController.dispose();
    super.dispose();
  }

  @override
  Widget build(BuildContext context) {
    final List<Recipe> displayed = filteredRecipes;

    return Scaffold(
      appBar: AppBar(
        title: const Text(
          'RecipeApp Flutter',
          style: TextStyle(fontWeight: FontWeight.bold),
        ),
        backgroundColor: Theme.of(context).colorScheme.inversePrimary,
        actions: <Widget>[
          IconButton(
            tooltip: 'Filter Favorites',
            icon: Icon(
              showFavoritesOnly ? Icons.favorite : Icons.favorite_border,
              color: showFavoritesOnly ? Colors.red : null,
            ),
            onPressed: () {
              setState(() {
                showFavoritesOnly = !showFavoritesOnly;
              });
            },
          ),
        ],
      ),
      body: Padding(
        padding: const EdgeInsets.all(16.0),
        child: Column(
          crossAxisAlignment: CrossAxisAlignment.stretch,
          children: <Widget>[
            Row(
              children: <Widget>[
                Expanded(
                  child: TextField(
                    controller: searchController,
                    onChanged: (value) {
                      setState(() {
                        searchQuery = value;
                      });
                    },
                    decoration: const InputDecoration(
                      labelText: 'Search recipes...',
                      prefixIcon: Icon(Icons.search),
                      border: OutlineInputBorder(),
                    ),
                  ),
                ),
                const SizedBox(width: 8),
                ElevatedButton(
                  onPressed: () {
                    setState(() {
                      searchController.clear();
                      searchQuery = '';
                    });
                  },
                  child: const Text('Clear'),
                ),
              ],
            ),
            const SizedBox(height: 14),
            Expanded(
              child: displayed.isEmpty
                  ? const Center(
                      child: Text('No matching recipes found.'),
                    )
                  : ListView.builder(
                      itemCount: displayed.length,
                      itemBuilder: (context, index) {
                        final Recipe item = displayed[index];
                        return Card(
                          margin: const EdgeInsets.only(bottom: 10),
                          child: ListTile(
                            leading: ClipRRect(
                              borderRadius: BorderRadius.circular(8),
                              child: item.imageUrl != null
                                  ? Image.network(
                                      item.imageUrl!,
                                      width: 52,
                                      height: 52,
                                      fit: BoxFit.cover,
                                      errorBuilder: (context, error, stackTrace) =>
                                          const Icon(Icons.restaurant_menu, color: Colors.deepOrange, size: 36),
                                    )
                                  : const Icon(Icons.restaurant_menu, color: Colors.deepOrange, size: 36),
                            ),
                            title: Text(
                              item.title,
                              style: const TextStyle(fontWeight: FontWeight.bold),
                            ),
                            subtitle: Text('${item.category} • ${item.prepTimeMinutes} mins'),
                            trailing: IconButton(
                              icon: Icon(
                                item.isFavorite ? Icons.favorite : Icons.favorite_border,
                                color: item.isFavorite ? Colors.red : null,
                              ),
                              onPressed: () => toggleFavorite(item),
                            ),
                            onTap: () {
                              Navigator.push(
                                context,
                                MaterialPageRoute(
                                  builder: (context) => RecipeDetailScreen(recipe: item),
                                ),
                              );
                            },
                          ),
                        );
                      },
                    ),
            ),
          ],
        ),
      ),
      floatingActionButton: FloatingActionButton(
        onPressed: openAddRecipeScreen,
        tooltip: 'Add Recipe',
        child: const Icon(Icons.add),
      ),
    );
  }
}
