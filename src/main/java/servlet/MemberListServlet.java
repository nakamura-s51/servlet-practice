package servlet;

import java.io.IOException;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import service.MemberService;
import util.SessionKeys;

/**
 * 会員一覧の表示と削除
 * GET  /members                       → 一覧を表示
 * POST /members（action=delete, id）  → 削除して、一覧へ redirect
 */
@WebServlet("/members")
public class MemberListServlet extends HttpServlet {
	private static final long serialVersionUID = 1L;

	/**
	 * 会員一覧を表示する
	 * ※ URLを直接開く、edit.jsp の「一覧へ戻る」、削除・更新後などの redirect から来る
	 */
	@Override
	protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
		// セッションを取得する
		HttpSession session = request.getSession();
		// セッションからメッセージを取り出す
		// ※ 削除の後にredirectするので、requestではなくsessionに入っている
		String message = (String) session.getAttribute(SessionKeys.MESSAGE);
		
		// セッションの"message"属性を消す
		// ※ 残したままだとF5の度に同じメッセージが出るため
		session.removeAttribute(SessionKeys.MESSAGE);
		
		// セッションからは消したが list.jsp では表示したいので、このリクエストに入れる
		request.setAttribute("message", message);
		
		try {
			// 会員Serviceを生成する
			MemberService service = new MemberService();
			// 会員一覧を取得し、リクエストに"members"という名前で入れる
			request.setAttribute("members", service.findAll());
		} catch (Exception e) {
			// 例外をServletExceptionに包んで投げる
			// ※ doGet は ServletException と IOException しか投げられないため
			throw new ServletException(e);
		}
		// list.jsp に処理を引き継ぐ
		// ※ JSP は WEB-INF の中なので、ブラウザから直接は開けない＝必ずこの Servlet を通る
		request.getRequestDispatcher("/WEB-INF/jsp/member/list.jsp").forward(request, response);
	}

	
	/**
	 * 会員を削除する（削除ボタンが押された時）
	 * ※ list.jsp の削除フォームから来る（hidden で action=delete と id が送られてくる）
	 */
	@Override
	protected void doPost(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
		
		// リクエストからactionを取得する
		String action = request.getParameter("action");
		
		if ("delete".equals(action)) {
			// 削除ボタンが押された場合
			try {
				// リクエストから会員IDを取得する
				// ※ hidden の id は文字列で届くので、int に変換する
				int id = Integer.parseInt(request.getParameter("id"));
				
				// 会員Serviceを生成する
				MemberService service = new MemberService();
				// 会員IDに該当する会員情報を削除し結果を取得する
				// ※ 1：削除できた、0：該当する会員が見つからなかった
				int result = service.delete(id);
				
				// メッセージの変数を用意する
				String message;
				if (result == 1) {
					// 結果が1の場合、削除したメッセージを入れる
					message = "会員（ID：" + id + "）を削除しました";
				} else {
					// 1以外の場合すでに削除されているメッセージを入れる
					message = "その会員はすでに削除されています";
				}
				// セッションにメッセージを入れる
				// ※ この後 redirect するので、request ではなく session に入れる（フラッシュメッセージ）
				request.getSession().setAttribute(SessionKeys.MESSAGE, message);
			} catch (NumberFormatException e) {
				// id が数字でない場合何もせず一覧へ戻る
			} catch (Exception e) {
				// 例外をServletExceptionに包んで投げる
				throw new ServletException(e);
			}
		}
		
		// 会員一覧へredirectする
		// ※ PRGパターン：forward だとF5で削除がもう一度送られるため
		response.sendRedirect("members");
	}

}