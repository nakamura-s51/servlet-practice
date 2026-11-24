package filter;

import java.io.IOException;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebFilter;
import jakarta.servlet.http.HttpFilter;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import util.SessionKeys;

/**
	 * ログインチェックをするフィルター
	 * 【役割】Servlet が動く前に割り込み、ログインしていない人をログイン画面へ行かせる
	 */
	// ここに書いた URL にリクエストが来たとき、Servlet より先に動く
	// ※ /login は書かない。書くと「未ログイン → /login → 未ログイン → /login …」と無限に続いてしまう
	// ※ 画面を増やしたら、ここにも URL を足す（足し忘れると、未ログインでも見られてしまう）
	@WebFilter({"/members", "/member-edit", "/register"})
	public class LoginFilter extends HttpFilter{
		private static final long serialVersionUID = 1L;
		
		// リクエストが来るたびに動く（GETでもPOST でも、このメソッド１つを通る）
		// chain: この先に繋がっているもの（次のフィルターやServlet）
		protected void doFilter(HttpServletRequest request, HttpServletResponse response, FilterChain chain) throws IOException, ServletException {
			// ① session に loginAccount が無い = ログインしていない
			if (request.getSession().getAttribute(SessionKeys.LOGIN_ACCOUNT) == null) {
				response.sendRedirect("login");
				// ここで終わる = ③の chain.doFilter を呼ばない → Servlet は動かない
				return;
			}
			// ここまで来た = ログインしている人

			
			// ② ブラウザに「この画面を保存しないで」
			// → ログアウト後に「戻る」を押しても、会員情報が出ないようにする
			response.setHeader("Cache-Control", "no-store");
			
			// 「どうぞ」：もともと向かっていた Servlet に進ませる
			// ※ これを書き忘れると Servlet が動かず、画面が真っ白になる
			chain.doFilter(request, response);
		}
}
