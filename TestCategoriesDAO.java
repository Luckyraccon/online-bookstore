import dao.CategoriesDAO;
import model.Categories;
import java.sql.SQLException;
import java.util.List;

public class TestCategoriesDAO {

    public static void main(String[] args) {

        CategoriesDAO categoriesDAO = new CategoriesDAO();

        int testCategoryID = 0;

        try {

            // 1. Test getAllCategories()

            System.out.println("Testing getAllCategories:");

            List<Categories> categories = categoriesDAO.getAllCategories();

            for (Categories category : categories) {
                printCategory(category);
            }

            System.out.println("Total categories: " + categories.size());


            // 2. Test getCategoryByID()

            System.out.println("\nTesting getCategoryByID:");

            printCategory(categoriesDAO.getCategoryByID(2));


            // 3. Test addCategory()

            System.out.println("\nTesting addCategory:");

            Categories newCategory = new Categories("Test Category");

            testCategoryID = categoriesDAO.addCategory(newCategory);

            System.out.println("Generated CategoryID: " + testCategoryID);

            printCategory(categoriesDAO.getCategoryByID(testCategoryID));


            // 4. Test updateCategory()

            System.out.println("\nTesting updateCategory:");

            newCategory.setCategoryName("Test Category Updated");

            boolean updated = categoriesDAO.updateCategory(newCategory);

            System.out.println("Category updated: " + updated);

            printCategory(categoriesDAO.getCategoryByID(testCategoryID));


        } catch (SQLException e) {

            e.printStackTrace();

        } finally {

            // 5. Test deleteCategory() and clean up

            if (testCategoryID > 0) {

                try {

                    System.out.println("\nTesting deleteCategory:");

                    boolean deleted =
                        categoriesDAO.deleteCategory(testCategoryID);

                    System.out.println("Category deleted: " + deleted);

                    System.out.println("Category no longer exists: " +
                        (categoriesDAO.getCategoryByID(testCategoryID) == null));

                    System.out.println("Total categories after deletion: " +
                        categoriesDAO.getAllCategories().size());

                } catch (SQLException e) {

                    e.printStackTrace();
                }
            }
        }
    }


    // Display category information

    private static void printCategory(Categories category) {

        if (category == null) {
            System.out.println("Category not found.");
            return;
        }

        System.out.println(
            category.getCategoryID() + " | " +
            category.getCategoryName()
        );
    }
}
