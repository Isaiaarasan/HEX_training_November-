package com.repository;

import com.dto.*;
import com.exception.InvalidInputException;
import com.model.Contact;
import com.model.Instructor;
import com.model.User;
import com.utility.DBConnection;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class AdminRepository {

    public List<CourseDto> getCourseInfo() {
        List<CourseDto> list = new ArrayList<>();
        try (Connection con = DBConnection.dbConnect()) {
            String sql = """
                    select c.id as course_id,
                    c.name as course_name,
                    c.fee,
                    i.name as instructor_name,
                    d.name as department_name
                    from course c
                    JOIN instructor i ON c.instructor_id = i.id
                    JOIN department d ON c.department_id = d.id
                    """;

            PreparedStatement stmt = con.prepareStatement(sql);
            ResultSet rst = stmt.executeQuery();
            while (rst.next()) {
                CourseDto dto = new CourseDto(
                        rst.getInt("course_id"),
                        rst.getString("course_name"),
                        rst.getDouble("fee"),
                        rst.getString("instructor_name"),
                        rst.getString("department_name"));
                list.add(dto);
            }
        } catch (SQLException e) {
            System.out.println("Operation denied");
            // e.printStackTrace();
        }
        return list;
    }

    public List<LearnerDto> getLearnerInfo() {
        List<LearnerDto> list = new ArrayList<>();

        try (Connection con = DBConnection.dbConnect()) {
            String sql = """
                    select l.id as id,
                    l.name as name,
                    u.username as username,
                    c.main_email as email,
                    coalesce(a.city , 'Not Provided') as city
                    from learner l
                    LEFT JOIN user u ON l.user_id = u.id
                    LEFT JOIN contact c ON l.contact_id = c.id
                    LEFT JOIN address a ON l.address_id = a.id;
                    """;
            PreparedStatement stmt = con.prepareCall(sql);
            ResultSet rst = stmt.executeQuery();
            while (rst.next()) {
                LearnerDto dto = new LearnerDto(
                        rst.getInt("id"),
                        rst.getString("name"),
                        rst.getString("username"),
                        rst.getString("email"),
                        rst.getString("city"));
                list.add(dto);
            }
        } catch (SQLException e) {
            System.out.println("Operation denied");
            e.printStackTrace();

        }
        return list;
    }

    public List<CourseInstructorStatDto> getCourseInstructorStat() {
        List<CourseInstructorStatDto> list = new ArrayList<>();

        try (Connection con = DBConnection.dbConnect()) {
            String sql = """
                    select i.name, count(c.id) as num_of_courses
                    from course c
                    JOIN instructor i ON c.instructor_id = i.id
                    group by i.name
                    """;
            PreparedStatement stmt = con.prepareStatement(sql);
            ResultSet rst = stmt.executeQuery();
            while (rst.next()) {
                CourseInstructorStatDto dto = new CourseInstructorStatDto(
                        rst.getString("name"),
                        rst.getInt("num_of_courses"));
                list.add(dto);
            }

        } catch (Exception e) {
            e.printStackTrace();
            System.out.println(e.getMessage());
        }
        return list;
    }

    public List<InstructorDto> getInstructorInfo() {
        List<InstructorDto> list = new ArrayList<>();
        String sql = """
                SELECT i.id AS id,
                       i.name AS name,
                       i.salary AS salary,
                       u.username AS username,
                       c.main_email AS email,
                       c.primary_contact AS contact,
                       COALESCE(a.city, 'Not Provided') AS city
                FROM instructor i
                LEFT JOIN user u ON i.user_id = u.id
                LEFT JOIN contact c ON i.contact_id = c.id
                LEFT JOIN address a ON i.address_id = a.id
                """;
        try (Connection con = DBConnection.dbConnect();
                PreparedStatement stmt = con.prepareStatement(sql);
                ResultSet rst = stmt.executeQuery()) {
            while (rst.next()) {
                InstructorDto dto = new InstructorDto(
                        rst.getInt("id"),
                        rst.getString("name"),
                        rst.getDouble("salary"),
                        rst.getString("username"),
                        rst.getString("email"),
                        rst.getString("contact"),
                        rst.getString("city"));
                list.add(dto);
            }
        } catch (SQLException e) {
            System.out.println("Operation denied");
        }
        return list;
    }

    public void instructorSignUp(Instructor instructor) {
        Connection con = DBConnection.dbConnect();
        if (con == null) {
            throw new InvalidInputException("Unable to connect to database");
        }
        try {
            con.setAutoCommit(false);

            String userSql = "INSERT INTO user(username, password, role, is_active) VALUES (?, ?, ?, ?)";
            long userId;
            try (PreparedStatement pstmt = con.prepareStatement(userSql, PreparedStatement.RETURN_GENERATED_KEYS)) {
                User user = instructor.getUser();
                pstmt.setString(1, user.getUsername());
                pstmt.setString(2, user.getPassword());
                pstmt.setString(3, user.getRole().toString());
                pstmt.setBoolean(4, user.isActive());
                pstmt.executeUpdate();
                try (ResultSet rst = pstmt.getGeneratedKeys()) {
                    rst.next();
                    userId = rst.getLong(1);
                }
            }

            String contactSql = "INSERT INTO contact(primary_contact, main_email) VALUES (?, ?)";
            long contactId;
            try (PreparedStatement pstmt = con.prepareStatement(contactSql, PreparedStatement.RETURN_GENERATED_KEYS)) {
                Contact contact = instructor.getContact();
                pstmt.setString(1, contact.getPrimaryContact());
                pstmt.setString(2, contact.getPrimaryEmail());
                pstmt.executeUpdate();
                try (ResultSet rst = pstmt.getGeneratedKeys()) {
                    rst.next();
                    contactId = rst.getLong(1);
                }
            }

            String instructorSql = "INSERT INTO instructor(name, salary, contact_id, user_id) VALUES (?, ?, ?, ?)";
            try (PreparedStatement pstmt = con.prepareStatement(instructorSql)) {
                pstmt.setString(1, instructor.getName());
                pstmt.setDouble(2, instructor.getSalary());
                pstmt.setLong(3, contactId);
                pstmt.setLong(4, userId);
                pstmt.executeUpdate();
            }

            con.commit();
        } catch (SQLException e) {
            try {
                con.rollback();
            } catch (SQLException ignored) {
            }
            throw new InvalidInputException("Problem in onboarding instructor: " + e.getMessage());
        } finally {
            try {
                con.setAutoCommit(true);
                con.close();
            } catch (SQLException ignored) {
            }
        }
    }

    public List<ProductInfoDto> getProductInfo() {
        List<ProductInfoDto> list = new ArrayList<>();
        String sql = """
                SELECT p.id AS product_id,
                       p.name,
                       p.price,
                       c.name AS category_name
                FROM product p
                JOIN category c ON p.category_id = c.id
                """;
        try (Connection con = DBConnection.dbConnect();
                PreparedStatement stmt = con.prepareStatement(sql)) {
            try (ResultSet rst = stmt.executeQuery()) {
                while (rst.next()) {
                    ProductInfoDto dto = new ProductInfoDto(
                            rst.getInt("product_id"),
                            rst.getString("name"),
                            rst.getDouble("price"),
                            rst.getString("category_name"));
                    list.add(dto);
                }
            }
        } catch (SQLException e) {
            throw new InvalidInputException("Unable to fetch product info: " + e.getMessage());
        }
        return list;

    }

    /**
     * Assigns an existing instructor to an existing course.
     */
    public void assignInstructorToCourse(int courseId, int instructorId) {
        Connection con = DBConnection.dbConnect();
        if (con == null) {
            throw new InvalidInputException("Unable to connect to database");
        }
        try (con) {
            if (!recordExists(con, "SELECT 1 FROM course WHERE id = ?", courseId)) {
                throw new InvalidInputException("Course not found with ID: " + courseId);
            }
            if (!recordExists(con, "SELECT 1 FROM instructor WHERE id = ?", instructorId)) {
                throw new InvalidInputException("Instructor not found with ID: " + instructorId);
            }
            String sql = "UPDATE course SET instructor_id = ? WHERE id = ?";
            try (PreparedStatement pstmt = con.prepareStatement(sql)) {
                pstmt.setInt(1, instructorId);
                pstmt.setInt(2, courseId);
                int updated = pstmt.executeUpdate();
                if (updated == 0) {
                    throw new InvalidInputException("Failed to assign instructor to course");
                }
            }
        } catch (SQLException e) {
            throw new InvalidInputException("Problem assigning instructor to course: " + e.getMessage());
        }
    }

    private boolean recordExists(Connection con, String sql, int id) throws SQLException {
        try (PreparedStatement pstmt = con.prepareStatement(sql)) {
            pstmt.setInt(1, id);
            try (ResultSet rst = pstmt.executeQuery()) {
                return rst.next();
            }
        }
    }
}
