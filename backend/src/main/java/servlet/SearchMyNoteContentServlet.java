package servlet;

import entity.Notes;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import util.BaseDaoUtil;
import util.ResultJsonServletUtil;

import java.io.IOException;
import java.util.List;

@WebServlet("/searchMyNoteContent")
public class SearchMyNoteContentServlet extends HttpServlet {
    @Override
    protected void service(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        HttpSession session = req.getSession(false);
        if (session == null) {
            ResultJsonServletUtil.writeJson(resp, new ResultJsonServletUtil("请先登录", false));
            return;
        }
        String username = (String) session.getAttribute("username");
        if (username == null) {
            ResultJsonServletUtil.writeJson(resp, new ResultJsonServletUtil("获取用户名失败", false));
            return;
        }
        //获取关键字
        String keyword = req.getParameter("keyword");
        if (keyword == null || keyword.trim().isEmpty()) {
            ResultJsonServletUtil.writeJson(resp, new ResultJsonServletUtil("关键字不存在", false));
            return;
        }
        //去除左右空格
        keyword = keyword.trim();
        //模糊查询
        keyword = "%" + keyword + "%";

        String sql = "SELECT * FROM notes WHERE content LIKE ? ORDER BY updatetime DESC";

        List<Notes> noteList = BaseDaoUtil.executeQuery(Notes.class, sql, keyword);
        if (noteList == null || noteList.isEmpty()) {
            ResultJsonServletUtil.writeJson(resp, new ResultJsonServletUtil("笔记不存在", true, null));
        } else {
            ResultJsonServletUtil.writeJson(resp, new ResultJsonServletUtil("笔记存在", true, noteList));
        }
    }
}
