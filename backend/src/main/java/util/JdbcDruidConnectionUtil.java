package util;

import com.alibaba.druid.pool.DruidDataSourceFactory;

import javax.sql.DataSource;
import java.io.InputStream;
import java.sql.Connection;
import java.sql.SQLException;
import java.util.Properties;

public class JdbcDruidConnectionUtil {
    //DataSource连接池
    private static DataSource ds;

    static {
        Properties properties = new Properties();
        try (InputStream is = JdbcDruidConnectionUtil.class.getClassLoader()
                .getResourceAsStream("JdbcDruid.properties")) {

            if (is == null) {
                throw new RuntimeException("找不到JdbcDruid.properties配置文件");
            }
            properties.load(is);
            ds = DruidDataSourceFactory.createDataSource(properties);

        } catch (Exception e) {
            throw new RuntimeException("数据库连接池初始化失败", e);
        }
    }

    public static Connection getConnection() {
        if (ds == null) {
            throw new IllegalStateException("数据源未初始化，无法获取连接");
        }
        try {
            return ds.getConnection();
        } catch (SQLException e) {
            throw new RuntimeException("获取数据库连接失败: " + e.getMessage(), e);
        }
    }

}
