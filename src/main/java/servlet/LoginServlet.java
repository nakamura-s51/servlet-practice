package servlet;

import java.io.IOException;
import java.sql.SQLException;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import dao.AccountDao;
import model.Account;
import util.PasswordUtil;
import util.SessionKeys;

/**
 * ログイン
 * GET  /login                        → ログイン画面を表示
 * POST /login（loginId, password）   → OK なら一覧へ redirect、NG ならログイン画面に戻す
 */
@WebServlet("/login")
public class LoginServlet extends HttpServlet {
	private static final long serialVersionUID = 1L;
	private static final String LOGIN_JSP = "/WEB-INF/jsp/login.jsp";

	/**
	 * ログイン画面を表示する（ログイン済みの場合は一覧へ redirect）
	 */
	@Override
	protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
		if (request.getSession().getAttribute(SessionKeys.LOGIN_ACCOUNT) != null) {
			response.sendRedirect("members");
			return;
		}
		request.getRequestDispatcher(LOGIN_JSP).forward(request, response);
	}

	
	/**
	 * ログイン処理を行う
	 * ※ パスワードが URL や履歴に残らないよう、POST で受け取る
	 */
	@Override
	protected void doPost(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
		
		String loginId = request.getParameter("loginId");
		String password = request.getParameter("password");
		
		// 空白もパスワードの文字になりうるため、password は isEmpty で判定する
		if (loginId == null || loginId.isBlank() || password == null || password.isEmpty()) {
			showError(request, response, loginId, "ログインIDとパスワードを入力してください");
			return;
		}
		
		Account account;
		try {
			account = AccountDao.findByLoginId(loginId);
		} catch (SQLException e) {
			throw new ServletException(e);
		}
		
		// ※ 存在するログインIDを推測されないよう、どちらの誤りかは表示しない
		if (account == null || !PasswordUtil.verify(password, account.getPasswordHash())) {
			showError(request, response, loginId, "ログインIDまたはパスワードが違います");
			return;
		}
		
		// session が無いと changeSessionId で例外になるため、先に用意する
		HttpSession session = request.getSession();
		
		// セッション固定攻撃を防ぐため、ログイン成功時にセッション ID を変更する
		request.changeSessionId();
		
		// ハッシュをsessionに残さないよう、格納前に消す
		account.setPasswordHash(null);
		
		session.setAttribute(SessionKeys.LOGIN_ACCOUNT, account);
		// F5での再送信を防ぐため redirect する(PRG)
		response.sendRedirect("members");
	}
	
	/**
	 * ログイン画面に、エラーメッセージを付けて戻す
	 * @param request リクエスト
	 * @param response レスポンス
	 * @param loginId ログインID
	 * @param error エラーメッセージ
	 * @throws ServletException 画面表示に失敗した場合
	 * @throws IOException 入出力エラー
	 */
	private void showError(HttpServletRequest request, HttpServletResponse response, String loginId, String error) throws ServletException, IOException {
		request.setAttribute("error", error);
		// パスワードは画面に戻さない
		request.setAttribute("loginId", loginId);
		
		request.getRequestDispatcher(LOGIN_JSP).forward(request, response);
	}

}
