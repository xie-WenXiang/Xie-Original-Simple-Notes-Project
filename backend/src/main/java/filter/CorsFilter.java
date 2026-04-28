package filter;

import jakarta.servlet.*;
import jakarta.servlet.annotation.WebFilter;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.HashSet;
import java.util.Set;

// 解决后端CORS跨域问题
@WebFilter("/*")
public class CorsFilter implements Filter {

    // 允许的源列表，避免硬编码
    private static final Set<String> ALLOWED_ORIGINS = new HashSet<>();

    // 允许携带凭证时的特殊处理
    private static final boolean ALLOW_CREDENTIALS = true;

    static {
        // 初始化允许的来源
        ALLOWED_ORIGINS.add("http://localhost:5173");
        ALLOWED_ORIGINS.add("http://127.0.0.1:5173");
        // 可以根据需要添加更多
    }

    @Override
    public void init(FilterConfig filterConfig) throws ServletException {
        // 可以添加配置加载逻辑
        System.out.println("CORS过滤器已初始化，允许的来源: " + ALLOWED_ORIGINS);
    }

    @Override
    public void doFilter(ServletRequest servletRequest, ServletResponse servletResponse,
                         FilterChain filterChain) throws IOException, ServletException {

        HttpServletRequest request = (HttpServletRequest) servletRequest;
        HttpServletResponse response = (HttpServletResponse) servletResponse;

        // 获取请求来源
        String origin = request.getHeader("Origin");

        /*
        # 当前页面地址
        你在浏览器访问：http://localhost:5173

        # 发起的AJAX请求
        GET http://localhost:8080/api/users
        Origin: http://localhost:5173  # 浏览器自动添加(只有跨域才会有Origin)
         */

        //请求头类型示例：Origin请求来源，Host请求主机，Accept接受的响应类型，Content-Type请求体类型，Cookie

        // 设置允许的源
        if (origin != null && ALLOWED_ORIGINS.contains(origin)) {
            // 精确设置允许的源
            response.setHeader("Access-Control-Allow-Origin", origin);
        } else if (origin != null) {
            // 如果是非法的源，但又要允许请求，可以设置为null或不设置
            // 为了安全，这里不设置Access-Control-Allow-Origin，让浏览器阻止跨域
            // 如果希望允许所有，可以取消下面的注释
            // response.setHeader("Access-Control-Allow-Origin", "*");
        }
        // 如果origin为null（同源请求），不需要设置CORS头

        // 暴露自定义响应头
        response.setHeader("Access-Control-Expose-Headers", "Authorization, Content-Disposition, Content-Length");

        // 允许的HTTP方法
        response.setHeader("Access-Control-Allow-Methods", "GET, POST, PUT, DELETE, OPTIONS, PATCH");

        // 允许的请求头
        response.setHeader("Access-Control-Allow-Headers",
                "Content-Type, Authorization, X-Requested-With, Content-Length, Accept, Origin, X-CSRF-Token");

        // 当允许携带凭证时，Access-Control-Allow-Origin不能为通配符*
        if (ALLOW_CREDENTIALS) {
            response.setHeader("Access-Control-Allow-Credentials", "true");
        }

        // 预检请求缓存时间（秒）
        response.setHeader("Access-Control-Max-Age", "3600");

        // 修复Bug：添加Vary头，防止CDN缓存问题
        // 告诉代理服务器，根据Origin头的不同，响应也不同
        response.addHeader("Vary", "Origin");

        // 处理预检请求
        if ("OPTIONS".equalsIgnoreCase(request.getMethod())) {
            response.setStatus(HttpServletResponse.SC_OK);
            // 修复Bug：明确设置OPTIONS请求的Content-Type
            response.setContentType("text/plain;charset=UTF-8");
            response.setContentLength(0);
            return;  // 重要：直接返回，不继续过滤链
        }

        // 继续执行其他过滤器或Servlet
        filterChain.doFilter(request, response);
    }

    @Override
    public void destroy() {
        // 清理
        System.out.println("CORS过滤器已销毁");
    }
}