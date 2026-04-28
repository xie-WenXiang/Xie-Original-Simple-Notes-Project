package util;

import java.lang.reflect.Field;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

//除了语法和函数问题，本类还有一个重要的问题，如果直接释放资源，如果在引用类的try范围内引用，try范围内发生错误会导致资源释放错误，所以必须在工具类就进行正确的释放资源
//所以为了解决这个问题，我将会采用两种常见的方法来释放资源：一种是try-finally，另一种是try-with-resources
public class BaseDaoUtil {
    //封装增删改
    public static int executeUpdate(String sql, Object... params) {
        try (
                //1.从连接池里面创建一个连接
                Connection connection = JdbcDruidConnectionUtil.getConnection();
                //2.创建一个sql语句执行对象
                PreparedStatement preparedStatement = connection.prepareStatement(sql)
        ) {
            //3.为占位符赋值
            if (params != null && params.length > 0) {
                for (int i = 1; i <= params.length; i++) {
                    preparedStatement.setObject(i, params[i - 1]);
                }
            }
            // 直接返回，不需要中间变量
            return preparedStatement.executeUpdate();

        } catch (SQLException e) {
            throw new RuntimeException("执行更新失败: " + e.getMessage(), e);
        }
    }

    //封装查多个
    public static <T> List<T> executeQuery(Class<T> c, String sql, Object... params) {
        try (
                //1.从连接池里面创建一个连接
                Connection connection = JdbcDruidConnectionUtil.getConnection();
                //2.创建一个sql语句执行对象
                PreparedStatement preparedStatement = connection.prepareStatement(sql)
        ) {
            //3.为占位符赋值
            if (params != null && params.length > 0) {
                for (int i = 1; i <= params.length; i++) {
                    preparedStatement.setObject(i, params[i - 1]);
                }
            }

            try (
                    //4.创建结果集对象
                    ResultSet resultSet = preparedStatement.executeQuery()
            ) {
                //5.创建数据库说明书对象
                ResultSetMetaData metaData = resultSet.getMetaData();
                int columnCount = metaData.getColumnCount();//获取列的数量
                //6.遍历
        /*
        创建集合List-->while+next()-->创建实例newInstance
        -->遍历字段-->获取元素getObject-->获取字段名getColumnName()
        -->反射属性c.getDeclaredField(字段名)-->放开私有化setAccessible(true)
        -->实体类更改元素set(tClass,value)-->放入集合List
        */
                ArrayList<T> resultList = new ArrayList<>();

                // 优化：预获取字段，提高性能
                Field[] fields = c.getDeclaredFields();
                for (Field field : fields) {
                    field.setAccessible(true);
                }

                while (resultSet.next()) {
                    T tClass = c.getDeclaredConstructor().newInstance();

                    for (int i = 1; i <= columnCount; i++) {
                        Object value = resultSet.getObject(i);//获取值

                        String param = metaData.getColumnLabel(i);//优化：用getColumnLabel支持别名

                        // 优化：查找匹配的字段（支持忽略大小写）
                        for (Field field : fields) {
                            if (field.getName().equalsIgnoreCase(param)) {
                                field.set(tClass, value);//更改属性内容
                                break;
                            }
                        }
                    }

                    resultList.add(tClass);
                }

                //7.返回结果集对象
                return resultList;

            }
        } catch (Exception e) {
            throw new RuntimeException("执行查询失败: " + e.getMessage(), e);
        }
    }

    //封装查单个
    public static <S> S executeQuerySingle(Class<S> c, String sql, Object... params) {
        List<S> s = executeQuery(c, sql, params);
        if (s.isEmpty()) {  // 优化：只检查isEmpty，不检查null
            return null;
        }
        return s.get(0);
    }
}