package util;


/**
 * session に入れる時の名前をまとめたクラス
 * 役割：名前の書き間違いを防ぐ（間違えると赤い✖ですぐ分かる️）
 */
public class SessionKeys {
	// ログイン中のアカウント（入れる：LoginServlet / 見る：LoginFilter、list.jsp）
	public static final String LOGIN_ACCOUNT = "loginAccount";
	
	// 一覧に1回だけ出すメッセージ（フラッシュメッセージ）
	public static final String MESSAGE = "message";
	// new しないクラスなので、コンストラクタを private にする
	private SessionKeys() {}

}
