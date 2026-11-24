package dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

import model.Account;

/**
 * web_accounts テーブルとやり取りするクラス
 * 【役割】Servlet の代わりに SQL を実行し、結果を Account に詰めて返す
 */
public class AccountDao {
	// ログイン ID が一致する1件を取る SQL（? の値はあとから入れる → SQL インジェクション対策）
	// ※ パスワードは条件に入れない。ハッシュにソルトが混ざっていて、SQL では比べられないため
	private static final String SQL_FIND_BY_LOGIN_ID = "SELECT id, login_id, password_hash, name FROM web_accounts WHERE login_id = ?";

	public static Account findByLoginId(String loginId) throws SQLException {
		// ① DB に接続して、SQL を準備する
				// try ( ) の中に書いた物は、終わると自動で close される（例外が起きても閉じる）
		try (Connection con = DBUtil.getConnection();
			PreparedStatement st = con.prepareStatement(SQL_FIND_BY_LOGIN_ID)) {
			// ② 1番目の ? に値を入れる（login_id は文字列なので setString）
			st.setString(1, loginId);
			
			// ③ SQL を実行して、結果の表（ResultSet）を受け取る
			// ※ ? に値を入れる前に実行するとエラーになるので、②のあとに内側の try を書く
			try (ResultSet rs = st.executeQuery()) {
				// ④ カーソルを1行目に進める。行があれば true、なければ false
				// ※ login_id は UNIQUE なので、結果は0件か1件 → while ではなく if でよい
				if (rs.next()) {
					// ⑤ 結果の1行を、Account に詰め替える（列名 → setter）
					Account account = new Account();
					account.setId(rs.getInt("id"));
					account.setLoginId(rs.getString("login_id"));
					account.setPasswordHash(rs.getString("password_hash"));
					account.setName(rs.getString("name"));
					
					// ⑥ 詰め終わった Account を返す（return しても rs, ps, con は閉じられる）
					return account;
				}
				// 1行もなかった = そのログイン ID の人はいない
				// → 呼び出し元は null かどうかを必ず確認する（しないと NullPointerException）
				return null;
			}
		}
	}
}
