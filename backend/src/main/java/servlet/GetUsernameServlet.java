package servlet;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import util.ResultJsonServletUtil;

import java.io.IOException;

@WebServlet("/getUsername")
public class GetUsernameServlet extends HttpServlet {
    @Override
    protected void service(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        HttpSession session = req.getSession(false);
        if(session==null) {
            ResultJsonServletUtil.writeJson(resp, new ResultJsonServletUtil("请先登录", false));
            return;
        }
        String username = (String)session.getAttribute("username");
        if(username==null){
            ResultJsonServletUtil.writeJson(resp, new ResultJsonServletUtil("获取用户名失败", false));
            return;
        }else{
            ResultJsonServletUtil.writeJson(resp, new ResultJsonServletUtil("获取用户名成功", true,username));
            return;
        }
    }
}
