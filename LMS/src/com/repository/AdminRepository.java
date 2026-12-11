
package com.repository;

import com.dto.CourseDto;
import com.dto.LearnerDto;
import com.dto.InstructorDto;
import com.model.Instructor;
import com.model.User;
import com.model.Contact;
import com.utility.DBConnection;

import java.sql.*;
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
                        rst.getString("department_name")
                );

                list.add(dto);
            }

        } catch (SQLException e) {
            System.out.println("Operation denied");
            e.printStackTrace();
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
                    LEFT JOIN address a ON l.address_id = a.id
                    """;

            PreparedStatement stmt = con.prepareStatement(sql);
            ResultSet rst = stmt.executeQuery();

            while (rst.next()) {

                LearnerDto dto = new LearnerDto(
                        rst.getInt("id"),
                        rst.getString("name"),
                        rst.getString("username"),
                        rst.getString("email"),
                        rst.getString("city")
                );

                list.add(dto);
            }

        } catch (SQLException e) {
            System.out.println("Operation denied");
            e.printStackTrace();
        }

        return list;
    }

    // NEW: Onboard instructor
    public void onboardInstructor(Instructor instructor) {

        String userSql = """
                INSERT INTO user(username, password, role, is_active)
                VALUES (?, ?, ?, ?)
                """;

        String contactSql = """
                INSERT INTO contact(primary_contact, main_email)
                VALUES (?, ?)
                """;

        String instructorSql = """
                INSERT INTO instructor(name, salary, user_id, contact_id)
                VALUES (?, ?, ?, ?)
                """;

        try (Connection con = DBConnection.dbConnect()) {

            con.setAutoCommit(false);

            try {

                // STEP 1: Insert User

                PreparedStatement pstmt = con.prepareStatement(
                        userSql,
                        Statement.RETURN_GENERATED_KEYS
                );

                User user = instructor.getUser();

                pstmt.setString(1, user.getUsername());
                pstmt.setString(2, user.getPassword());
                pstmt.setString(3, user.getRole().toString());
                pstmt.setBoolean(4, user.isActive());

                pstmt.executeUpdate();

                ResultSet rst = pstmt.getGeneratedKeys();

                if (!rst.next()) {
                    throw new SQLException("User ID not generated");
                }

                long userId = rst.getLong(1);

                // STEP 2: Insert Contact

                pstmt = con.prepareStatement(
                        contactSql,
                        Statement.RETURN_GENERATED_KEYS
                );

                Contact contact = instructor.getContact();

                pstmt.setString(1, contact.getPrimaryContact());
                pstmt.setString(2, contact.getPrimaryEmail());

                pstmt.executeUpdate();

                rst = pstmt.getGeneratedKeys();

                if (!rst.next()) {
                    throw new SQLException("Contact ID not generated");
                }

                long contactId = rst.getLong(1);

                // STEP 3: Insert Instructor

                pstmt = con.prepareStatement(instructorSql);

                pstmt.setString(1, instructor.getName());
                pstmt.setDouble(2, instructor.getSalary());
                pstmt.setLong(3, userId);
                pstmt.setLong(4, contactId);

                pstmt.executeUpdate();

                // STEP 4: Commit

                con.commit();

                System.out.println("Instructor onboarded successfully!");

            } catch (SQLException e) {

                con.rollback();

                System.out.println("Instructor onboarding failed");
                e.printStackTrace();
            }

        } catch (SQLException e) {
            System.out.println("Database operation failed");
            e.printStackTrace();
        }
    }

    // NEW: View instructor information
    public List<InstructorDto> getInstructorInfo() {

        List<InstructorDto> list = new ArrayList<>();

        try (Connection con = DBConnection.dbConnect()) {

            String sql = """
                    SELECT
                    i.id AS id,
                    i.name AS name,
                    i.salary AS salary,
                    u.username AS username,
                    c.main_email AS email,
                    c.primary_contact AS phone
                    FROM instructor i
                    LEFT JOIN user u ON i.user_id = u.id
                    LEFT JOIN contact c ON i.contact_id = c.id
                    """;

            PreparedStatement pstmt = con.prepareStatement(sql);

            ResultSet rst = pstmt.executeQuery();

            while (rst.next()) {

                InstructorDto dto = new InstructorDto(
                        rst.getInt("id"),
                        rst.getString("name"),
                        rst.getDouble("salary"),
                        rst.getString("username"),
                        rst.getString("email"),
                        rst.getString("phone")
                );

                list.add(dto);
            }

        } catch (SQLException e) {

            System.out.println("Unable to fetch instructor information");
            e.printStackTrace();
        }

        return list;
    }
}
