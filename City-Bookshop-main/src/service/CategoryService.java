package service;

import model.*;
import util.FileHandler;
import java.util.ArrayList;
import java.util.List;

/**
 * CategoryService class for managing book categories
 */
public class CategoryService {
    
    private List<Category> categories;
    
    public CategoryService() {
        this.categories = FileHandler.loadCategories();
    }
    
    /**
     * Get all categories
     */
    public List<Category> getAllCategories() {
        return new ArrayList<>(categories);
    }
    
    /**
     * Add a new category (Manager only)
     */
    public boolean addCategory(Category category) {
        // Check if category already exists
        if (findCategoryByName(category.getCategoryName()) != null) {
            return false;
        }
        categories.add(category);
        return FileHandler.saveCategories(categories);
    }
    
    /**
     * Update category
     */
    public boolean updateCategory(Category updatedCategory) {
        for (int i = 0; i < categories.size(); i++) {
            if (categories.get(i).getCategoryId().equals(updatedCategory.getCategoryId())) {
                categories.set(i, updatedCategory);
                return FileHandler.saveCategories(categories);
            }
        }
        return false;
    }
    
    /**
     * Delete category
     */
    public boolean deleteCategory(String categoryId) {
        Category category = findCategoryById(categoryId);
        if (category != null) {
            categories.remove(category);
            return FileHandler.saveCategories(categories);
        }
        return false;
    }
    
    /**
     * Find category by ID
     */
    public Category findCategoryById(String categoryId) {
        return categories.stream()
                .filter(cat -> cat.getCategoryId().equalsIgnoreCase(categoryId))
                .findFirst()
                .orElse(null);
    }
    
    /**
     * Find category by name
     */
    public Category findCategoryByName(String categoryName) {
        return categories.stream()
                .filter(cat -> cat.getCategoryName().equalsIgnoreCase(categoryName))
                .findFirst()
                .orElse(null);
    }
    
    /**
     * Get category names list
     */
    public List<String> getCategoryNames() {
        List<String> names = new ArrayList<>();
        for (Category category : categories) {
            names.add(category.getCategoryName());
        }
        return names;
    }
    
    /**
     * Get next category ID
     */
    public String getNextCategoryId() {
        if (categories.isEmpty()) {
            return "CAT001";
        }
        int maxId = categories.stream()
                .map(Category::getCategoryId)
                .filter(id -> id.startsWith("CAT"))
                .map(id -> id.substring(3))
                .filter(id -> id.matches("\\d+"))
                .mapToInt(Integer::parseInt)
                .max()
                .orElse(0);
        return String.format("CAT%03d", maxId + 1);
    }
    
    /**
     * Reload categories from file
     */
    public void reloadCategories() {
        this.categories = FileHandler.loadCategories();
    }
}
