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

@WebServlet("/deleteMyNote")
public class DeleteMyNoteServlet extends HttpServlet {
    @Override
    protected void service(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        //获取session，验证登录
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

        //验证笔记id
        String noteId = req.getParameter("id");
        if (noteId == null || !noteId.matches("\\d+")) {
            ResultJsonServletUtil.writeJson(resp, new ResultJsonServletUtil("笔记Id无效", false));
            return;
        }

        //验证笔记是否属于用户
        String sql = "SELECT * FROM notes WHERE id = ? AND userId = ?";
        Notes note = BaseDaoUtil.executeQuerySingle(Notes.class, sql, noteId, userId);
        if (note == null) {
            ResultJsonServletUtil.writeJson(resp, new ResultJsonServletUtil("笔记不存在或无权操作", false));
        } else {
            String sql2 = "DELETE FROM notes WHERE id = ? AND userId = ?";
            int update = BaseDaoUtil.executeUpdate(sql2, noteId, userId);
            if (update > 0) {
                ResultJsonServletUtil.writeJson(resp, new ResultJsonServletUtil("笔记删除成功", true));
            } else {
                ResultJsonServletUtil.writeJson(resp, new ResultJsonServletUtil("笔记删除失败", false));

            }
        }

    }
}
