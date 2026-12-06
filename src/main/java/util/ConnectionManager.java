package util;

import java.sql.Connection;
import java.sql.SQLException;

import javax.naming.InitialContext;
import javax.naming.NamingException;
import javax.sql.DataSource;

/**
 * DBへの接続を取り出すクラス（Tomcat のコネクションプールから借りる）
 */
public class ConnectionManager {

	/**
	 * コネクションを取得する
	 * @return	コネクション
	 * @throws NamingException	設定（context.xml）の名前が見つからない場合
	 * @throws SQLException	DBエラー
	 */
	public static Connection getConnection() throws NamingException, SQLException {
		
		// 設定の名前で探す入り口を用意する
		InitialContext in = new InitialContext();
		// context.xmlのResourceを名前で探して、DataSourceとして受け取る
		//"java:comp/env/~"はこのアプリ用の設定置き場（決まった書き方）
		DataSource ds = (DataSource) in.lookup("java:comp/env/jdbc/practice");
		// コネクションを取得して返す
		return ds.getConnection();
	}
}
