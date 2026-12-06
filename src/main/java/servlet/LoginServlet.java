package servlet;

import java.io.IOException;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import model.Account;
import service.AccountService;
import util.SessionKeys;

/**
 * ログインサーブレット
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
			// すでにログインしている場合は、会員一覧サーブレットへリダイレクトする
			response.sendRedirect("members");
			return;
		}
		// ログイン画面に処理を引き継ぐ
		request.getRequestDispatcher(LOGIN_JSP).forward(request, response);
	}

	
	/**
	 * ログイン処理を行う
	 * ※ パスワードが URL や履歴に残らないよう、POST で受け取る
	 */
	@Override
	protected void doPost(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
		// リクエストパラメータからログインIDとパスワードを取得する
		String loginId = request.getParameter("loginId");
		String password = request.getParameter("password");
		
		// 空白もパスワードの文字になりうるため、password は isEmpty で判定する
		if (loginId == null || loginId.isBlank() || password == null || password.isEmpty()) {
			// 未入力の場合その有無のエラーメッセージをshowErrorメソッドに渡し、処理を終了する
			showError(request, response, loginId, "ログインIDとパスワードを入力してください");
			return;
		}
		
		// アカウントの変数を用意する
		Account account;
		try {
			// ログインIDとパスワードを確かめる（照合とハッシュの削除はAccountServiceで行う）
			// ログインできたアカウント（パスワードのハッシュは消してある）。できなければ null を取得する
			account = new AccountService().login(loginId, password);
		} catch (Exception e) {
			// // 例外を ServletException に包んで投げる
			throw new ServletException(e);
		}
		
		if (account == null) {
			// ログインできなかった場合、その有無のエラーメッセージをshowErrorメソッドに渡し、処理を終了する
			// ※ 存在するログインIDを推測されないよう、どちらの誤りかは表示しない
			showError(request, response, loginId, "ログインIDまたはパスワードが違います");
			return;
		}
		
		// セッション が無いと changeSessionId で例外になるため、先に用意する
		HttpSession session = request.getSession();
		
		// セッション固定攻撃を防ぐため、ログイン成功時にセッション ID を変更する
		request.changeSessionId();
		
		// ハッシュをセッションに残さないよう、格納前に消す
		account.setPasswordHash(null);
		
		session.setAttribute(SessionKeys.LOGIN_ACCOUNT, account);
		// 会員一覧サーブレットへリダイレクト する(F5 での再送信を防ぐため　PRG)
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
		// エラーメッセージをリクエストに入れる
		request.setAttribute("error", error);
		// ログインIDをリクエストに入れる（パスワードは入れない）
		request.setAttribute("loginId", loginId);
		// ログイン画面に処理を引き継ぐ
		request.getRequestDispatcher(LOGIN_JSP).forward(request, response);
	}

}
