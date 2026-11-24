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
	// パスワードはソルト付きハッシュのため、SQLの条件に含めない
	private static final String SQL_FIND_BY_LOGIN_ID = "SELECT id, login_id, password_hash, name FROM web_accounts WHERE login_id = ?";

	/**
	 * 指定したログインIDでアカウントを１件取得する
	 * @param loginId ログインID
	 * @return　アカウント情報（該当するアカウントがいなければ null）
	 * @throws SQLException DBエラー
	 */
	public static Account findByLoginId(String loginId) throws SQLException {
		try (Connection con = DBUtil.getConnection();
			PreparedStatement st = con.prepareStatement(SQL_FIND_BY_LOGIN_ID)) {
			st.setString(1, loginId);
			
			try (ResultSet rs = st.executeQuery()) {
				if (rs.next()) {
					Account account = new Account();
					account.setId(rs.getInt("id"));
					account.setLoginId(rs.getString("login_id"));
					account.setPasswordHash(rs.getString("password_hash"));
					account.setName(rs.getString("name"));
				
					return account;
				}
				return null;
			}
		}
	}
}
