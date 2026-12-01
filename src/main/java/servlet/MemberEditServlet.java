package servlet;

import java.io.IOException;
import java.sql.SQLIntegrityConstraintViolationException;
import java.util.List;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import model.Member;
import service.MemberService;
import util.SessionKeys;
import validator.MemberValidator;

/**
 * 会員の編集（編集画面の表示と更新）
 * GET  /member-edit?id=xx                   編集画面を表示
 * POST /member-edit（id, name, age, email）  更新して、一覧へ redirect
 *                                              （入力エラーなら編集画面に戻す）
 */
@WebServlet("/member-edit")
public class MemberEditServlet extends HttpServlet {
	private static final long serialVersionUID = 1L;
	private static final String EDIT_JSP = "/WEB-INF/jsp/member/edit.jsp";

	/**
	 * 編集画面を表示する（現在の値を DB から読み込んで、フォームに入れておく）
	 * ※ list.jsp の「編集」リンク（member-edit?id=xx）から来る
	 */
	@Override
	protected void doGet(HttpServletRequest request, HttpServletResponse response)
			throws ServletException, IOException {
		// 会員情報の変数を用意する
		Member member;
		try {
			// requestからidを取得する
			// ※ getParameter は必ず文字列（または null）で返すので、int に変換する
			int id = Integer.parseInt(request.getParameter("id"));

			// 会員Serviceを生成する
			MemberService service = new MemberService();
			// その id の会員情報を DB から1件取得する（いなければ null）
			member = service.findById(id);

		} catch (NumberFormatException e) {
			// id が数字でない・無い（URL を書き換えられた等）
			// sessionスコープに"message"という名前で、エラーメッセージを入れる
			request.getSession().setAttribute(SessionKeys.MESSAGE, "指定された会員が見つかりません");

			// 会員一覧サーブレットにリダイレクトする
			response.sendRedirect("members");
			// 処理を終了する
			return;

		} catch (Exception e) {
			// 例外をServletExceptionに包んで投げる
			throw new ServletException(e);
		}

		if (member == null) {
			// 会員がいなかった場合（URLのidを書き換えられた等） 
			// ※ null チェックをしないと、edit.jsp で何も表示されない画面になってしまう
			// sessionスコープに"message"という名前で、エラーメッセージを入れる
			request.getSession().setAttribute(SessionKeys.MESSAGE, "指定された会員が見つかりません");
			// 会員一覧サーブレットにリダイレクトする
			response.sendRedirect("members");
			// 処理を終了する
			return;
		}

		// requestスコープに会員情報を"member"という名前で入れる
		request.setAttribute("member", member);
		// edit.jsp（会員編集画面） に処理を引き継ぐ
		// ※ JSP は WEB-INF の中なので、必ずこの Servlet を通って member が入った状態で開かれる
		request.getRequestDispatcher(EDIT_JSP).forward(request, response);
	}

	/**
	 * 会員を更新する（「更新する」ボタンが押された時）
	 * ※ edit.jsp のフォーム（hidden の id ＋ name / age / email）
	 */
	@Override
	protected void doPost(HttpServletRequest request, HttpServletResponse response)
			throws ServletException, IOException {

		// 会員情報を生成する
		// ※ 入力エラーのとき edit.jsp（編集画面）に入力値を戻すので、先に Member に入力された情報をまとめておく
		Member member = new Member();
		try {
			// hidden の id を取得して int に変換する
			// ※ 書き換えられる可能性があるのでチェックする
			member.setId(Integer.parseInt(request.getParameter("id")));
		} catch (NumberFormatException e) {
			// id が壊れていたら、どの会員を更新するか分からないので会員一覧へredirectする
			response.sendRedirect("members");
			// 処理を終了する
			return;
		}
		// 名前とメールアドレスをセットする
		member.setName(request.getParameter("name"));
		member.setEmail(request.getParameter("email"));
		// 年齢をInteger型に変換してセットする
		// ※ 数字に変換できなければnullが入る
		member.setAge(MemberValidator.toInteger(request.getParameter("age")));

		// 入力チェックをして、エラーメッセージのリストを取得する
		// ※ 登録と編集で共通ルール
		List<String> errors = MemberValidator.validate(member);
		// 会員Serviceを生成する
		MemberService service = new MemberService();

		if (MemberValidator.isValidEmail(member.getEmail())) {
			// 形式が正しい場合
			try {
				// DB で重複チェックを行う（自分自身は重複扱いにしないので UsedByOther版を使う）
				if (service.isEmailUsedByOther(member.getEmail(), member.getId())) {
					// 重複があった場合はエラーメッセージをリストに追加する
					errors.add("このメールアドレスはすでに登録されています");
				}
			} catch (Exception e) {
				// 例外をServletExceptionに包んで投げる
				throw new ServletException(e);
			}
		}

		if (!errors.isEmpty()) {
			// エラーが1件でもあれば、入力値とエラーを持たせて編集画面に戻す
			showError(request, response, member, errors);
			return;
		}

		// メッセージの変数を用意する
		String message;
		try {
			// 会員情報を更新し結果を取得する
			int count = service.update(member);
			if (count == 1) {
				// 更新成功した場合、"message"に更新完了のメッセージを入れる
				message = "会員（ID：" + member.getId() + "）を更新しました";
			} else {
				// 指定した会員がすでに削除されていた場合、"message"にメッセージを入れる
				// ※ 編集画面を開いている間に、別のタブ等で削除された
				message = "その会員はすでに削除されています";
			}
		} catch (SQLIntegrityConstraintViolationException e) {
			// 同じメールアドレスが登録されていたら、編集画面に戻す
			// ※ 重複チェックの後〜UPDATE の間に、他の人が同じメールで登録した（UNIQUE 制約が最後の砦）
			errors.add("このメールアドレスはすでに登録されています");
			showError(request, response, member, errors);
			return;
		} catch (Exception e) {
			// 例外をServletExceptionに包んで投げる
			throw new ServletException(e);
		}

		// メッセージに"message"と名前をつけてsessionスコープに入れる
		request.getSession().setAttribute(SessionKeys.MESSAGE, message);
		// 会員一覧サーブレットへredirectする
		// ※ PRGパターン：forward だとF5で更新がもう一度送られるため
		response.sendRedirect("members");
	}

	/**
	 * 入力値とエラーを持たせて編集画面へ戻す
	 * ※ redirect だと request が消えて入力値が失われるので forward
	 * @param request リクエスト
	 * @param response レスポンス
	 * @param member 入力値
	 * @param errors エラーメッセージのリスト
	 * @throws ServletException 画面表示に失敗した場合
	 * @throws IOException 入出力エラー
	 */
	private void showError(HttpServletRequest request, HttpServletResponse response, Member member, List<String> errors)
			throws ServletException, IOException {
		// edit.jsp で入力値を表示し直す
		request.setAttribute("member", member);
		// edit.jsp で赤字のエラーを表示
		request.setAttribute("errors", errors);
		// 編集画面に処理を引き継ぐ
		request.getRequestDispatcher(EDIT_JSP).forward(request, response);
	}
}
