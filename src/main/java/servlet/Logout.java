package servlet;

import java.io.IOException;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

/**
 * ログアウト
 * POST /logout → session を破棄して、ログイン画面へ redirect
 */
@WebServlet("/logout")
public class Logout extends HttpServlet {
	private static final long serialVersionUID = 1L;

	/**
	 * @see HttpServlet#doPost(HttpServletRequest request, HttpServletResponse response)
	 */
	// POST：「ログアウト」ボタンが押された時
	// ※ 状態を変える操作なので POST（リンクだと、先読みなどで勝手にログアウトされる恐れがある）
	protected void doPost(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
		
		// false：session が無ければ null を返す（捨てるためだけに、新しく作る必要はない）
		HttpSession session = request.getSession(false);
		if (session != null) {
			// session を丸ごと破棄する（loginAccount も、入力途中の member もすべて消える）
			// ※ removeAttribute("loginAccount") だと、ほかのデータが次の人に残ってしまう
			session.invalidate();
		}
		response.sendRedirect("login");
	}

}
