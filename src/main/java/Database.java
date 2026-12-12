import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.HashMap;

public class Database {

    private Connection connection;

    // Подключение к файлу БД. Если файла нет, SQLite создаст его сам
    public Database(String fileName) {
        try {
            connection = DriverManager.getConnection("jdbc:sqlite:" + fileName);
        } catch (SQLException e) {
            System.out.println("Ошибка подключения к БД: " + e.getMessage());
        }
    }

    // Создаём две таблицы: регионы и спортивные объекты
    public void createTables() {
        try {
            Statement statement = connection.createStatement();
            statement.execute("DROP TABLE IF EXISTS sport_objects");
            statement.execute("DROP TABLE IF EXISTS regions");
            statement.execute("CREATE TABLE regions ("
                    + "id INTEGER PRIMARY KEY, "
                    + "name TEXT NOT NULL UNIQUE)");
            statement.execute("CREATE TABLE sport_objects ("
                    + "id INTEGER PRIMARY KEY, "
                    + "name TEXT NOT NULL, "
                    + "address TEXT, "
                    + "registry_date TEXT, "
                    + "region_id INTEGER, "
                    + "FOREIGN KEY (region_id) REFERENCES regions(id))");
            statement.close();
        } catch (SQLException e) {
            System.out.println("Ошибка создания таблиц: " + e.getMessage());
        }
    }

    // Сохраняем все объекты в БД
    public void saveAll(ArrayList<SportObject> list) {
        try {
            // одна транзакция на всё сохранение, так намного быстрее
            connection.setAutoCommit(false);

            PreparedStatement regionStatement = connection.prepareStatement(
                    "INSERT INTO regions (id, name) VALUES (?, ?)");
            PreparedStatement objectStatement = connection.prepareStatement(
                    "INSERT INTO sport_objects (id, name, address, registry_date, region_id) VALUES (?, ?, ?, ?, ?)");

            // номера регионов: название региона - его id
            HashMap<String, Integer> regionIds = new HashMap<>();

            for (SportObject o : list) {
                String region = o.getRegion();
                // "г. Москва" и "Москва" - один и тот же регион
                if (region.equals("г. Москва")) {
                    region = "Москва";
                }

                // если такого региона ещё нет в таблице, добавляем его
                if (!region.isEmpty() && !regionIds.containsKey(region)) {
                    int newId = regionIds.size() + 1;
                    regionIds.put(region, newId);
                    regionStatement.setInt(1, newId);
                    regionStatement.setString(2, region);
                    regionStatement.executeUpdate();
                }

                // добавляем сам объект
                objectStatement.setInt(1, o.getNumber());
                objectStatement.setString(2, o.getName());
                objectStatement.setString(3, o.getAddress());
                objectStatement.setString(4, o.getDate());
                if (region.isEmpty()) {
                    // в файле у объекта не указан регион
                    objectStatement.setNull(5, java.sql.Types.INTEGER);
                } else {
                    objectStatement.setInt(5, regionIds.get(region));
                }
                objectStatement.executeUpdate();
            }

            connection.commit();
            connection.setAutoCommit(true);
            regionStatement.close();
            objectStatement.close();
        } catch (SQLException e) {
            System.out.println("Ошибка сохранения данных: " + e.getMessage());
        }
    }

    // Сколько строк в таблице (для проверки)
    public int count(String tableName) {
        int result = 0;
        try {
            Statement statement = connection.createStatement();
            ResultSet resultSet = statement.executeQuery("SELECT COUNT(*) FROM " + tableName);
            if (resultSet.next()) {
                result = resultSet.getInt(1);
            }
            resultSet.close();
            statement.close();
        } catch (SQLException e) {
            System.out.println("Ошибка запроса: " + e.getMessage());
        }
        return result;
    }

    // Запрос: сколько объектов в каждом регионе (Москва и Московская область считаются вместе)
    private static final String COUNTS_SQL =
            "SELECT CASE WHEN r.name IN ('Москва', 'Московская область') "
                    + "THEN 'Москва и Московская область' ELSE r.name END AS region, "
                    + "COUNT(*) AS cnt "
                    + "FROM sport_objects s JOIN regions r ON s.region_id = r.id "
                    + "GROUP BY region";

    // Запрос 1: количество объектов по регионам (от большего к меньшему)
    public ArrayList<RegionCount> getCounts() {
        return runCountsQuery(COUNTS_SQL + " ORDER BY cnt DESC");
    }

    // Запрос 3: первые n регионов с самым большим количеством объектов
    public ArrayList<RegionCount> getTopRegions(int n) {
        return runCountsQuery(COUNTS_SQL + " ORDER BY cnt DESC LIMIT " + n);
    }

    // Запрос 2: среднее количество объектов в регионе
    public double getAverage() {
        double result = 0;
        try {
            Statement statement = connection.createStatement();
            ResultSet resultSet = statement.executeQuery("SELECT AVG(cnt) FROM (" + COUNTS_SQL + ")");
            if (resultSet.next()) {
                result = resultSet.getDouble(1);
            }
            resultSet.close();
            statement.close();
        } catch (SQLException e) {
            System.out.println("Ошибка запроса: " + e.getMessage());
        }
        return result;
    }

    // Выполняет запрос и превращает результат в список RegionCount
    private ArrayList<RegionCount> runCountsQuery(String sql) {
        ArrayList<RegionCount> list = new ArrayList<>();
        try {
            Statement statement = connection.createStatement();
            ResultSet resultSet = statement.executeQuery(sql);
            while (resultSet.next()) {
                list.add(new RegionCount(resultSet.getString("region"), resultSet.getInt("cnt")));
            }
            resultSet.close();
            statement.close();
        } catch (SQLException e) {
            System.out.println("Ошибка запроса: " + e.getMessage());
        }
        return list;
    }

    public void close() {
        try {
            connection.close();
        } catch (SQLException e) {
            System.out.println("Ошибка закрытия БД: " + e.getMessage());
        }
    }
}