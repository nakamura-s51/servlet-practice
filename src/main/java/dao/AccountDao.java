package dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

import model.Account;

/**
 * web_accounts テーブルとやり取りするクラス
 * 【役割】Service から受け取ったコネクションで SQL を実行し、結果を Account に詰めて返す
 * ※ コネクションの取得・close は Service で行う（DAO では行わない）
 * ※ 例外は DAO ではつかまえず、呼び出し元（Service）に任せる
 */
public class AccountDao {
	
	/** ログインIDでアカウントを1件取得するSQL */
	private static final String SQL_FIND_BY_LOGIN_ID = "SELECT ID, LOGIN_ID, PASSWORD_HASH, NAME FROM WEB_ACCOUNTS WHERE LOGIN_ID = ?";

	/**
	 * ログインIDからアカウントを1件取得する
	 * @param con	コネクション
	 * @param loginId	ログインID
	 * @return	ログインIDから取得したアカウント（アカウントが見つからない時はnullを返す）
	 * @throws SQLException	DBエラー
	 */
	public static Account findByLoginId(Connection con, String loginId) throws Exception {
		// SQL実行オブジェクトの変数を用意する
		PreparedStatement ps = null;
		
		try {
			// SQL文を準備する
			ps = con.prepareStatement(SQL_FIND_BY_LOGIN_ID);
			// SQLにログインIDをセットする
			ps.setString(1, loginId);
			// SQLを実行し結果を取得する
			ResultSet rs = ps.executeQuery();
			
			if (rs.next()) {
				// 結果の1行目があれば
				// 戻り値を生成する
				Account account = new Account();
				// アカウントID・ログインID・ハッシュ化されたパスワード・アカウント名を結果から取り出しセットする
				account.setId(rs.getInt("ID"));
				account.setLoginId(rs.getString("LOGIN_ID"));
				account.setPasswordHash(rs.getString("PASSWORD_HASH"));
				account.setName(rs.getString("NAME"));
				// アカウントを返す
				return account;
			}
			// 検索結果がなければnullを返す
			return null;
		} finally {
			if (ps != null) {
				// psがnullでなければ閉じる（rsも一緒に閉じられる）
				try {
					ps.close();
				} catch (SQLException e) {
					// 例外の内容を出力する
					e.printStackTrace();
				}
			}
		}
	}
}