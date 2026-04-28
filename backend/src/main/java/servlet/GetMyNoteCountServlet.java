package servlet;

import entity.Notes;
import util.BaseDaoUtil;
import util.ResultJsonServletUtil;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import java.io.IOException;
import java.util.List;

@WebServlet("/getMyNoteCount")
public class GetMyNoteCountServlet extends HttpServlet {
    @Override
    protected void service(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        HttpSession session = req.getSession(false);
        if (session == null) {
            ResultJsonServletUtil.writeJson(resp, new ResultJsonServletUtil("请先登录", false));
            return;
        }

        Integer userId = (Integer) session.getAttribute("userId");
        if (userId == null) {
            ResultJsonServletUtil.writeJson(resp, new ResultJsonServletUtil("用户ID不存在", false));
            return;
        }

        String sql = "SELECT * FROM notes WHERE userId = ?";
        List<Notes> notes = BaseDaoUtil.executeQuery(Notes.class, sql, userId);
        if (notes == null) {
            ResultJsonServletUtil.writeJson(resp, new ResultJsonServletUtil("找到笔记", true, 0));

        } else {
            ResultJsonServletUtil.writeJson(resp, new ResultJsonServletUtil("找到笔记", true, notes.size()));
        }
    }
}

