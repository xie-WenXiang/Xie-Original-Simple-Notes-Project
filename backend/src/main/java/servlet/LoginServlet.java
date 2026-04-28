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
import jakarta.servlet.http.HttpSession;
import java.io.IOException;

@WebServlet("/login")
public class LoginServlet extends HttpServlet {
    @Override
    protected void service(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        /*测试1*/
        System.out.println("=== 登录请求开始 ===");

        String username = req.getParameter("username");
        //getParameter可以接收前端HTTP的请求，包括FormData格式，但是不包括JSON格式
        //FromData是一种特殊的构建表单的数据格式
        String password = req.getParameter("password");

        /*测试2*/
        System.out.println("收到登录请求 - 用户名: " + username);

        String sql = "SELECT * FROM users WHERE username = ?";

        Users newUser = BaseDaoUtil.executeQuerySingle(Users.class, sql, username);
        /*测试3*/
        System.out.println("数据库查询结果: " + newUser);
        if (newUser != null) {
            /*测试4*/
            System.out.println("用户存在，开始验证密码");
            System.out.println("输入密码: " + password);
            System.out.println("数据库密码: " + newUser.getPassword());
            System.out.println("密码长度: " + (newUser.getPassword() != null ? newUser.getPassword().length() : 0));

            //if(BCrypt.verifyer().verify(newUser.getPassword().toCharArray(),password.toCharArray()).verified)
            //以上是错误的代码
            boolean verified = BCryptPasswordUtil.verify(password, newUser.getPassword());

            /*测试5*/
            System.out.println("密码验证结果: " + verified);

            if (verified) {
                HttpSession s = req.getSession();
                //相当于给过滤器一个通行证
                s.setAttribute("username", newUser.getUsername());
                s.setAttribute("userId", newUser.getId());
                s.setMaxInactiveInterval(60 * 30);
                //session用于储存，为了后序的“真正的登录”做准备

                ResultJsonServletUtil.writeJson(resp, new ResultJsonServletUtil("登录成功", true, newUser.getUsername()));
                //响应专门用于响应前端
                //这里是第一个需要传输数据的点
            } else {
                ResultJsonServletUtil.writeJson(resp, new ResultJsonServletUtil("密码错误", false));
            }
        } else {
            ResultJsonServletUtil.writeJson(resp, new ResultJsonServletUtil("用户不存在", false));
        }
    }
}
