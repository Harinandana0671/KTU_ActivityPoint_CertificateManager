package config;

public class DatabaseConfig {
    // Database connection parameters
    public static final String DB_URL = "jdbc:mysql://localhost:3306/ktu_activity_cert_manager";
    public static final String DB_USERNAME = "root";
    public static final String DB_PASSWORD = "";
    public static final String DB_DRIVER = "com.mysql.cj.jdbc.Driver";

    // Application constants
    public static final String APP_TITLE = "KTU Activity Point & Certificate Manager";
    public static final String APP_VERSION = "1.0.0";

    // Activity point constants based on KTU requirements
    public static final int MIN_ACTIVITY_POINTS_REGULAR = 100;
    public static final int MIN_ACTIVITY_POINTS_LATERAL = 75;
    public static final int MAX_POINTS_PER_CATEGORY = 60;
    public static final int MAX_POINTS_SPECIAL_CATEGORIES = 80; // For Level IV & V winning

    // Certificate constants
    public static final String CERT_OUTPUT_PATH = "certificates/";
    public static final String REPORT_OUTPUT_PATH = "reports/";
}