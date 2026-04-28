package servlet;


import jakarta.servlet.annotation.MultipartConfig;
import jakarta.servlet.http.*;
import util.BaseDaoUtil;
import util.ResultJsonServletUtil;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;

@MultipartConfig(  // 添加这个注解
maxFileSize = 1024 * 1024 * 10,  // 最大文件大小 10MB
maxRequestSize = 1024 * 1024 * 20,  // 最大请求大小 20MB
fileSizeThreshold = 1024 * 1024  // 内存阈值 1MB
)
@WebServlet("/importFileToMyNote")
public class ImportFileToMyNoteServlet extends HttpServlet {
    @Override
    protected void service(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        //获取session
        HttpSession session = req.getSession(false);
        Integer userId = (Integer)session.getAttribute("userId");
        if(session==null||userId==null){
            ResultJsonServletUtil.writeJson(resp,new ResultJsonServletUtil("请先登录",false));
            return;
        }

        //获得和处理文件部分和标题部分
        //getPart从请求体中获取file类型的属性，并解析multipart格式，通过字段名读取字段值以及头部信息
        //字段值可以通过inputStream进行提取
        Part filePart = req.getPart("file");
        Part titlePart = req.getPart("title");

        String title = "";
        String content = "";

        if(titlePart!=null){
            title = readPartContent(titlePart).trim();
        }

        if(filePart!=null&&filePart.getSize()>0){
            String fileName = getReallyFileName(filePart);
            if(fileName!=null&&(fileName.endsWith(".txt")||fileName.endsWith(".md"))){
                content = readPartContent(filePart);
                if(title.isEmpty()){
                    title = fileName.substring(0,fileName.lastIndexOf("."));
                }
            }else{
                ResultJsonServletUtil.writeJson(resp,new ResultJsonServletUtil("文件名不存在或文件类型错误",false));
                return;
            }
        }else{
            ResultJsonServletUtil.writeJson(resp,new ResultJsonServletUtil("请选择文件",false));
            return;
        }

        //验证标题
        if(title.isEmpty()){
            ResultJsonServletUtil.writeJson(resp,new ResultJsonServletUtil("请输入标题",false));
            return;
        }

        //导入文件
        String sql = "INSERT INTO notes(userId , title ,content) values(?,?,?)";

            int update = BaseDaoUtil.executeUpdate(sql, userId, title, content);
            if(update>0){
                ResultJsonServletUtil.writeJson(resp,new ResultJsonServletUtil("导入成功",true));
            }else{
                ResultJsonServletUtil.writeJson(resp,new ResultJsonServletUtil("导入失败",false));
            }
    }

    private String readPartContent(Part part) throws IOException {
        //getInputStream()  获取输入流
        try(InputStream ipts = part.getInputStream()){
            //readAllBytes()  一次性读取所有字节数据
            byte[] bytes = ipts.readAllBytes();
            return new String(bytes, StandardCharsets.UTF_8);
        }
    }

    private String getReallyFileName(Part part){
        String smfn = part.getSubmittedFileName();
        //getSubmittedFileName()  是用于获取上传文件的原始文件名的方法。
        return smfn!=null?smfn.toLowerCase():null;
    }
}
