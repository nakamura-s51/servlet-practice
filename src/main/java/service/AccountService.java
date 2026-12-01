package service;

import java.sql.Connection;
import java.sql.SQLException;

import dao.AccountDao;
import model.Account;
import util.ConnectionManager;
import util.PasswordUtil;

/**
 * ログインの処理（コネクションの取得と返却はここで行う）
 */
public class AccountService {

	/**
	 * ログインIDとパスワードを確かめる
	 * @param loginId	ログインID
	 * @param password	入力されたパスワード
	 * @return	ログインできたアカウント（パスワードのハッシュは消してある）。できなければ null
	 * @throws Exception	予期せぬ例外
	 */
	public Account login(String loginId, String password) throws Exception {
		// コネクションの変数を用意する
		Connection con = null;
		
		try {
			// コネクションを取得する
			con = ConnectionManager.getConnection();
			// ログインIDからアカウントを取得する
			Account account = AccountDao.findByLoginId(con, loginId);
			
			// アカウントが無い（null）または、入力されたパスワードが保存された（ハッシュ化されたパスワード）と異なる場合nullを返す
			if (account == null || !PasswordUtil.verify(password, account.getPasswordHash())) {
				return null;
			}
			// ログインできたアカウントからパスワードのハッシュを消す
			account.setPasswordHash(null);
			// ログインできたアカウントを返す
			return account;
			
		} finally {
			// コネクションがnullでなければ閉じる
			if (con != null) {
				try {
					con.close();
				} catch (SQLException e) {
					// 例外の内容を出力する
					e.printStackTrace();
				}
			}
		}
	}
}
