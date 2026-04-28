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

@WebServlet("/updateMyNote")
public class UpdateMyNoteServlet extends HttpServlet {
    @Override
    protected void service(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        //判断是否登录
        HttpSession session = req.getSession(false);
        Integer userId = (Integer) session.getAttribute("userId");
        if (session == null || userId == null) {
            ResultJsonServletUtil.writeJson(resp, new ResultJsonServletUtil("请先登录", false));
            return;
        }

        //判断笔记Id是否存在和正确
        String noteId = req.getParameter("id");
        if (noteId == null || !noteId.matches("\\d+")) {
            //正则表达式：\\d表示数字0-9，+表示多个
            ResultJsonServletUtil.writeJson(resp, new ResultJsonServletUtil("笔记Id无效", false));
            return;
        }

        //验证笔记是否属于该用户
        String title = req.getParameter("title");
        String content = req.getParameter("content");
        String sql = "SELECT * FROM notes WHERE id = ? AND userId = ?";

        Notes notes = BaseDaoUtil.executeQuerySingle(Notes.class, sql, noteId, userId);
        if (notes == null) {
            ResultJsonServletUtil.writeJson(resp, new ResultJsonServletUtil("笔记不存在或无权操作", false));
            return;
        } else {
            //更新操作
            String sql2 = "UPDATE notes SET title = ?, content = ? WHERE id = ? AND userId = ?";
            int update = BaseDaoUtil.executeUpdate(sql2, title, content, noteId, userId);
            if (update > 0) {
                ResultJsonServletUtil.writeJson(resp, new ResultJsonServletUtil("笔记修改成功", true));
            } else {
                ResultJsonServletUtil.writeJson(resp, new ResultJsonServletUtil("笔记修改失败", false));
                return;
            }
        }
    }
}
