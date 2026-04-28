package filter;

import jakarta.servlet.*;
import jakarta.servlet.annotation.WebFilter;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import java.io.IOException;
import java.util.HashSet;
import util.ResultJsonServletUtil;

@WebFilter("/*")
//注意：WebFilter和WebServlet是相对于上下文路径来执行的，就是其实也包括html，css，js，jpg这些文件
//这里的 "/*" 相当于每次都要过滤，每跳转一个路径或网站都要经过该过滤器，doFilter放行下一个页面，否则无法进行下一个页面

//第一个if，主要放行静态页，登录页和注册页等基本用户必须的操作页面，不能过滤，不然用户无法进入网站
//第二个if，主要放心核心页面，只有用户登录了才能进去访问，而是否登录取决于session

//session是每个用户专属的，每个浏览器都有独立的Cookie
//前端文件通过代理后端，实现文件过滤
public class AutoFilter implements Filter {
    private HashSet<String> filterOpen = new HashSet<>();

    @Override
    public void init(FilterConfig filterConfig) throws ServletException {
        // 添加不需要过滤的路径
        filterOpen.add("/regist");
        filterOpen.add("/login");
        filterOpen.add("/index.html");
        // 基于绝对路径写法，如果拼接在表单路径之后，会导致路径无法匹配，所以要注意写绝对路径的写法（这里的绝对路径是拼接在上下文路径的绝对路径）

        filterOpen.add("");   // 空路径，如 http://localhost:8080/
        filterOpen.add("/");  // 根路径，如 http://localhost:8080/
    }

    @Override
    public void doFilter(ServletRequest servletRequest, ServletResponse servletResponse, FilterChain filterChain)
            throws IOException, ServletException {

        HttpServletRequest req = (HttpServletRequest) servletRequest;
        HttpServletResponse resp = (HttpServletResponse) servletResponse;

        //放行OPTIONS预检请求，否则跨域请求会失败(这一步为了实现跨域检查)
        //req.getMethod()是获取 HTTP 请求的方法
        if ("OPTIONS".equalsIgnoreCase(req.getMethod())) {
            filterChain.doFilter(req, resp);
            return;
        }

        String path = req.getRequestURI().substring(req.getContextPath().length());
        // getRequestURI  包含上下文路径及其之后的全部路径，比如：/app/login
        // getContextPath()  上下文路径，比如：/app
        // 这一步的作用就是获取请求的文件的上下文路径之后的路径

        boolean pathAllowed = filterOpen.contains(path)
                // 这里其实就是filterOpen==path，只有在path是绝对路径的时候才能相等
                || path.startsWith("/src") || path.endsWith(".js") || path.endsWith(".css")
                || path.endsWith(".jpg") || path.endsWith(".png") || path.endsWith(".gif")
                || path.endsWith(".ico");
        // ico是网站标题前面的小图标，图标文件
        // 这里其实就是在给静态资源，可访问路径进行通行判断

        // 下面进行通行
        if (pathAllowed) {
            filterChain.doFilter(req, resp);
            return;
        }

        HttpSession session = req.getSession(false);
        if (session != null && session.getAttribute("userId") != null) {
            filterChain.doFilter(req, resp);
            // 这里传入参数req和resp是为了数据传递的一致性，比如：
            // 浏览器请求->filter->servlet->响应浏览器，这里的参数必须相同
        } else {
            resp.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
            // 设置状态码为401(未授权)
            ResultJsonServletUtil.writeJson(resp, new ResultJsonServletUtil("未识别到session-id", false));
        }
    }

        @Override
        public void destroy() {
        // 清理资源
    }
}