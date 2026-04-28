package servlet;

import util.ResultJsonServletUtil;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import java.io.IOException;

@WebServlet("/unlogin")
public class UnloginServlet extends HttpServlet {
    @Override
    protected void service(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        HttpSession reqSession = req.getSession(false);

        if(reqSession!=null){
            reqSession.invalidate();//销毁方法
        }

        ResultJsonServletUtil.writeJson(resp,new ResultJsonServletUtil("登出成功",true));

    }
}
