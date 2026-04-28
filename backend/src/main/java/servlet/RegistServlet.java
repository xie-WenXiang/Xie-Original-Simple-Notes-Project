package servlet;
import entity.Users;
import util.BCryptPasswordUtil;
import util.BaseDaoUtil;
import util.ResultJsonServletUtil;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;

//Servlet是运行在服务器端的Java程序，专门接收和处理浏览器发送的HTTP请求，然后返回响应数据。

@WebServlet("/regist")
//Servlet的URL映射，不是网站入口。
public class RegistServlet extends HttpServlet {
    @Override
    protected void service(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        //获取前端发送的数据，进行数据验证和校核，实现注册
        String username = req.getParameter("username");
        String password = req.getParameter("password");
        //判断用户名和密码是否为空
        if (username == null || username.trim().isEmpty() || password == null || password.trim().isEmpty()) {
            ResultJsonServletUtil.writeJson(resp, new ResultJsonServletUtil("用户名和密码不能为空", false));
            return;
            //一定要返回，不然会继续运行
        }
        //trim()的作用是去除两端的空白
        username = username.trim();
        //检查用户名名是否存在

        String sql = "SELECT * FROM users WHERE username = ?";
        //为什么上面查询的一定要是*呢？
        //因为查什么，返回的实体类就只含有什么，所以为了严谨和避免空值，建议使用*
        Users u = BaseDaoUtil.executeQuerySingle(Users.class, sql, username);
        if (u != null) {
            ResultJsonServletUtil.writeJson(resp, new ResultJsonServletUtil("用户名已存在", false));
            return;
        }

        //插入新用户
        String solidPassword = BCryptPasswordUtil.encrypt(password);
        if (solidPassword == null) {
            ResultJsonServletUtil.writeJson(resp, new ResultJsonServletUtil("密码加密失败", false));
            return;
        }
        Users newUser = new Users(username, solidPassword);

        //cost是密码强度，一般10-12，后者是将密码转换为超长乱码
        //BCrypt.verifyer().verify().verified  验证密码是否正确，返回true或false

        String sql2 = "INSERT INTO users(username,password) VALUES(?,?)";
        int update = BaseDaoUtil.executeUpdate(sql2, newUser.getUsername(), newUser.getPassword());
        if (update > 0)
            ResultJsonServletUtil.writeJson(resp, new ResultJsonServletUtil("注册成功", true));
        else
            ResultJsonServletUtil.writeJson(resp, new ResultJsonServletUtil("注册失败", false));
    }
}
