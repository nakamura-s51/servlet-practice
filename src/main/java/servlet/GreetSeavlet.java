package servlet;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

import jakarta.servlet.ServletContext;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import model.User;

/**
 * Servlet implementation class GreetSeavlet
 */
@WebServlet("/greet")
public class GreetSeavlet extends HttpServlet {
	private static final long serialVersionUID = 1L;

	/**
	 * @see HttpServlet#doGet(HttpServletRequest request, HttpServletResponse response)
	 */
	protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
		
		String name = request.getParameter("name");
		String ageStr = request.getParameter("age");
		
		String error = null;
		int age = 0;
		if (name == null || name.isEmpty()) {
			error = "名前が入力されていません";
		} else {
			try {
				age = Integer.parseInt(ageStr);
			} catch (NumberFormatException e) {
				error = "年齢は数字で入力してください";
			}
		}
		
		if (error != null) {
			request.setAttribute("error", error);
		} else {
			// データをBeansのまとめる
			User user = new User(name, age);
			request.setAttribute("user", user); 
			// 丸ごと箱に入れる
			HttpSession session = request.getSession();
			session.setAttribute("loginUser", user);
			
			@SuppressWarnings("unchecked")
			List<User> history = (List<User>) session.getAttribute("history");
			if (history == null) {
				history = new ArrayList<>();
				session.setAttribute("history", history);
			}
			history.add(user);
		}
		
		
		// application: 全員で共有するアクセスカウンター
		ServletContext app = getServletContext();		
		Integer count = (Integer) app.getAttribute("count");
		if (count == null) {
			count = 0;
		}
		app.setAttribute("count", count + 1);
		
		request.getRequestDispatcher("/WEB-INF/jsp/result.jsp").forward(request, response);
	}
	
	@Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        // POST で送られた日本語を正しく読むための指定（getParameter より前に書く）
        request.setCharacterEncoding("UTF-8");

        // 中身は doGet と同じなので、そのまま呼び出す
        doGet(request, response);
    }

}
