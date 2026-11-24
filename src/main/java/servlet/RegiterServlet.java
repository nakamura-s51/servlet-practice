package servlet;

import java.io.IOException;
import java.sql.SQLException;
import java.sql.SQLIntegrityConstraintViolationException;
import java.util.ArrayList;
import java.util.List;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import dao.MemberDao;
import model.Member;

/**
 * 会員登録（入力 → 確認 → 完了 の3画面を、action で振り分ける）
 *
 * GET  /register               → 入力画面
 * GET  /register?action=done   → 完了画面
 * POST /register action=confirm  → チェック OK なら確認画面、NG なら入力画面
 * POST /register action=back     → 入力画面に戻る
 * POST /register action=register → DB に登録して、完了画面へ redirect
 */
@WebServlet("/register")
public class RegiterServlet extends HttpServlet {
	private static final long serialVersionUID = 1L;
   
	/**
	 * @see HttpServlet#doGet(HttpServletRequest request, HttpServletResponse response)
	 */
	// GET:画面を表示するだけ　（入力画面　or　完了画面）。データは変えない
	@Override
	protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
		// ログインチェック
		if (request.getSession().getAttribute("loginAccount") == null) {
			response.sendRedirect("login");
			return;
		}
		
		/// URL の ?action=xx（無ければ null → 入力画面）
		String action = request.getParameter("action");
		
		if ("done".equals(action)) {
			// ==== 完了画面 ← 登録後の redirect で来る ====
			// 登録した名前は redirect 前に session に入れてある（フラッシュメッセージと同じ）
			// 取り出したらすぐ消す → F5 しても「〇〇さんを登録しました」は1回しか出ない
			HttpSession session = request.getSession();
			String name = (String) session.getAttribute("registeredName");
			session.removeAttribute("registeredName");
			request.setAttribute("registeredName", name);
			
			// 完了画面に会員一覧も表示する
			try {
				request.setAttribute("members", MemberDao.findAll());
			} catch (SQLException e) {
				// DB が止まっている、SQL が間違っているなど。利用者には直せないので、ServletException で包んで投げる → 500 エラー画面
				throw new ServletException(e);
			}
			forward(request, response, "done.jsp");
		} else {
			// ==== 入力画面 ====
			forward(request, response, "input.jsp");
		}
	}

	// POST:ボタンが押された時の処理（確認・戻る・登録）
	// ※ どのボタンかは、各フォームの hidden の action で判断する
	@Override
	protected void doPost(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
		// ログインチェック
		if (request.getSession().getAttribute("loginAccount") == null) {
			response.sendRedirect("login");
			return;
		}
		
		request.setCharacterEncoding("UTF-8");
		String action = request.getParameter("action");
		HttpSession session = request.getSession();
		
		if ("confirm".equals(action)) {
			// ==== 入力画面「確認画面へ」→ チェック → 確認画面 or 入力画面 ====

			// ① 入力値を Bean に詰める（エラー時に入力画面へ戻すため、先にまとめておく）
			Member member = new Member();
			member.setName(request.getParameter("name"));
			member.setEmail(request.getParameter("email"));
			String ageStr = request.getParameter("age"); // 数字か分からないので文字列で受け取る
			
			// ② チェック（エラーはすべて集めて、まとめて表示する）
			List<String> errors = new ArrayList<>();
			if (member.getName() == null || member.getName().isBlank()) {
				errors.add("名前を入力してください");
			}
			try {
				int age = Integer.parseInt(ageStr);
				if (age < 0 || age > 150) {
					errors.add("年齢は0〜150で入力してください");
				}
				member.setAge(age);
			} catch (NumberFormatException e) {
				errors.add("年齢は数字で入力してください"); // age は null のまま
			}
			if (member.getEmail() == null || !member.getEmail().contains("@")) {
				errors.add("メールアドレスの形式が正しくありません");
			}
			
			// メールの重複チェック（新規登録なので、全会員と比べる existsByEmail）
			if (member.getEmail() != null) {
				try {
					if (MemberDao.existsByEmail(member.getEmail()) ) {
						errors.add("このメールアドレスはすでに登録されています");
					}
				} catch (SQLException e) {
					throw new ServletException(e);
				}
			}
								
			// ③　振り分け
			if (!errors.isEmpty()) {
				// NG → 入力画面に戻す（エラーと入力値は、この画面で使うだけなので request）
				request.setAttribute("errors", errors);
				request.setAttribute("member", member);
				forward(request, response, "input.jsp");
			} else {
				// OK → 確認画面へ
				// ※ member は次の「登録する」（別のリクエスト）まで持ち越すので session に入れる
				// ※ hidden で送り直すと、確認後に書き換えられてチェックをすり抜けられてしまう
				//   session はサーバーの中にあるので書き換えられない
				session.setAttribute("member", member);
				forward(request, response, "confirm.jsp");
			}
			
		} else if ("back".equals(action)) {
			// ==== 確認画面「戻る」→ 入力画面 ====
			// 何も setAttribute していないが、session に member が残っている
			// → input.jsp の ${member.name} は request に無いので session を探して見つける
			//   （EL は page → request → session → application の順に探す）
			forward(request, response, "input.jsp");
		
		} else if ("register".equals(action)) {
			// ==== 確認画面「登録する」→ DB に登録 → 完了画面 ====
			// confirm でチェック済みの member を session から取り出す
			Member member = (Member) session.getAttribute("member");
			if (member == null) {
				// 入力画面を経由していない（直接 POST された、登録後にブラウザの戻るで再送した等）	
				response.sendRedirect("register");
				return;
			}
			
			// DBに登録する
			try {
				MemberDao.insert(member);
			} catch (SQLIntegrityConstraintViolationException e) {
				// UNIQUE 制約違反：確認画面を出したあとに、誰かが同じメールを先に登録した
				// （confirm での重複チェックをすり抜けた場合の「最後の砦」）
				// ※ member は session に残っているので、入力画面に入力値が表示される
				List<String> errors = new ArrayList<>();
				errors.add("このメールはすでに登録されています");
				request.setAttribute("errors", errors);
				forward(request, response, "input.jsp");
				return;
			} catch (SQLException e) {
				throw new ServletException(e);
			}
			
			
			// 完了画面で「〇〇さんを登録しました」と出すため、名前を session に入れる（redirect をまたぐ）
			session.setAttribute("registeredName", member.getName());
			session.removeAttribute("member");
			// 登録が終わったので、入力中のデータは消す
			// ※ 消さないと、次に入力画面を開いたとき前回の値が出てしまう
	 	    response.sendRedirect("register?action=done");
			
		} else {
			// PRG パターン：forward で完了画面を出すと、F5 で登録の POST が再送されて二重登録になる
			// → redirect で GET /register?action=done に行き直してもらう（上の doGet が動く）
				response.sendRedirect("register");
		}
	}

	/**
	 * // JSP への forward をまとめたもの（register フォルダの JSP 名だけ渡せばよい）
	 * @param request
	 * @param response
	 * @param page
	 * @throws IOException
	 * @throws ServletException
	 */
	private void forward(HttpServletRequest request, HttpServletResponse response, String page) throws  IOException, ServletException {
		request.getRequestDispatcher("/WEB-INF/jsp/register/" + page).forward(request, response);
	}
}
