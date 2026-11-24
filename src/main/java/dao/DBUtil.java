package dao;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;


public class DBUtil {
	// 接続先：localhost の MySQL（ポート3306）の practice データベース
	private static final String URL = "jdbc:mysql://localhost:3306/practice";
	
	private static final String USER = "root";
	private static final String PASSWORD = "";
	
	// static ブロック：DBUtil クラスが「初めて使われたとき」に1回だけ動く
		// ※ Web アプリ（Tomcat）では、WEB-INF/lib のドライバが自動で登録されないことがあるので、
		//    明示的に読み込んでおく
	static {
		try {
			// MySQL ドライバのクラスを読み込む → ドライバが DriverManager に自分を登録する
			Class.forName("com.mysql.cj.jdbc.Driver");
		} catch (ClassNotFoundException e) {
			// jar が無い = 起動しても DB が使えないので、ここで止める
			throw new RuntimeException("MySQL ドライバが見つかりません。WEB-INF/lib を確認してください", e);
		}
	}
	
	/**
	 * コネクションを取得する
	 * @return　コネクション
	 * @throws SQLException　例外
	 */
	public static Connection getConnection() throws SQLException {
		// DB に接続して、つながった Connection を返す
		// ※ 使い終わったら close が必要 → DAO 側で try-with-resources を使って自動で閉じている
		return DriverManager.getConnection(URL, USER, PASSWORD);
	}
}
