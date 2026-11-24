package dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

import model.Member;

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
	 * @param member　登録する会員情報（idはDBが1件登録するので不要）
	 * @throws SQLException　DBエラー（メールの重複の時はSQLIntegrityConstraintViolationException）
	 */
	public static void insert(Member member) throws SQLException {
		// try ( ) の中に書いたものは、ブロックを抜けると自動で close される（try-with-resources）
				// → close し忘れて接続が残り続けるのを防ぐ
		
		// DBに接続する
		try (Connection con = DBUtil.getConnection();
			// ？付きのSQLを準備する
			PreparedStatement ps = con.prepareStatement(SQL_INSERT)) {
			// 会員情報クラスのフィールドからDBのテーブルへ追加する
			// SQLの？に、左から順番に値をはめ込む（まだDBには送っていない）
			// ※値を直接SQLにはめ込まず？を使うのはSQLインゼクションを防ぐため
			ps.setString(1, member.getName()); //1番目の？←名前
			ps.setInt(2, member.getAge()); // 2番目の ? ← 年齢
			ps.setString(3, member.getEmail()); // 3番目の ? ← メール
			
			// ここで初めて SQL を実行する（INSERT なので executeUpdate）
			// ※ 戻り値は「追加された件数」だが、登録では使わないので受け取っていない
			ps.executeUpdate();
		}
	}
	
	/**
	 * 全会員を ID 順に取得する
	 * @return　会員のリスト（0件の時はからのリスト、nullは返さない）
	 * @throws SQLException　DBエラー
	 */
	public static List<Member> findAll() throws SQLException {
		// 結果を入れるリストを生成する
		// ※ 最後に try の外で return するので、try の外で作っておく
		// ※ 1件も無ければ空のまま返る → list.jsp の ${empty members} で「会員がいません」になる
		List<Member> members = new ArrayList<>();
		// DBを接続する
		try (Connection con = DBUtil.getConnection();
				//SQLを準備する
		     PreparedStatement ps = con.prepareStatement(SQL_FIND_ALL);
				// SELECT を実行して、結果の表（ResultSet）を受け取る
				 // ※ ? が無い SQL なので、setXxx 不要。try ( ) の中ですぐ実行してよい
			ResultSet rs = ps.executeQuery()) {
			// rs.next()：カーソルを次の行に進め、行があれば true、無ければ false
			// ※ カーソルは最初「1行目の手前」にいる → 1回目の next() で1行目に移動
		    while (rs.next()) {
		    	// 今の行の値を Member（Bean）に詰め替える
				// ※ "id" などは SELECT に書いた列名と対応している
		    	Member m = new Member();
		    	m.setId(rs.getInt("id"));
		    	m.setName(rs.getString("name"));
		    	m.setAge(rs.getInt("age"));
		    	m.setEmail(rs.getString("email"));
		    	// 完成した会員情報オブジェクトをリストへ格納する
		    	members.add(m);
		    }
		}  // ← ここで rs → ps → con の順に自動で close される
		return members;
	}
	
	/**
	 * 同じメールアドレスの会員が、すでに登録されているか（新規登録用）
	 * ※ 更新のときは、自分自身を除いて調べる existsByEmailExceptId を使う
	 * @param 調べたいメールアドレス
	 * @return　存在する：true 、存在しない：false
	 * @throws SQLException DBエラー
	 */
	public static boolean existsByEmail(String email) throws SQLException {
		// // 結果を入れる変数（try の外で return するので、try の外で作っておく）
		boolean exists = false;
		// DBを接続する
		try (Connection con = DBUtil.getConnection();
				// ？付きのSQLを準備する
			PreparedStatement ps = con.prepareStatement(SQL_EXISTS_EMAIL)) {
			// １番目の?に調べたいメールを入れる
			ps.setString(1, email);
			// ? を埋めてから実行したいので、ResultSet は内側の try で作る
			// SELECT EXISTSを実行して結果の表（rs）を受け取る
			try (ResultSet rs = ps.executeQuery()) {
				// EXISTS の結果は必ず「1行・1列」（あれば 1、無ければ 0）
				// ※ 1行でも、カーソルは「1行目の手前」にいるので next() で移動が必要
				//   1行だけなので while ではなく if
				if (rs.next()) {
					// 1 = 1番目の「列」（setString の 1 は 1番目の「?」で、意味が違う）
					// MySQL の 1 / 0 が true / false に変換される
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
		// DBを接続する
		try (Connection con = DBUtil.getConnection();
			// SQLを準備する
			PreparedStatement ps = con.prepareStatement(SQL_DELETE)) {
			// １番目の？に削除するIDを入れる
			ps.setInt(1, id);
			// DELETE　を実行し削除した件数を返す
			// ※ 対象が無くてもエラーにならず 0 が返る
			//   → 呼び出し元（MemberListServlet）で 1 / 0 を見てメッセージを変えている
			// ※ try の中で return しても、ps → con は自動で close される
			return ps.executeUpdate();
		} 
	}
	
	/**
	 * 指定したIDで１件取得する
	 * @param id　取得する会員のID
	 * @return　会員情報（そのIDの会員がいなければ null）
	 * @throws SQLException　DBエラー
	 */
	public static Member findById(int id) throws SQLException {
		// DBを接続する
		try (Connection con = DBUtil.getConnection();
			//？付きの SQLを準備する
			PreparedStatement st = con.prepareStatement(SQL_FIND_BY_ID)) {
			// １番目の？に取得する会員のIDを入れる
			st.setInt(1, id);
			
			// ? を埋めてから実行したいので、ResultSet は内側の try で作る
			// SELECTを実行し結果の表(rs)を受け取る
			try (ResultSet rs = st.executeQuery()) {
			// 行があれば（＝その ID の会員がいれば）true
			// ※ id は主キーなので結果は最大1行 → while ではなく if
			if (rs.next()) {
				// 行の値を Member（Bean）に詰め替える
				Member member = new Member();				
				member.setId(rs.getInt("id"));
				member.setName(rs.getString("name"));
				member.setAge(rs.getInt("age"));
				member.setEmail(rs.getString("email"));
				return member;
				}
			// 行が無かった（＝その ID の会員がいない）ので null を返す
			// → 呼び出し元（MemberEditServlet#doGet）で null チェックして一覧へ戻している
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
		// 結果を入れる変数（try の外で return するので、try の外で作っておく）
		boolean exests = false;
		// DBを接続する
		try (Connection con = DBUtil.getConnection();
			// ？付きのSQLを準備する
			PreparedStatement ps = con.prepareStatement(SQL_EXISTS_EMAIL_EXCEPT_ID)) {
			// 1番目の？に入力されたメール
			ps.setString(1, email);
			// 2番目の？に自分の ID（id != ? で自分を除外する）
			ps.setInt(2, id);
			
			// EXISTS を実行し結果表（rs）を受け取る
			try (ResultSet rs = ps.executeQuery()) {
				// EXISTS の結果は必ず「1行・1列」（あれば 1、無ければ 0）
				if (rs.next()) {
					// 1 = 1番目の「列」
					exests =  rs.getBoolean(1);	
				}
			}
		}
		return exests;
	}
	
	/**
	 * 会員を１件更新する
	 * @param member　更新内容（id で更新対象を特定する）
	 * @return　更新件数（1：更新できた、0：その ID の会員がいなかった＝編集中に削除された）
	 * @throws SQLException　DBエラー（メールの重複の時はSQLIntegrityConstraintViolationException）
	 */
	public static int update(Member member) throws SQLException {
		// DBを接続する
		try (Connection con = DBUtil.getConnection();
			//?付きのSQLを準備する
			PreparedStatement ps = con.prepareStatement(SQL_UPDATE)) {
			
			// SQL の ? に、出てくる順番で値をはめ込む（まだ DB には送っていない）
			ps.setString(1, member.getName());
			ps.setInt(2, member.getAge());
			ps.setString(3, member.getEmail());
			ps.setInt(4, member.getId());
			
			// UPDATE を実行し、更新件数を返す（delete と同じく、対象が無くても 0 でエラーにならない）
			return ps.executeUpdate();
		}
	}

}

	


