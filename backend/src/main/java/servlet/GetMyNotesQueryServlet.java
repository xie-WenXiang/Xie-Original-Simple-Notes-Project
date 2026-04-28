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

@WebServlet("/getMyNotesQuery")
public class GetMyNotesQueryServlet extends HttpServlet {
    @Override
    protected void service(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        HttpSession reqSession = req.getSession(false);
        if (reqSession == null || reqSession.getAttribute("userId") == null) {
            ResultJsonServletUtil.writeJson(resp, new ResultJsonServletUtil("请先登录", false));
            return;
        }
        Integer userId = (Integer) req.getSession().getAttribute("userId");
        String sql = "SELECT * FROM notes WHERE userId = ? ORDER BY updateTime DESC";

        List<Notes> myNotes = BaseDaoUtil.executeQuery(Notes.class, sql, userId);
        ResultJsonServletUtil.writeJson(resp, new ResultJsonServletUtil("查询表格成功", true, myNotes));
        //第二个需要传输数据的点


    }
}
