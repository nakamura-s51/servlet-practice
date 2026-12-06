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
		
		/**
		 * ログインしていなければログイン画面へ redirect し、していれば Servlet に進ませる
		 * ※ リクエストが来るたびに動く（GET でも POST でも、このメソッド1つを通る）
		 * ※ chain：この先につながっているもの（次のフィルターや Servlet）
		 */
		@Override
		protected void doFilter(HttpServletRequest request, HttpServletResponse response, FilterChain chain) throws IOException, ServletException {
			
			if (request.getSession().getAttribute(SessionKeys.LOGIN_ACCOUNT) == null) {
				// セッションにログインアカウントが無い（未ログイン）の場合、ログイン画面にリダイレクトして処理を終わる。
				response.sendRedirect("login");
				return;
			}
			
			// レスポンスヘッダーに「Cache-Control: no-store」を付けて、ブラウザのキャッシュに画面を保存させない
			// ※ ログアウト後に「戻る」を押しても、キャッシュに残った会員情報が表示されないようにする
			response.setHeader("Cache-Control", "no-store");
			
			// サーブレットに進む
			// ※ これを書き忘れると Servlet が動かず、画面が真っ白になる
			chain.doFilter(request, response);
		}
}
