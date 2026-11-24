package dao;

import java.io.IOException;
import java.io.InputStream;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;


public class DBUtil {
	// 値は db.properties から読むので、ここでは書かない
	// ※ final は「1回だけ代入できる」。下の static ブロックで代入する
	private static final String URL;
	private static final String USER;
	private static final String PASSWORD;
	
	// static ブロック：DBUtil クラスが「初めて使われたとき」に1回だけ動く
		// ※ Web アプリ（Tomcat）では、WEB-INF/lib のドライバが自動で登録されないことがあるので、
		//    明示的に読み込んでおく
	static {
		try {
			// ①MySQL ドライバのクラスを読み込む → ドライバが DriverManager に自分を登録する
			Class.forName("com.mysql.cj.jdbc.Driver");
		} catch (ClassNotFoundException e) {
			// jar が無い = 起動しても DB が使えないので、ここで止める
			throw new RuntimeException("MySQL ドライバが見つかりません。WEB-INF/lib を確認してください", e);
		}
	
		// ② db.properties を読み込む
		// Properties: 「名前 = 値」の形の設定を入れるクラス
		Properties prop = new Properties();
		
		// getResourceAsStream:クラスと同じ場所（WEB-INF/classes）からファイルを読む
		try (InputStream in = DBUtil.class.getClassLoader().getResourceAsStream("db.properties")) {
			// ファイルがないと、例外ではなくnullが返る　→　自分で調べる
			if (in == null) {
				throw new IllegalStateException("db.propertiesが見つかりません。db.properties.example をコピーして使ってください");
			}
			prop.load(in);
		} catch (IOException e) {
			throw new RuntimeException("db.properties を読み込めません", e);
		}
		
		//  ③名前を指定して値を取り出す（＝左側と同じ名前にする）
		URL = prop.getProperty("db.url");
		USER = prop.getProperty("db.user");
		PASSWORD = prop.getProperty("db.password");
	}
	
	/**
	 * コネクションを取得する
	 * @return コネクション
	 * @throws SQLException DBエラー
	 */
	public static Connection getConnection() throws SQLException{
		// DBに接続して繋がったコネクションを返す
		return DriverManager.getConnection(URL, USER, PASSWORD);
	}
	
}