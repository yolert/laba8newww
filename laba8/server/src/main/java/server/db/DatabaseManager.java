package server.db;

import common.model.*;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.sql.*;
import java.time.ZonedDateTime;
import java.util.HashMap;
import java.util.Map;

public class DatabaseManager {
    private static final Logger logger = LogManager.getLogger(DatabaseManager.class);

    private final String url;
    private final String user;
    private final String password;
    private static final String DB_HOST     = "localhost";
    private static final String DB_NAME     = "postgres";
    private static final String DB_USER     = "postgres";
    private static final String DB_PASSWORD = "2021";

    public DatabaseManager() {
        this.user     = DB_USER;
        this.password = DB_PASSWORD;
        this.url      = "jdbc:postgresql://" + DB_HOST + "/" + DB_NAME + "?sslmode=disable";
        logger.info("Параметры БД: " + url + " / user=" + user);
    }

    private static String getEnvOrDefault(String name, String def) {
        String v = System.getenv(name);
        return (v != null && !v.isBlank()) ? v : def;
    }

    public Connection getConnection() throws SQLException {
        return DriverManager.getConnection(url, user, password);
    }


    public void initSchema() {
        try (Connection conn = getConnection(); Statement st = conn.createStatement()) {

            // таблица пользователей
            st.execute("""
                CREATE TABLE IF NOT EXISTS users (
                    id       SERIAL PRIMARY KEY,
                    login    VARCHAR(100) NOT NULL UNIQUE,
                    password VARCHAR(64)  NOT NULL
                )
            """);

            // sequence для id групп
            st.execute("CREATE SEQUENCE IF NOT EXISTS study_groups_id_seq START 1");

            // таблица учебных групп
            st.execute("""
                CREATE TABLE IF NOT EXISTS study_groups (
                    id                  BIGINT PRIMARY KEY DEFAULT nextval('study_groups_id_seq'),
                    name                VARCHAR(255) NOT NULL,
                    coord_x             BIGINT NOT NULL,
                    coord_y             DOUBLE PRECISION NOT NULL,
                    creation_date       TIMESTAMPTZ NOT NULL,
                    students_count      INT NOT NULL,
                    should_be_expelled  BIGINT NOT NULL,
                    form_of_education   VARCHAR(50),
                    semester_enum       VARCHAR(50) NOT NULL,
                    admin_name          VARCHAR(255),
                    admin_weight        BIGINT,
                    admin_nationality   VARCHAR(50),
                    owner_login         VARCHAR(100) NOT NULL
                )
            """);

            logger.info("Схема БД инициализирована.");
        } catch (SQLException e) {
            logger.error("Ошибка инициализации схемы БД: " + e.getMessage(), e);
            throw new RuntimeException(e);
        }
    }

    public boolean registerUser(String login, String passwordHash) {
        String sql = "INSERT INTO users (login, password) VALUES (?, ?)";
        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, login);
            ps.setString(2, passwordHash);
            ps.executeUpdate();
            return true;
        } catch (SQLException e) {
            if (e.getSQLState().startsWith("23")) { // unique violation
                return false;
            }
            logger.error("Ошибка регистрации пользователя: " + e.getMessage(), e);
            throw new RuntimeException(e);
        }
    }

    /**
     * проверяет учётные данные пользователя
     */
    public boolean authenticate(String login, String passwordHash) {
        String sql = "SELECT 1 FROM users WHERE login = ? AND password = ?";
        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, login);
            ps.setString(2, passwordHash);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        } catch (SQLException e) {
            logger.error("Ошибка аутентификации: " + e.getMessage(), e);
            throw new RuntimeException(e);
        }
    }

    /**
     * проверяет, существует ли пользователь с указанным логином
     */
    public boolean userExists(String login) {
        String sql = "SELECT 1 FROM users WHERE login = ?";
        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, login);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        } catch (SQLException e) {
            logger.error("Ошибка проверки пользователя: " + e.getMessage(), e);
            throw new RuntimeException(e);
        }
    }


    /**
     * загружает всю коллекцию из БД в память
     */
    public Map<Long, StudyGroup> loadCollection() {
        Map<Long, StudyGroup> collection = new HashMap<>();
        String sql = "SELECT * FROM study_groups ORDER BY id";
        try (Connection conn = getConnection();
             Statement st = conn.createStatement();
             ResultSet rs = st.executeQuery(sql)) {

            while (rs.next()) {
                StudyGroup sg = mapRow(rs);
                collection.put(sg.getId(), sg);
            }
            logger.info("Загружено групп из БД: " + collection.size());
        } catch (SQLException e) {
            logger.error("Ошибка загрузки коллекции: " + e.getMessage(), e);
            throw new RuntimeException(e);
        }
        return collection;
    }

    /**
     * вставляет новую группу в БД. ID генерируется sequence
     */
    public StudyGroup insertGroup(StudyGroup sg, String ownerLogin) {
        String sql = """
            INSERT INTO study_groups
              (name, coord_x, coord_y, creation_date, students_count,
               should_be_expelled, form_of_education, semester_enum,
               admin_name, admin_weight, admin_nationality, owner_login)
            VALUES (?,?,?,?,?,?,?,?,?,?,?,?)
            RETURNING id
        """;
        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ZonedDateTime now = ZonedDateTime.now();
            fillGroupParams(ps, sg, ownerLogin, now);

            try (ResultSet rs = ps.executeQuery()) {
                rs.next();
                long newId = rs.getLong("id");
                return new StudyGroup(newId, sg.getName(), sg.getCoordinates(), now,
                        sg.getStudentsCount(), sg.getShouldBeExpelled(),
                        sg.getFormOfEducation(), sg.getSemesterEnum(), sg.getGroupAdmin());
            }
        } catch (SQLException e) {
            logger.error("Ошибка вставки группы: " + e.getMessage(), e);
            throw new RuntimeException(e);
        }
    }

    /**
     * обновляет группу в БД
     */
    public boolean updateGroup(StudyGroup sg, String ownerLogin) {
        String sql = """
            UPDATE study_groups SET
              name=?, coord_x=?, coord_y=?, creation_date=?, students_count=?,
              should_be_expelled=?, form_of_education=?, semester_enum=?,
              admin_name=?, admin_weight=?, admin_nationality=?
            WHERE id=? AND owner_login=?
        """;
        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, sg.getName());
            ps.setLong(2, sg.getCoordinates().getX());
            ps.setDouble(3, sg.getCoordinates().getY());
            ps.setObject(4, sg.getCreationDate().toOffsetDateTime());
            ps.setInt(5, sg.getStudentsCount());
            ps.setLong(6, sg.getShouldBeExpelled());
            ps.setString(7, sg.getFormOfEducation() != null ? sg.getFormOfEducation().name() : null);
            ps.setString(8, sg.getSemesterEnum().name());
            if (sg.getGroupAdmin() != null) {
                ps.setString(9, sg.getGroupAdmin().getName());
                ps.setLong(10, sg.getGroupAdmin().getWeight());
                ps.setString(11, sg.getGroupAdmin().getNationality() != null
                        ? sg.getGroupAdmin().getNationality().name() : null);
            } else {
                ps.setNull(9, Types.VARCHAR);
                ps.setNull(10, Types.BIGINT);
                ps.setNull(11, Types.VARCHAR);
            }
            ps.setLong(12, sg.getId());
            ps.setString(13, ownerLogin);

            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            logger.error("Ошибка обновления группы: " + e.getMessage(), e);
            throw new RuntimeException(e);
        }
    }

    /**
     * удаляет группу по id
     */
    public boolean deleteGroup(long id, String ownerLogin) {
        String sql = "DELETE FROM study_groups WHERE id=? AND owner_login=?";
        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, id);
            ps.setString(2, ownerLogin);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            logger.error("Ошибка удаления группы: " + e.getMessage(), e);
            throw new RuntimeException(e);
        }
    }

    /**
     * удаляет все группы, принадлежащие пользователю
     */
    public int clearByOwner(String ownerLogin) {
        String sql = "DELETE FROM study_groups WHERE owner_login=?";
        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, ownerLogin);
            return ps.executeUpdate();
        } catch (SQLException e) {
            logger.error("Ошибка очистки коллекции: " + e.getMessage(), e);
            throw new RuntimeException(e);
        }
    }

    /**
     * возвращает логин владельца группы
     */
    public String getOwnerLogin(long id) {
        String sql = "SELECT owner_login FROM study_groups WHERE id=?";
        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return rs.getString("owner_login");
                return null;
            }
        } catch (SQLException e) {
            logger.error("Ошибка получения владельца: " + e.getMessage(), e);
            throw new RuntimeException(e);
        }
    }


    private void fillGroupParams(PreparedStatement ps, StudyGroup sg,
                                 String ownerLogin, ZonedDateTime creationDate) throws SQLException {
        ps.setString(1, sg.getName());
        ps.setLong(2, sg.getCoordinates().getX());
        ps.setDouble(3, sg.getCoordinates().getY());
        ps.setObject(4, creationDate.toOffsetDateTime());
        ps.setInt(5, sg.getStudentsCount());
        ps.setLong(6, sg.getShouldBeExpelled());
        ps.setString(7, sg.getFormOfEducation() != null ? sg.getFormOfEducation().name() : null);
        ps.setString(8, sg.getSemesterEnum().name());
        if (sg.getGroupAdmin() != null) {
            ps.setString(9, sg.getGroupAdmin().getName());
            ps.setLong(10, sg.getGroupAdmin().getWeight());
            ps.setString(11, sg.getGroupAdmin().getNationality() != null
                    ? sg.getGroupAdmin().getNationality().name() : null);
        } else {
            ps.setNull(9, Types.VARCHAR);
            ps.setNull(10, Types.BIGINT);
            ps.setNull(11, Types.VARCHAR);
        }
        ps.setString(12, ownerLogin);
    }

    private StudyGroup mapRow(ResultSet rs) throws SQLException {
        long id = rs.getLong("id");
        String name = rs.getString("name");
        long cx = rs.getLong("coord_x");
        double cy = rs.getDouble("coord_y");
        Coordinates coords = new Coordinates(cx, cy);

        ZonedDateTime creationDate = rs.getObject("creation_date",
                java.time.OffsetDateTime.class).toZonedDateTime();

        int studentsCount = rs.getInt("students_count");
        long shouldBeExpelled = rs.getLong("should_be_expelled");

        String foeStr = rs.getString("form_of_education");
        FormOfEducation foe = foeStr != null ? FormOfEducation.valueOf(foeStr) : null;

        Semester semester = Semester.valueOf(rs.getString("semester_enum"));

        String adminName = rs.getString("admin_name");
        Person admin = null;
        if (adminName != null) {
            long adminWeight = rs.getLong("admin_weight");
            String natStr = rs.getString("admin_nationality");
            Country nat = natStr != null ? Country.valueOf(natStr) : null;
            admin = new Person(adminName, adminWeight, nat);
        }

        return new StudyGroup(id, name, coords, creationDate,
                studentsCount, shouldBeExpelled, foe, semester, admin);
    }
}
