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
 * 【役割】Servlet の代わりに SQL を実行し、結果を Member に詰めて返す
 */
public class MemberDao {

	
	private static final String SQL_INSERT = "INSERT INTO web_members (name, age, email) VALUES (?, ?, ?)";
	private static final String SQL_FIND_ALL = "SELECT id, name, age, email FROM web_members ORDER BY id";
	private static final String SQL_EXISTS_EMAIL = "SELECT EXISTS (SELECT 1 FROM web_members WHERE email = ?)";
	private static final String SQL_DELETE = "DELETE FROM web_members WHERE id = ? ";
	private static final String SQL_FIND_BY_ID = "SELECT id, name, age, email FROM web_members WHERE id = ?";
	private static final String SQL_UPDATE = "UPDATE web_members SET name = ?, age = ?, email = ? WHERE id = ?";
	private static final String SQL_EXISTS_EMAIL_EXCEPT_ID = "SELECT EXISTS (SELECT 1 FROM web_members WHERE email = ? AND id != ?)"; 
	
	/**
	 * 会員を1件登録する
	 * @param member　登録する会員情報（idはDBが自動でつけるので不要）
	 * @throws SQLException　DBエラー（メールの重複の時はSQLIntegrityConstraintViolationException）
	 */
	public static void insert(Member member) throws SQLException {
		
		try (Connection con = DBUtil.getConnection();
			
			PreparedStatement ps = con.prepareStatement(SQL_INSERT)) {
			
			ps.setString(1, member.getName()); 
			ps.setInt(2, member.getAge());
			ps.setString(3, member.getEmail());
			ps.executeUpdate();
		}
	}
	
	/**
	 * 全会員を ID 順に取得する
	 * @return　会員のリスト（0件の時は空のリスト、nullは返さない）
	 * @throws SQLException　DBエラー
	 */
	public static List<Member> findAll() throws SQLException {
		List<Member> members = new ArrayList<>();
		
		try (Connection con = DBUtil.getConnection();
		     PreparedStatement ps = con.prepareStatement(SQL_FIND_ALL);
			ResultSet rs = ps.executeQuery()) {
			
		    while (rs.next()) {
		    	Member m = new Member();
		    	m.setId(rs.getInt("id"));
		    	m.setName(rs.getString("name"));
		    	m.setAge(rs.getInt("age"));
		    	m.setEmail(rs.getString("email"));
		    	members.add(m);
		    }
		}
		return members;
	}
	
	/**
	 * 同じメールアドレスの会員が、すでに登録されているか（新規登録用）
	 * ※ 更新のときは、自分自身を除いて調べる existsByEmailExceptId を使う
	 * @param email 調べたいメールアドレス
	 * @return　存在する：true 、存在しない：false
	 * @throws SQLException DBエラー
	 */
	public static boolean existsByEmail(String email) throws SQLException {
		boolean exists = false;
		try (Connection con = DBUtil.getConnection();
			PreparedStatement ps = con.prepareStatement(SQL_EXISTS_EMAIL)) {
			ps.setString(1, email);
			
			try (ResultSet rs = ps.executeQuery()) {
				if (rs.next()) {
					exists =  rs.getBoolean(1);	
				}
			}
		}
		return exists;
	}
	
	
	/**
	 * 指定したIDの会員を1件削除する
	 * @param id　削除する会員のID
	 * @return　削除件数（1：削除できた、　0：そのIDの会員がいなかった）
	 * @throws SQLException　DBエラー
	 */
	public static int delete(int id) throws SQLException {
		try (Connection con = DBUtil.getConnection();
			PreparedStatement ps = con.prepareStatement(SQL_DELETE)) {
			ps.setInt(1, id);
			return ps.executeUpdate();
		} 
	}
	
	/**
	 * 指定したIDで１件取得する
	 * @param id　取得する会員のID
	 * @return　会員情報（該当する会員がいなければ null）
	 * @throws SQLException　DBエラー
	 */
	public static Member findById(int id) throws SQLException {
		try (Connection con = DBUtil.getConnection();
			PreparedStatement st = con.prepareStatement(SQL_FIND_BY_ID)) {
			st.setInt(1, id);
			
			try (ResultSet rs = st.executeQuery()) {
			if (rs.next()) {
				Member member = new Member();				
				member.setId(rs.getInt("id"));
				member.setName(rs.getString("name"));
				member.setAge(rs.getInt("age"));
				member.setEmail(rs.getString("email"));
				return member;
				}
			return null;
			}
		}
	}
	
	/**
	 * 自分以外に、同じメールアドレスの会員がいるか（更新用）
	 * ※ 自分を除かないと、メールを変えずに更新したとき「自分自身」と重複してエラーになる
	 * @param email　入力されたメールアドレス（変更後）
	 * @param id　自分（更新対象）の会員 ID
	 * @return 存在する：true、存在しない：false
	 * @throws SQLException　DBエラー
	 */
	public static boolean existsByEmailExceptId(String email, int id) throws SQLException {
		boolean exists = false;
		try (Connection con = DBUtil.getConnection();
			PreparedStatement ps = con.prepareStatement(SQL_EXISTS_EMAIL_EXCEPT_ID)) {
			ps.setString(1, email);
			ps.setInt(2, id);
			
			try (ResultSet rs = ps.executeQuery()) {
				if (rs.next()) {
					exists =  rs.getBoolean(1);	
				}
			}
		}
		return exists;
	}
	
	/**
	 * 会員を１件更新する
	 * @param member　更新内容（id で更新対象を特定する）
	 * @return　更新件数（1：更新できた、0：その ID の会員がいなかった＝編集中に削除された）
	 * @throws SQLException　DBエラー（メールの重複の時はSQLIntegrityConstraintViolationException）
	 */
	public static int update(Member member) throws SQLException {
		try (Connection con = DBUtil.getConnection();
			PreparedStatement ps = con.prepareStatement(SQL_UPDATE)) {
			
			ps.setString(1, member.getName());
			ps.setInt(2, member.getAge());
			ps.setString(3, member.getEmail());
			ps.setInt(4, member.getId());
			
			return ps.executeUpdate();
		}
	}

}

	


