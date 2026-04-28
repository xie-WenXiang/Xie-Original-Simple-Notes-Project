package util;

import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.servlet.http.HttpServletResponse;

import java.io.PrintWriter;

public class ResultJsonServletUtil {
    private String message;
    private boolean success;
    private Object data;//将数据类转换为json

    public ResultJsonServletUtil(String message, boolean success, Object data) {
        this.message = message;
        this.success = success;
        this.data = data;
    }

    public ResultJsonServletUtil(String message, boolean success) {
        this.message = message;
        this.success = success;
    }

    public ResultJsonServletUtil() {
    }

    public String getMessage() {
        return message;
    }

    public boolean getSuccess() {
        return success;
    }

    public Object getData() {
        return data;
    }

    public void setMessage(String message) {
        this.message = message;
    }

    public void setSuccess(boolean success) {
        this.success = success;
    }

    public void setData(Object data) {
        this.data = data;
    }

    public static void writeJson(HttpServletResponse response, ResultJsonServletUtil result){
        //01.设置服务器返回数据的类型，告诉服务器怎么处理数据
        response.setContentType("application/json;charset=utf-8");

        //02.将数据通过打印流，将数据打印到HTTP响应体中，最终发给浏览器
        // 使用try-with-resources自动关闭PrintWriter
        try (PrintWriter writer = response.getWriter()) {

            //03.ObjectMapper是对象和JSON互相转换的类
            // 将ObjectMapper提取为静态常量，避免每次创建
            //04.将对象转换的JSON，打印到响应体中
            writer.print(getObjectMapper().writeValueAsString(result));

            //05.强制将缓冲区中的数据立即发送到客户端
            writer.flush();

        } catch (Exception e) {
            throw new RuntimeException("写入JSON响应失败", e);
        }
    }

    // 避免每次调用都创建新实例，提高性能
    private static ObjectMapper getObjectMapper() {
        return OBJECT_MAPPER;
    }

    // 静态共享的ObjectMapper实例
    private static final ObjectMapper OBJECT_MAPPER = new ObjectMapper();
}