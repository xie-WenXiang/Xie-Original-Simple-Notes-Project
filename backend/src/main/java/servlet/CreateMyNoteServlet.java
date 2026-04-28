package servlet;

import jakarta.servlet.http.HttpSession;
import util.BaseDaoUtil;
import util.ResultJsonServletUtil;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;

@WebServlet("/createMyNote")
public class CreateMyNoteServlet extends HttpServlet {
    @Override
    protected void service(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        HttpSession reqSession = req.getSession(false);
        if (reqSession == null || reqSession.getAttribute("userId") == null) {
            ResultJsonServletUtil.writeJson(resp, new ResultJsonServletUtil("请先登录", false));
            return;
        }

        Integer userId = (Integer) reqSession.getAttribute("userId");
        String title = req.getParameter("title");
        String content = req.getParameter("content");

        if (title == null || title.trim().isEmpty()) {
            ResultJsonServletUtil.writeJson(resp, new ResultJsonServletUtil("笔记标题不能为空", false));
            return;
        }


        String sql = "insert into notes(userId,title,content) values(?,?,?)";
        int update = BaseDaoUtil.executeUpdate(sql, userId, title, content);
        if (update > 0) {
            ResultJsonServletUtil.writeJson(resp, new ResultJsonServletUtil("笔记发布成功", true));
        } else {
            ResultJsonServletUtil.writeJson(resp, new ResultJsonServletUtil("笔记发布异常", false));

        }


    }
}
