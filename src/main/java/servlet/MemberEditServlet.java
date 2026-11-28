package servlet;

import java.io.IOException;
import java.sql.SQLException;
import java.sql.SQLIntegrityConstraintViolationException;
import java.util.List;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import dao.MemberDao;
import model.Member;
import util.SessionKeys;
import validator.MemberValidator;

/**
 * 会員の編集（編集画面の表示と更新）
 * GET  /member-edit?id=xx                   → 編集画面を表示
 * POST /member-edit（id, name, age, email）  → 更新して、一覧へ redirect
 *                                              （入力エラーなら編集画面に戻す）
 */
@WebServlet("/member-edit")
public class MemberEditServlet extends HttpServlet {
	private static final long serialVersionUID = 1L;
	private static final String EDIT_JSP = "/WEB-INF/jsp/member/edit.jsp";
       
	/**
	 * 編集画面を表示する（現在の値を DB から読み込んで、フォームに入れておく）
	 * ← list.jsp の「編集」リンク（member-edit?id=xx）から来る
	 */
	@Override
	protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
		// try の中で代入して try の外（下の if）で使うので、try の外で宣言しておく
		Member member;
		try {
			// URL の ?id=xx から id を取り出す
			// ※ getParameter は必ず文字列（または null）で返すので、int に変換する
			int id = Integer.parseInt(request.getParameter("id"));
			
			// その id の会員を DB から1件取得する（いなければ null）
			member = MemberDao.findById(id);
			
		} catch (NumberFormatException e) {
			// id が数字でない・無い（URL を書き換えられた等）
			
			// sessionスコープに"message"という名前で、エラーメッセージを入れる
			// ※ この直後に redirect するので、request に入れると消えてしまう
			// → redirect をまたいで持ち越せる session に入れる（フラッシュメッセージ）
			request.getSession().setAttribute(SessionKeys.MESSAGE, "指定された会員が見つかりません");
			
			// ブラウザに「/members に行き直して」と伝える（redirect）
			// → ブラウザが新しく GET /members を送る → MemberListServlet#doGet が動く
			//   → そこで session の message を取り出して一覧画面に表示する
			response.sendRedirect("members");
			// sendRedirect は処理を止めないので、ここで doGet を終わらせる
			// ※ return が無いと下の forward まで進み、「返事は1回だけ」に違反してエラー
			return;
			
		} catch (SQLException e) {
			// doGet は ServletException / IOException しか投げられないので、包んで投げる
			// → Tomcat のエラー画面に「根本原因」として SQLException が出る
			throw new ServletException(e);
		}
		
		// ==== 会員がいなかった場合（findById が null を返した）====
		// 例：一覧を開いたあと別タブで削除された、URL の id を存在しない番号に書き換えた
		// ※ null チェックをしないと、edit.jsp で何も表示されない画面になってしまう
		if(member == null) {
			
			request.getSession().setAttribute(SessionKeys.MESSAGE, "指定された会員が見つかりません");
			response.sendRedirect("members");
			return;
		}
		
		// ==== 会員が見つかった場合 ====
		// edit.jsp でフォームの初期値（今の名前・年齢・メール）として表示するために request に入れる
		// ※ 次の画面で使うだけなので request で十分（session に入れると残り続けてしまう）
		request.setAttribute("member", member);
		// edit.jsp に処理を引き継ぐ（同じ request / response を使う）
		// ※ JSP は WEB-INF の中なので、必ずこの Servlet を通って member が入った状態で開かれる
		request.getRequestDispatcher(EDIT_JSP).forward(request, response);
	}

	
	
	/**
	 * 会員を更新する（「更新する」ボタンが押された時）
	 * ← edit.jsp のフォーム（hidden の id ＋ name / age / email）
	 */
	@Override
	protected void doPost(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
		
		// ==== 入力値を Member に詰める ====
		// ※ 入力エラーのとき edit.jsp に入力値を戻すので、先に Member にまとめておく
		Member member = new Member();
		try {
			// hidden の id（書き換えられる可能性があるので変換チェック）
			member.setId(Integer.parseInt(request.getParameter("id")));
		} catch (NumberFormatException e) {
			// id が壊れていたら、どの会員を更新するか分からないので一覧へ
			response.sendRedirect("members");
			return;
		}
		member.setName(request.getParameter("name"));
		member.setEmail(request.getParameter("email"));
		// 数字に変換できなければnullが入る
		member.setAge(MemberValidator.toInteger(request.getParameter("age")));
		
		// ===入力チェック（登録と編集で共通ルール）====
		List<String> errors = MemberValidator.validate(member);
		
		// メールの重複チェック（自分自身は重複扱いにしないので ExceptId 版を使う）
		// 形式が正しいときだけ DB で重複チェック
		if (MemberValidator.isValidEmail(member.getEmail())) {
			try {
				if (MemberDao.existsByEmailExceptId(member.getEmail(), member.getId())) {
					errors.add("このメールアドレスはすでに登録されています");
				}
			} catch (SQLException e) {
				throw new ServletException(e);
			}
		}
	
		// エラーが1件でもあれば、入力値とエラーを持たせて編集画面に戻す
		if (!errors.isEmpty()) {
			showError(request, response, member, errors);
			return;  // forward も処理を止めないので return が必要
		}
		
		// ==== 更新 ====
		String message;
		try {
			int count = MemberDao.update(member);  // 1：更新できた、0：もういなかった
			if (count == 1) {
				message = "会員（ID：" + member.getId() + ")を更新しました";
			} else {
				// 編集画面を開いている間に、別のタブ等で削除された
				message = "その会員はすでに削除されています";
			}
		} catch (SQLIntegrityConstraintViolationException e) {
			// 重複チェックの後〜UPDATE の間に、他の人が同じメールで登録した（UNIQUE 制約が最後の砦）
			errors.add("このメールアドレスはすでに登録されています");
			showError(request, response, member, errors);
			return;
		} catch (SQLException e) {
			throw new ServletException(e);
		}
		
		// PRG パターン：redirect するので message は session へ（フラッシュメッセージ）
		request.getSession().setAttribute(SessionKeys.MESSAGE, message);
		response.sendRedirect("members");
	}
	
	/**
	 * エラーがあった時は、入力値とエラーを持たせて編集画面へ戻す
	 * ※ redirect だと request が消えて入力値が失われるので forward
	 * @param request リクエスト
	 * @param response レスポンス
	 * @param member 入力値
	 * @param errors エラーメッセージのリスト
	 * @throws ServletException 画面表示に失敗した場合
	 * @throws IOException 入出力エラー
	 */
	private void showError(HttpServletRequest request, HttpServletResponse response, Member member, List<String> errors) throws ServletException, IOException {
		request.setAttribute("member", member); // edit.jsp で入力値を表示し直す
		request.setAttribute("errors", errors); // edit.jsp で赤字のエラーを表示
		request.getRequestDispatcher(EDIT_JSP).forward(request, response);
	}
}
