package filter;

import java.io.IOException;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebFilter;
import jakarta.servlet.http.HttpFilter;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

/**
 * 文字コードを指定するフィルター
 * 役割：Servletが動く前に、POST の本文をUTF-8 で読むように指定する
 */
// "/*" は「全てのURLという意味」
// → Servletを増やしても、ここは直さなくて良い
@WebFilter("/*")
public class EncodingFilter extends HttpFilter {
	private static final long serialVersionUID = 1L;
	
	/**
	 * すべてのリクエストで、POST の本文を UTF-8 で読むように指定する
	 */
	@Override
	protected void doFilter(HttpServletRequest request, HttpServletResponse response, FilterChain chain) throws IOException, ServletException {
		// ① POST の本文を UTF-8 で読む
		// ※ 最初の getParameter より前でないと効かない → Servlet より先に動くフィルターが向いている
		request.setCharacterEncoding("UTF-8");
		
		// ② 次のフィルターや Servlet に進ませる
		// ※ 書き忘れると、全部の画面が真っ白になる（"/*" なので影響が大きい）
		chain.doFilter(request, response);
	}
}
