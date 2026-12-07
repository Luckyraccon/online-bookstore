package dao;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import database.DatabaseConnection;
import model.Administrator;

public class AdministratorDAO {

    // 1. Get all administrators

    public List<Administrator> getAllAdministrators()
            throws SQLException {

        List<Administrator> admins = new ArrayList<>();

        String sql = "SELECT * FROM Administrator ORDER BY AdminID";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql);
             ResultSet rs = pstmt.executeQuery()) {

            while (rs.next()) {
                admins.add(mapRow(rs));
            }
        }

        return admins;
    }


    // 2. Get administrator by AdminID (null if not found)

    public Administrator getAdministratorByID(int adminID)
            throws SQLException {

        String sql = "SELECT * FROM Administrator WHERE AdminID = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, adminID);

            try (ResultSet rs = pstmt.executeQuery()) {

                if (rs.next()) {
                    return mapRow(rs);
                }
            }
        }

        return null;
    }


    // 3. Get administrator by email (null if not found)

    public Administrator getAdministratorByEmail(String email)
            throws SQLException {

        String sql = "SELECT * FROM Administrator WHERE Email = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, email);

            try (ResultSet rs = pstmt.executeQuery()) {

                if (rs.next()) {
                    return mapRow(rs);
                }
            }
        }

        return null;
    }


    // 4. Add a new administrator (returns the new AdminID)

    public int addAdministrator(Administrator admin)
            throws SQLException {

        String sql = "INSERT INTO Administrator (Name, Email) " +
                     "VALUES (?, ?)";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(
                 sql, Statement.RETURN_GENERATED_KEYS)) {

            pstmt.setString(1, admin.getName());
            pstmt.setString(2, admin.getEmail());

            pstmt.executeUpdate();

            try (ResultSet rs = pstmt.getGeneratedKeys()) {

                if (rs.next()) {
                    admin.setAdminID(rs.getInt(1));
                    return admin.getAdminID();
                }
            }
        }

        throw new SQLException("Failed to get generated AdminID.");
    }


    // 5. Update an administrator's name and email

    public boolean updateAdministrator(Administrator admin)
            throws SQLException {

        String sql = "UPDATE Administrator SET Name = ?, Email = ? " +
                     "WHERE AdminID = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, admin.getName());
            pstmt.setString(2, admin.getEmail());
            pstmt.setInt(3, admin.getAdminID());

            return pstmt.executeUpdate() > 0;
        }
    }


    // 6. Delete an administrator
    // Fails with SQLException if the admin still manages books

    public boolean deleteAdministrator(int adminID)
            throws SQLException {

        String sql = "DELETE FROM Administrator WHERE AdminID = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, adminID);

            return pstmt.executeUpdate() > 0;
        }
    }


    public Administrator login(String email, String password)
            throws SQLException {

        String sql = "SELECT * FROM Administrator WHERE Email = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, email);

            try (ResultSet rs = pstmt.executeQuery()) {

                if (rs.next() && rs.getString("Password").equals(password)) {
                    return mapRow(rs);
                }
            }
        }

        return null;
    }


    // Helper method

    private Administrator mapRow(ResultSet rs)
            throws SQLException {

        return new Administrator(
            rs.getInt("AdminID"),
            rs.getString("Name"),
            rs.getString("Email")
        );
    }
}
