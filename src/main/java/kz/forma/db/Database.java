package kz.forma.db;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;

public class Database {
    private final String url;
    private final String user;
    private final String password;

    public Database(String url, String user, String password) {
        this.url = url;
        this.user = user;
        this.password = password;
    }

    public static Database fromSettings() {
        String url = System.getenv("DB_URL");
        if (url != null) {
            return new Database(url, System.getenv("DB_USER"), System.getenv("DB_PASSWORD"));
        }

        String folder = System.getenv("LOCALAPPDATA");
        if (folder != null) {
            try {
                String secret = Files.readString(Path.of(folder, "FormaStore", "app.password")).strip();
                return new Database("jdbc:postgresql://127.0.0.1:55432/furniture_store", "forma_app", secret);
            } catch (IOException e) {
                throw new IllegalStateException("Сначала запустите scripts/start-db.ps1 или задайте DB_URL, DB_USER и DB_PASSWORD.", e);
            }
        }
        throw new IllegalStateException("Задайте DB_URL, DB_USER и DB_PASSWORD.");
    }

    public Connection open() throws SQLException {
        Properties settings = new Properties();
        if (user != null) settings.setProperty("user", user);
        if (password != null) settings.setProperty("password", password);
        settings.setProperty("connectTimeout", "5");
        settings.setProperty("socketTimeout", "20");
        return DriverManager.getConnection(url, settings);
    }
}
