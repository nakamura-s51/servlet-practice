package dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

import model.Member;

/**
 * web_members テーブルとやり取りするクラス
 * 【役割】Service から受け取ったコネクションで SQL を実行し、結果を Member に詰めて返す
 * ※ コネクションの取得・close、commit / rollback は Service で行う（DAO では行わない）
 * ※ 例外は DAO ではつかまえず、呼び出し元（Service）に任せる
 */
public class MemberDao {

	/** 会員を登録するSQL */
	private static final String SQL_INSERT = "INSERT INTO WEB_MEMBERS (NAME, AGE, EMAIL) VALUES (?, ?, ?)";
	/** 会員を全件取得するSQL */
	private static final String SQL_FIND_ALL = "SELECT ID, NAME, AGE, EMAIL FROM WEB_MEMBERS ORDER BY ID";
	/** メールアドレスがすでに使われているかを調べるSQL */
	private static final String SQL_EXISTS_EMAIL = "SELECT EXISTS (SELECT 1 FROM WEB_MEMBERS WHERE EMAIL = ?)";
	/** 会員を削除するSQL */
	private static final String SQL_DELETE = "DELETE FROM WEB_MEMBERS WHERE ID = ?";
	/** IDで会員を1件取得するSQL */
	private static final String SQL_FIND_BY_ID = "SELECT ID, NAME, AGE, EMAIL FROM WEB_MEMBERS WHERE ID = ?";
	/** 会員を更新するSQL */
	private static final String SQL_UPDATE = "UPDATE WEB_MEMBERS SET NAME = ?, AGE = ?, EMAIL = ? WHERE ID = ?";
	/** 自分以外に、同じメールアドレスの会員がいるかを調べるSQL */
	private static final String SQL_EXISTS_EMAIL_EXCEPT_ID = "SELECT EXISTS (SELECT 1 FROM WEB_MEMBERS WHERE EMAIL = ? AND ID != ?)";

	/**
	 * 会員を1件登録する
	 * @param con コネクション（Service から受け取る）
	 * @param member 登録する会員情報（idはDBが自動でつけるので不要）
	 * @throws Exception DBエラー（メールの重複の時はSQLIntegrityConstraintViolationException）
	 */
	public static void insert(Connection con, Member member) throws Exception {
		// SQLを実行する変数を用意する
		PreparedStatement ps = null;
		try {
			// SQLを準備する
			ps = con.prepareStatement(SQL_INSERT);
			// SQLに名前・年齢・メールアドレスをセットする
			ps.setString(1, member.getName());
			ps.setInt(2, member.getAge());
			ps.setString(3, member.getEmail());
			// SQLを実行する
			ps.executeUpdate();
		} finally {
			if (ps != null) {
				// psがnullでなければ閉じる
				try {
					ps.close();
				} catch (SQLException e) {
					// 例外の内容を出力する
					e.printStackTrace();
				}
			}
		}
	}

	/**
	 * 全会員を ID 順に取得する
	 * @param con コネクション（Service から受け取る）
	 * @return 会員のリスト（0件の時は空のリスト、nullは返さない）
	 * @throws Exception DBエラー
	 */
	public static List<Member> findAll(Connection con) throws Exception {
		// 会員を入れるリストを生成する
		List<Member> members = new ArrayList<>();
		// SQLを実行する変数を用意する
		PreparedStatement ps = null;
		try {
			// SQLを準備する
			ps = con.prepareStatement(SQL_FIND_ALL);
			// SQLを実行し、結果を取得する
			ResultSet rs = ps.executeQuery();
			// 結果を1行ずつ取り出す
			while (rs.next()) {
				// 会員を生成する
				Member member = new Member();
				// 会員に値をセットする
				member.setId(rs.getInt("ID"));
				member.setName(rs.getString("NAME"));
				member.setAge(rs.getInt("AGE"));
				member.setEmail(rs.getString("EMAIL"));
				// リストに会員を追加する
				members.add(member);
			}
			// リストを返す
			return members;
		} finally {
			if (ps != null) {
				// psがnullでなければ閉じる（rsも一緒に閉じる）
				try {
					ps.close();
				} catch (SQLException e) {
					// 例外の内容を出力する
					e.printStackTrace();
				}
			}
		}
	}

	/**
	 * 同じメールアドレスの会員が、すでに登録されているか（新規登録用）
	 * ※ 更新のときは、自分自身を除いて調べる existsByEmailExceptId を使う
	 * @param con コネクション（Service から受け取る）
	 * @param email 調べたいメールアドレス
	 * @return 存在する：true、存在しない：false
	 * @throws Exception DBエラー
	 */
	public static boolean existsByEmail(Connection con, String email) throws Exception {
		// SQLを実行する変数を用意する
		PreparedStatement ps = null;
		// 戻り値の変数を用意する（見つからなければ false のまま）
		boolean exists = false;
		try {
			// SQLを準備する
			ps = con.prepareStatement(SQL_EXISTS_EMAIL);
			// SQLにメールアドレスをセットする
			ps.setString(1, email);
			// SQLを実行し、結果を取得する
			ResultSet rs = ps.executeQuery();
			if (rs.next()) {
				// 結果の1行目があれば
				// 結果から、存在するかどうかを取得する
				exists = rs.getBoolean(1);
			}
			// 存在するかどうかを返す
			return exists;
		} finally {
			if (ps != null) {
				// psがnullでなければ閉じる（rsも一緒に閉じる）
				try {
					ps.close();
				} catch (SQLException e) {
					// 例外の内容を出力する
					e.printStackTrace();
				}
			}
		}
	}

	/**
	 * 指定したIDの会員を1件削除する
	 * @param con コネクション（Service から受け取る）
	 * @param id 削除する会員のID
	 * @return 削除件数（1：削除できた、0：そのIDの会員がいなかった）
	 * @throws Exception DBエラー
	 */
	public static int delete(Connection con, int id) throws Exception {
		// SQLを実行する変数を用意する
		PreparedStatement ps = null;
		try {
			// SQLを準備する
			ps = con.prepareStatement(SQL_DELETE);
			// SQLに削除する会員のIDをセットする
			ps.setInt(1, id);
			// SQLを実行し、削除件数を返す
			return ps.executeUpdate();
		} finally {
			if (ps != null) {
				// psがnullでなければ閉じる
				try {
					ps.close();
				} catch (SQLException e) {
					// 例外の内容を出力する
					e.printStackTrace();
				}
			}
		}
	}

	/**
	 * 指定したIDの会員を1件取得する
	 * @param con コネクション（Service から受け取る）
	 * @param id 取得する会員のID
	 * @return 会員情報（該当する会員がいなければ null）
	 * @throws Exception DBエラー
	 */
	public static Member findById(Connection con, int id) throws Exception {
		// SQLを実行する変数を用意する
		PreparedStatement ps = null;
		try {
			// SQLを準備する
			ps = con.prepareStatement(SQL_FIND_BY_ID);
			// SQLに取得する会員のIDをセットする
			ps.setInt(1, id);
			// SQLを実行し、結果を取得する
			ResultSet rs = ps.executeQuery();
			if (rs.next()) {
				// 結果の1行目があれば
				// 会員を生成する
				Member member = new Member();
				// 会員に値をセットする
				member.setId(rs.getInt("ID"));
				member.setName(rs.getString("NAME"));
				member.setAge(rs.getInt("AGE"));
				member.setEmail(rs.getString("EMAIL"));
				// 会員を返す
				return member;
			}
			// 見つからなかったので null を返す
			return null;
		} finally {
			if (ps != null) {
				// psがnullでなければ閉じる（rsも一緒に閉じる）
				try {
					ps.close();
				} catch (SQLException e) {
					// 例外の内容を出力する
					e.printStackTrace();
				}
			}
		}
	}

	/**
	 * 自分以外に、同じメールアドレスの会員がいるか（更新用）
	 * ※ 自分を除かないと、メールを変えずに更新したとき「自分自身」と重複してエラーになる
	 * @param con コネクション（Service から受け取る）
	 * @param email 入力されたメールアドレス（変更後）
	 * @param id 自分（更新対象）の会員ID
	 * @return 存在する：true、存在しない：false
	 * @throws Exception DBエラー
	 */
	public static boolean existsByEmailExceptId(Connection con, String email, int id) throws Exception {
		// SQLを実行する変数を用意する
		PreparedStatement ps = null;
		// 戻り値の変数を用意する（見つからなければ false のまま）
		boolean exists = false;
		try {
			// SQLを準備する
			ps = con.prepareStatement(SQL_EXISTS_EMAIL_EXCEPT_ID);
			// SQLにメールアドレスと、自分の会員IDをセットする
			ps.setString(1, email);
			ps.setInt(2, id);
			// SQLを実行し、結果を取得する
			ResultSet rs = ps.executeQuery();
			if (rs.next()) {
				// 結果の1行目があれば
				// 結果から、存在するかどうかを取得する
				exists = rs.getBoolean(1);
			}
			// 存在するかどうかを返す
			return exists;
		} finally {
			if (ps != null) {
				// psがnullでなければ閉じる（rsも一緒に閉じる）
				try {
					ps.close();
				} catch (SQLException e) {
					// 例外の内容を出力する
					e.printStackTrace();
				}
			}
		}
	}

	/**
	 * 会員を1件更新する
	 * @param con コネクション（Service から受け取る）
	 * @param member 更新内容（id で更新対象を特定する）
	 * @return 更新件数（1：更新できた、0：そのIDの会員がいなかった＝編集中に削除された）
	 * @throws Exception DBエラー（メールの重複の時はSQLIntegrityConstraintViolationException）
	 */
	public static int update(Connection con, Member member) throws Exception {
		// SQLを実行する変数を用意する
		PreparedStatement ps = null;
		try {
			// SQLを準備する
			ps = con.prepareStatement(SQL_UPDATE);
			// SQLに名前・年齢・メールアドレス・会員IDをセットする（? の順番どおり）
			ps.setString(1, member.getName());
			ps.setInt(2, member.getAge());
			ps.setString(3, member.getEmail());
			ps.setInt(4, member.getId());
			// SQLを実行し、更新件数を返す
			return ps.executeUpdate();
		} finally {
			if (ps != null) {
				// psがnullでなければ閉じる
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
