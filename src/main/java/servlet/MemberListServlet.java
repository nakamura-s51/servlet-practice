package servlet;

import java.io.IOException;
import java.sql.SQLException;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import dao.MemberDao;

/**
 * 会員一覧の表示と削除
 * GET  /members                       → 一覧を表示
 * POST /members（action=delete, id）  → 削除して、一覧へ redirect
 */
@WebServlet("/members")
public class MemberListServlet extends HttpServlet {
	private static final long serialVersionUID = 1L;

	/**
	 * @see HttpServlet#doGet(HttpServletRequest request, HttpServletResponse response)
	 */
	// GET:会員一覧を表示する
	// ← URL を直接開く、edit.jsp の「一覧へ戻る」、削除・更新後などの redirect で来る
	@Override
	protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
		// ==== ログインチェック ====
		// sessionにloginAccountが無い = ログインしていない　→　ログイン画面へ
		// ※　一番最初に書く　（後に書くと、チェックの前に削除などの処理が動いてしまう）
		if (request.getSession().getAttribute("loginAccount") == null) {
			response.sendRedirect("login");
			return; // sendRedirectは処理を止めないので必須
		}
		
		// ==== フラッシュメッセージ（「削除しました」など）====
		// redirect の前に doPost 等が session に入れたもの（request だと redirect で消えるため）
		HttpSession session = request.getSession();
		// sessionからメッセージを取り出して変数messageに入れる
		String message = (String) session.getAttribute("message");
		
		
		// session の "message" だけを消す（session 自体は残る）
		// ※ 消さないと、F5 で再読み込みするたびに同じメッセージが出てしまう
		session.removeAttribute("message");
		
		// session からは消したが list.jsp では表示したいので、このリクエストの間だけ request に置く
		request.setAttribute("message", message);
		
		// ==== 一覧を取得 ====
		try {
			// requestに"members"という名前で会員一覧リストを入れる
			request.setAttribute("members", MemberDao.findAll());
		} catch (SQLException e) {
			// doGet は ServletException / IOException しか投げられないので、包んで投げる
			// → Tomcat のエラー画面に「根本原因」として SQLException が表示される
			throw new ServletException(e);
		}
		// list.jsp に処理を引き継ぐ（同じ request を使うので message / members が届く）
		// ※ JSP は WEB-INF の中なので、ブラウザから直接は開けない＝必ずこの Servlet を通る
		request.getRequestDispatcher("/WEB-INF/jsp/member/list.jsp").forward(request, response);
	}

	
	/**
	 * @see HttpServlet#doPost(HttpServletRequest request, HttpServletResponse response)
	 */
	// POST 削除buttonが押された時
	// ← list.jsp の削除フォーム（hidden で action=delete と id が送られてくる）
	@Override
	protected void doPost(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
		// ==== ログインチェック ====
		// sessionにloginAccountが無い = ログインしていない　→　ログイン画面へ
		// ※　一番最初に書く　（後に書くと、チェックの前に削除などの処理が動いてしまう）
		if (request.getSession().getAttribute("loginAccount") == null) {
			response.sendRedirect("login");
			return; // sendRedirectは処理を止めないので必須
		}
		
		request.setCharacterEncoding("UTF-8");
		
		// どのボタンから来たか（今は delete だけだが、将来ほかの操作を増やせるように）
		String action = request.getParameter("action");
		
		if ("delete".equals(action)) {
			try {
				// hidden の id は文字列で届くので、int に変換する
				int id = Integer.parseInt(request.getParameter("id"));
				int count = MemberDao.delete(id); // 1：削除できた、0：もういなかった
				
				String message;
				if (count == 1) {
					message = "会員（ID：" + id + "）を削除しました";
				} else {
					message = "その会員はすでに削除されています";
				}
				// この後 redirect するので、request ではなく session に入れる（フラッシュメッセージ）
				request.getSession().setAttribute("message", message);
			} catch (NumberFormatException e) {
				// id が数字でない（hidden を書き換えられた等）→ 何もせず一覧へ
			} catch (SQLException e) {
				throw new ServletException(e);
			}
		}
		
		// PRG パターン（Post → Redirect → Get）
		// ※ forward で一覧を出すと、F5 で削除の POST がもう一度送られてしまうので redirect にする
		// → ブラウザが GET /members を送り直す → 上の doGet が動いてメッセージ付きで一覧表示
		response.sendRedirect("members");
	}

}


