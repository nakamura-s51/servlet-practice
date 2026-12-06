package service;

import java.sql.Connection;
import java.sql.SQLException;
import java.util.List;

import dao.MemberDao;
import model.Member;
import util.ConnectionManager;

/**
 * 会員の処理（コネクションの取得と返却、トランザクションはここで行う）
 */
public class MemberService {

	/**
	 * 全会員を取得する
	 * @return	会員のリスト
	 * @throws Exception	予期せぬ例外
	 */
	public List<Member> findAll() throws Exception {
		// コネクションの変数を用意する
		Connection con = null;
		
		try {
			// コネクションを取得する
			con = ConnectionManager.getConnection();
			// 全会員を取得して返す
			return MemberDao.findAll(con);
		
		} finally {
			if (con != null) {
				// コネクションがnullでなければ閉じる
				try {
					con.close();
				} catch (SQLException e) {
					// 例外の内容を出力する
					e.printStackTrace();
				}
			}
		}
	}
	
	/**
	 * 会員を登録する（メールの重複チェックと登録を1つのトランザクションで行う）
	 * @param member	登録する会員
	 * @return	真：登録できた、偽：メールアドレスがすでに使われている
	 * @throws Exception	予期せぬ例外
	 */
	public boolean register(Member member) throws Exception {
		// コネクションの変数を用意する
		Connection con = null;
		try {
			// コネクションを取得する
			con = ConnectionManager.getConnection();
			// 自動コミットを止める
			con.setAutoCommit(false);
			
			if (MemberDao.existsByEmail(con, member.getEmail())) {
				// メールアドレスがすでに使われていたら、取り消して終わる
				con.rollback();
				return false;
			}
			
			// 会員登録をする
			MemberDao.insert(con, member);
			// 両方成功したので、確定する
			con.commit();
			// 登録成功を返す
			return true;
			
		} catch (Exception e) {
			if (con != null) {
				// 失敗したので、取り消す（接続に失敗したときは con が null なので、確かめてから）
				try {
					con.rollback();
				} catch (SQLException ex) {
					// 例外の内容を出力する
					ex.printStackTrace();
				}
			}
			// 例外を呼び出し元に投げる
			throw e;
		} finally {
			if (con != null) {
				// コネクションがnullでなければ閉じる（プールに返す）
				try {
					con.close();
				} catch (SQLException e) {
					// 例外の内容を出力する
					e.printStackTrace();
				}
			}
		}
	}
	
	/**
	 * 指定したIDの会員を1件取得する
	 * @param id	会員ID
	 * @return	会員（該当する会員がいなければ null）
	 * @throws Exception	予期せぬ例外
	 */
	public Member findById(int id) throws Exception {
		// コネクションの変数を用意する
		Connection con = null;

		try {
			// コネクションを取得する
			con = ConnectionManager.getConnection();
			// IDで指定した会員を取得して返す
			return MemberDao.findById(con, id);

		} finally {
			if (con != null) {
				// コネクションがnullでなければ閉じる
				try {
					con.close();
				} catch (SQLException e) {
					// 例外の内容を出力する
					e.printStackTrace();
				}
			}
		}
	}
	
	
	/**
	 * 同じメールアドレスの会員が、すでに登録されているか（新規登録用）
	 * @param email	メールアドレス
	 * @return	存在する：true、存在しない：false
	 * @throws Exception	予期せぬ例外
	 */
	public boolean isEmailUsed(String email) throws Exception {
		// コネクションの変数を用意する
		Connection con = null;
				
		try {
			// コネクションを取得する
			con = ConnectionManager.getConnection();
			// メールアドレスが使われているかを調べて返す
			return MemberDao.existsByEmail(con, email);

		} finally {
			if (con != null) {
				// コネクションがnullでなければ閉じる
				try {
					con.close();
				} catch (SQLException e) {
					// 例外の内容を出力する
					e.printStackTrace();
				}
			}
		}
	}

	/**
	 * 自分以外に、同じメールアドレスの会員がいるか（更新用）
	 * @param email	入力されたメールアドレス（変更後）
	 * @param id	自分（更新対象）の会員ID
	 * @return	存在する：true、存在しない：false
	 * @throws Exception	予期せぬ例外
	 */
	public boolean isEmailUsedByOther(String email, int id) throws Exception {
		// コネクションの変数を用意する
		Connection con = null;

		try {
			// コネクションを取得する
			con = ConnectionManager.getConnection();
			// 自分以外にメールアドレスが使われているかを調べて返す
			return MemberDao.existsByEmailExceptId(con, email, id);

		} finally {
			if (con != null) {
				// コネクションがnullでなければ閉じる
				try {
					con.close();
				} catch (SQLException e) {
					// 例外の内容を出力する
					e.printStackTrace();
				}
			}
		}
	}

	/**
	 * 会員を更新する
	 * @param member	更新内容（id で更新対象を特定する）
	 * @return	更新件数（1：更新できた、0：その会員がいなかった＝編集中に削除された）
	 * @throws Exception	予期せぬ例外（メールの重複の時はSQLIntegrityConstraintViolationException）
	 */
	public int update(Member member) throws Exception {
		// コネクションの変数を用意する
		Connection con = null;
		try {
			// コネクションを取得する
			con = ConnectionManager.getConnection();
			// 自動コミットを止める
			con.setAutoCommit(false);

			// 会員を更新する（更新件数を受け取る）
			int count = MemberDao.update(con, member);
			// 確定する
			con.commit();
			// 更新件数を返す
			return count;

		} catch (Exception e) {
			if (con != null) {
				// 失敗したので、取り消す（接続に失敗したときは con が null なので、確かめてから）
				try {
					con.rollback();
				} catch (SQLException ex) {
					// 例外の内容を出力する
					ex.printStackTrace();
				}
			}
			// 例外を呼び出し元に投げる
			throw e;
		} finally {
			if (con != null) {
				// コネクションがnullでなければ閉じる（プールに返す）
				try {
					con.close();
				} catch (SQLException e) {
					// 例外の内容を出力する
					e.printStackTrace();
				}
			}
		}
	}

	/**
	 * 会員を削除する
	 * @param id	削除する会員のID
	 * @return	削除件数（1：削除できた、0：その会員がいなかった）
	 * @throws Exception	予期せぬ例外
	 */
	public int delete(int id) throws Exception {
		// コネクションの変数を用意する
		Connection con = null;
		try {
			// コネクションを取得する
			con = ConnectionManager.getConnection();
			// 自動コミットを止める
			con.setAutoCommit(false);

			// 会員を削除する（削除件数を受け取る）
			int count = MemberDao.delete(con, id);
			// 確定する
			con.commit();
			// 削除件数を返す
			return count;

		} catch (Exception e) {
			if (con != null) {
				// 失敗したので、取り消す（接続に失敗したときは con が null なので、確かめてから）
				try {
					con.rollback();
				} catch (SQLException ex) {
					// 例外の内容を出力する
					ex.printStackTrace();
				}
			}
			// 例外を呼び出し元に投げる
			throw e;
		} finally {
			if (con != null) {
				// コネクションがnullでなければ閉じる（プールに返す）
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
