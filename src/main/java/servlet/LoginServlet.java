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
	 * @see HttpServlet#doGet(HttpServletRequest request, HttpServletResponse response)
	 */
	// GET：ログイン画面を表示する
	// ← URL を直接開く、ログインしていない人が /members などを開いたときの redirect、ログアウト後の redirect で来る
	@Override
	protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
		// すでにログインしている人には、ログイン画面を出さずに一覧へ行ってもらう
		if (request.getSession().getAttribute(SessionKeys.LOGIN_ACCOUNT) != null) {
			response.sendRedirect("members");
			return;
		}
		request.getRequestDispatcher(LOGIN_JSP).forward(request, response);
	}

	
	/**
	 * @see HttpServlet#doPost(HttpServletRequest request, HttpServletResponse response)
	 */
	// POST：「ログイン」ボタンが押された時
	// ← login.jsp のフォーム（loginId, password）
	// ※ GET だとパスワードが URL に載り、履歴やログに残ってしまうので、必ず POST にする
	@Override
	protected void doPost(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
		request.setCharacterEncoding("UTF-8");
		
		// ① 入力値を受け取る
		String loginId = request.getParameter("loginId");
		String password = request.getParameter("password");
		
		// ② 未入力チェック（空なら DB に聞くまでもない。null のまま進むと verify で NullPointerException）
				// ※ loginId は isBlank：スペースだけも未入力とみなす
				// ※ password は isEmpty：スペースもパスワードの文字になりうるので、そのまま照合に回す
				// ※ null チェックを先に書く（null に対して isBlank() を呼ぶと NullPointerException）
		if (loginId == null || loginId.isBlank() || password == null || password.isEmpty()) {
			showError(request, response, loginId, "ログインIDとパスワードを入力してください");
			return;
		}
		
		// ③ ログイン ID でアカウントを探す（いなければ null）
		Account account;
		try {
			account = AccountDao.findByLoginId(loginId);
		} catch (SQLException e) {
			throw new ServletException(e);
		}
		
		// ④ 照合する（「いない」または「パスワードが違う」なら NG）
		// ※ || は左が true なら右を実行しない → account が null のとき getPasswordHash() は呼ばれない
		//   左右を逆に書くと NullPointerException になる
		// ※ どちらが間違いかは教えない。「ID が違います」と出すと、存在する ID を探る手がかりになる
		if (account == null || !PasswordUtil.verify(password, account.getPasswordHash())) {
			showError(request, response, loginId, "ログインIDまたはパスワードが違います");
			return;
		}
		
		// ==== ここから下は、ログイン成功 ====
		
		// ⑤ session を用意する（無ければ作る。無いまま changeSessionId を呼ぶと例外になる）
		HttpSession session = request.getSession();
		
		// ⑥ セッション ID（JSESSIONID）を新しい番号に替える（中身はそのまま）
		// ※ 攻撃者が先に用意した番号でログインさせ、その番号で成りすます攻撃を防ぐ（セッション固定攻撃）
		request.changeSessionId();
		
		// ⑦ ハッシュはもう使わないので、session に入れる前に消しておく
		// ※ DB のデータは変わらない（このオブジェクトの値を null にしただけ）
		account.setPasswordHash(null);
		
		// ⑧ 「ログイン中の人」として session に入れる → これがログインした印になる
		// ※ 次のリクエスト以降も覚えておきたいので、request ではなく session
		session.setAttribute(SessionKeys.LOGIN_ACCOUNT, account);
		
		// ⑨ 一覧へ redirect（PRG パターン。forward だと F5 でパスワードがもう一度送られる）
		response.sendRedirect("members");
	}
	
	// ログイン画面に、エラーメッセージを付けて戻す
	// ※ この画面で1回使うだけなので request + forward
	private void showError(HttpServletRequest request, HttpServletResponse response, String loginId, String error) throws ServletException, IOException {
		request.setAttribute("error", error);
		// ID は入力し直さなくていいように戻す（パスワードは戻さない）
		request.setAttribute("loginId", loginId);
		
		request.getRequestDispatcher(LOGIN_JSP).forward(request, response);
	}

}
