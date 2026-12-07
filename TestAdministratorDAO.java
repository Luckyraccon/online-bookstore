import dao.AdministratorDAO;
import model.Administrator;
import java.sql.SQLException;
import java.util.List;

public class TestAdministratorDAO {

    public static void main(String[] args) {

        AdministratorDAO adminDAO = new AdministratorDAO();

        int testAdminID = 0;

        try {

            // 1. Test getAllAdministrators()

            System.out.println("Testing getAllAdministrators:");

            List<Administrator> admins = adminDAO.getAllAdministrators();

            for (Administrator admin : admins) {
                printAdministrator(admin);
            }

            System.out.println("Total administrators: " + admins.size());


            // 2. Test getAdministratorByID()

            System.out.println("\nTesting getAdministratorByID:");

            printAdministrator(adminDAO.getAdministratorByID(1));


            // 3. Test getAdministratorByEmail()

            System.out.println("\nTesting getAdministratorByEmail:");

            printAdministrator(adminDAO.getAdministratorByEmail(
                "d.park@bookstore.example.com"
            ));


            // 4. Test addAdministrator()

            System.out.println("\nTesting addAdministrator:");

            Administrator newAdmin = new Administrator(
                "Test Admin", "test.admin@example.com"
            );

            testAdminID = adminDAO.addAdministrator(newAdmin);

            System.out.println("Generated AdminID: " + testAdminID);

            printAdministrator(adminDAO.getAdministratorByID(testAdminID));


            // 5. Test updateAdministrator()

            System.out.println("\nTesting updateAdministrator:");

            newAdmin.setName("Test Admin Updated");

            boolean updated = adminDAO.updateAdministrator(newAdmin);

            System.out.println("Administrator updated: " + updated);

            printAdministrator(adminDAO.getAdministratorByID(testAdminID));


        } catch (SQLException e) {

            e.printStackTrace();

        } finally {

            // 6. Test deleteAdministrator() and clean up

            if (testAdminID > 0) {

                try {

                    System.out.println("\nTesting deleteAdministrator:");

                    boolean deleted =
                        adminDAO.deleteAdministrator(testAdminID);

                    System.out.println("Administrator deleted: " +
                        deleted);

                    System.out.println("Administrator no longer exists: " +
                        (adminDAO.getAdministratorByID(testAdminID) == null));

                    System.out.println("Total administrators after deletion: " +
                        adminDAO.getAllAdministrators().size());

                } catch (SQLException e) {

                    e.printStackTrace();
                }
            }
        }
    }


    // Display administrator information

    private static void printAdministrator(Administrator admin) {

        if (admin == null) {
            System.out.println("Administrator not found.");
            return;
        }

        System.out.println(
            admin.getAdminID() + " | " +
            admin.getName() + " | " +
            admin.getEmail()
        );
    }
}
