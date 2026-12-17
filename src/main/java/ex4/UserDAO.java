
package ex4;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.ArrayList;
import java.util.List;

public class UserDAO {

    // 1. REGISTER NEW USER
    public boolean register(User user) {

        String sql = "INSERT INTO blood_bank_users (username, password, email) VALUES (?, ?, ?)";

        try (Connection con = DBUtil.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, user.getUsername());
            ps.setString(2, user.getPassword());
            ps.setString(3, user.getEmail());

            int rows = ps.executeUpdate();

            return rows > 0;

        } catch (java.sql.SQLIntegrityConstraintViolationException e) {
            System.out.println("Duplicate username: " + e.getMessage());
            return false;

        } catch (Exception e) {
            System.out.println("Registration Error:");
            e.printStackTrace();
            throw new RuntimeException("Database registration failed: " + e.getMessage(), e);
        }
    }


    // 2. LOGIN USER
    public User login(String username, String password) {

        String sql = "SELECT * FROM blood_bank_users WHERE username = ? AND password = ?";

        try (Connection con = DBUtil.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, username);
            ps.setString(2, password);

            try (ResultSet rs = ps.executeQuery()) {

                if (rs.next()) {
                    User user = new User();

                    user.setId(rs.getInt("id"));
                    user.setUsername(rs.getString("username"));
                    user.setPassword(rs.getString("password"));
                    user.setEmail(rs.getString("email"));

                    return user;
                }
            }

        } catch (Exception e) {
            System.out.println("Login Error:");
            e.printStackTrace();
        }

        return null;
    }


    // 3. DISPLAY ALL USERS
    public List<User> getAllUsers() {

        List<User> users = new ArrayList<>();

        String sql = "SELECT id, username, email FROM blood_bank_users";

        try (Connection con = DBUtil.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {

                User user = new User();

                user.setId(rs.getInt("id"));
                user.setUsername(rs.getString("username"));
                user.setEmail(rs.getString("email"));

                users.add(user);
            }

        } catch (Exception e) {
            System.out.println("Display Users Error:");
            e.printStackTrace();
        }

        return users;
    }


    // 4. FIND USER BY USERNAME
    public User findByUsername(String username) {

        String sql = "SELECT id, username, email FROM blood_bank_users WHERE username = ?";

        try (Connection con = DBUtil.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, username);

            try (ResultSet rs = ps.executeQuery()) {

                if (rs.next()) {

                    User user = new User();

                    user.setId(rs.getInt("id"));
                    user.setUsername(rs.getString("username"));
                    user.setEmail(rs.getString("email"));

                    return user;
                }
            }

        } catch (Exception e) {
            System.out.println("Find Username Error:");
            e.printStackTrace();
        }

        return null;
    }


    // 5. SEARCH USERS BY EMAIL DOMAIN
    public List<User> searchByEmailDomain(String domain) {

        List<User> users = new ArrayList<>();

        String sql = "SELECT id, username, email FROM blood_bank_users WHERE email LIKE ?";

        try (Connection con = DBUtil.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            if (domain == null || domain.trim().isEmpty()) {
                return getAllUsers();
            }

            domain = domain.trim();

            if (domain.startsWith("@")) {
                domain = domain.substring(1);
            }

            ps.setString(1, "%@" + domain);

            try (ResultSet rs = ps.executeQuery()) {

                while (rs.next()) {

                    User user = new User();

                    user.setId(rs.getInt("id"));
                    user.setUsername(rs.getString("username"));
                    user.setEmail(rs.getString("email"));

                    users.add(user);
                }
            }

        } catch (Exception e) {
            System.out.println("Email Search Error:");
            e.printStackTrace();
        }

        return users;
    }


    // 6. DELETE USER
    public boolean deleteUser(int id) {

        String sql = "DELETE FROM blood_bank_users WHERE id = ?";

        try (Connection con = DBUtil.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, id);

            int rows = ps.executeUpdate();

            return rows > 0;

        } catch (Exception e) {
            System.out.println("Delete User Error:");
            e.printStackTrace();
        }

        return false;
    }
}
