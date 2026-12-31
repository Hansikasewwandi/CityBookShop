package model;

import java.io.Serializable;

/**
 * Category class demonstrating Encapsulation and Input Validation.
 * Represents book categories in the bookshop management system.
 *
 * <p>This class provides category management functionality with validation:
 * <ul>
 *   <li>Category ID and name cannot be null or empty</li>
 *   <li>Book count is automatically managed and cannot be negative</li>
 *   <li>All fields are properly encapsulated with getters/setters</li>
 * </ul>
 *
 * @author City Bookshop Development Team
 * @version 2.0
 */
public class Category implements Serializable {
    private static final long serialVersionUID = 1L;

    // Encapsulation: Private fields
    private String categoryId;
    private String categoryName;
    private String description;
    private int bookCount;

    /**
     * Constructs a new Category with essential fields.
     * Description defaults to empty string and book count to 0.
     *
     * @param categoryId   unique identifier for the category (cannot be null or empty)
     * @param categoryName name of the category (cannot be null or empty)
     * @throws IllegalArgumentException if validation fails
     */
    public Category(String categoryId, String categoryName) {
        validateCategoryId(categoryId);
        validateCategoryName(categoryName);

        this.categoryId = categoryId;
        this.categoryName = categoryName;
        this.description = "";
        this.bookCount = 0;
    }

    /**
     * Constructs a new Category with description.
     * Book count defaults to 0.
     *
     * @param categoryId   unique identifier for the category (cannot be null or empty)
     * @param categoryName name of the category (cannot be null or empty)
     * @param description  description of the category
     * @throws IllegalArgumentException if validation fails
     */
    public Category(String categoryId, String categoryName, String description) {
        validateCategoryId(categoryId);
        validateCategoryName(categoryName);

        this.categoryId = categoryId;
        this.categoryName = categoryName;
        this.description = description != null ? description : "";
        this.bookCount = 0;
    }

    // ==================== VALIDATION METHODS ====================

    /**
     * Validates the category ID is not null or empty.
     *
     * @param categoryId the category ID to validate
     * @throws IllegalArgumentException if categoryId is null or empty
     */
    private void validateCategoryId(String categoryId) {
        if (categoryId == null || categoryId.trim().isEmpty()) {
            throw new IllegalArgumentException("Category ID cannot be null or empty");
        }
    }

    /**
     * Validates the category name is not null or empty.
     *
     * @param categoryName the category name to validate
     * @throws IllegalArgumentException if categoryName is null or empty
     */
    private void validateCategoryName(String categoryName) {
        if (categoryName == null || categoryName.trim().isEmpty()) {
            throw new IllegalArgumentException("Category name cannot be null or empty");
        }
    }

    /**
     * Validates the book count is non-negative.
     *
     * @param bookCount the book count to validate
     * @throws IllegalArgumentException if bookCount is negative
     */
    private void validateBookCount(int bookCount) {
        if (bookCount < 0) {
            throw new IllegalArgumentException("Book count cannot be negative. Provided: " + bookCount);
        }
    }

    // ==================== GETTERS AND SETTERS (ENCAPSULATION) ====================

    /**
     * Gets the unique category ID.
     *
     * @return the category ID
     */
    public String getCategoryId() {
        return categoryId;
    }

    /**
     * Sets the category ID with validation.
     *
     * @param categoryId the new category ID (cannot be null or empty)
     * @throws IllegalArgumentException if categoryId is invalid
     */
    public void setCategoryId(String categoryId) {
        validateCategoryId(categoryId);
        this.categoryId = categoryId;
    }

    /**
     * Gets the category name.
     *
     * @return the category name
     */
    public String getCategoryName() {
        return categoryName;
    }

    /**
     * Sets the category name with validation.
     *
     * @param categoryName the new category name (cannot be null or empty)
     * @throws IllegalArgumentException if categoryName is invalid
     */
    public void setCategoryName(String categoryName) {
        validateCategoryName(categoryName);
        this.categoryName = categoryName;
    }

    /**
     * Gets the category description.
     *
     * @return the description
     */
    public String getDescription() {
        return description;
    }

    /**
     * Sets the category description.
     *
     * @param description the new description
     */
    public void setDescription(String description) {
        this.description = description != null ? description : "";
    }

    /**
     * Gets the count of books in this category.
     *
     * @return the book count
     */
    public int getBookCount() {
        return bookCount;
    }

    /**
     * Sets the book count with validation.
     *
     * @param bookCount the new book count (must be non-negative)
     * @throws IllegalArgumentException if bookCount is negative
     */
    public void setBookCount(int bookCount) {
        validateBookCount(bookCount);
        this.bookCount = bookCount;
    }

    // ==================== BUSINESS METHODS ====================

    /**
     * Increments the book count by one.
     * Called when a book is added to this category.
     */
    public void incrementBookCount() {
        this.bookCount++;
    }

    /**
     * Decrements the book count by one if possible.
     * Called when a book is removed from this category.
     * Does not decrement if count is already 0 to prevent negative values.
     */
    public void decrementBookCount() {
        if (this.bookCount > 0) {
            this.bookCount--;
        }
    }

    /**
     * Checks if the category has any books.
     *
     * @return true if book count is greater than 0, false otherwise
     */
    public boolean hasBooks() {
        return this.bookCount > 0;
    }

    /**
     * Returns a string representation of the Category object.
     *
     * @return formatted string with category details
     */
    @Override
    public String toString() {
        return "Category{" +
                "categoryId='" + categoryId + '\'' +
                ", categoryName='" + categoryName + '\'' +
                ", bookCount=" + bookCount +
                '}';
    }
}
