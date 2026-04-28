package servlet;

import entity.GetUsername;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import util.BaseDaoUtil;
import util.ResultJsonServletUtil;

import java.io.IOException;

@WebServlet("/getUsernameByNote")
public class GetUsernameByNoteServlet extends HttpServlet {
    @Override
    protected void service(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        String nId = req.getParameter("noteId");
        if(nId == null) {
            ResultJsonServletUtil.writeJson(resp,new ResultJsonServletUtil("或许笔记id失败",false));
            return;
        }
        Integer noteId;
        try {
            noteId = Integer.parseInt(nId.trim());
        } catch (NumberFormatException e) {
            ResultJsonServletUtil.writeJson(resp, new ResultJsonServletUtil("笔记ID必须是数字", false));
            return;
        }

        String sql = "SELECT users.username FROM notes JOIN users ON notes.userId = users.id WHERE notes.id = ?";
        GetUsername s = BaseDaoUtil.executeQuerySingle(GetUsername.class, sql, noteId);
        if(s!=null){
            ResultJsonServletUtil.writeJson(resp,new ResultJsonServletUtil("查询成功",true,s.getUsername()));
        }else{
            ResultJsonServletUtil.writeJson(resp,new ResultJsonServletUtil("查询失败",false));
            return;
        }
    }
}
