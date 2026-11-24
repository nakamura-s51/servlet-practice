package validator;

import java.util.ArrayList;
import java.util.List;

import model.Member;

/**
 * 会員の入力チェック（登録と編集で同じルールを使う）
 * 【役割】名前・年齢・メールの形を調べ、エラーメッセージを返す
 * ※ メールの重複チェックは、登録と編集で比べる相手が違うので、各 Servlet で行う
 */
public class MemberValidator {
	// 年齢の範囲（変える時はここだけ直せばいい）
	private static final int MIN_AGE = 0;
	private static final int MAX_AGE = 150;

	// new しないクラスなのでコンストラクタをprivateにする
	private MemberValidator() {}
	
	/**
	 * 入力チェックをする
	 * @param member　入力値を詰めた会員
	 * @return　エラーメッセージのリスト（エラーがなければ空のリスト）
	 */
	public static List<String> validate(Member member) {
		// エラーを全て集める（１つ目で止めない）
		List<String> errors = new ArrayList<>();
		
		// ①名前：未入力、またはスペースだけならエラー
		if (member.getName() == null || member.getName().isBlank()) {
			errors.add("名前を入力してください");
		}
		
		// ②年齢：null = 数字に変換できなかった（下の toInteger が null を返した）
		// ※ null を先に調べる、nullのまま age < 0 と比べるとNullPointerException
		Integer age = member.getAge();
		if (age == null) {
			errors.add("年齢は数字で入力してください");
		} else if (age < MIN_AGE || age > MAX_AGE) {
			errors.add("年齢は" + MIN_AGE + "〜" + MAX_AGE + "で入力してください");
		}
		 
		// メールの形が正しくなければエラー
		// ※ ！は「〜でない」　isValidEmail が　false の時、この中に入る
		if (!isValidEmail(member.getEmail())) {
			errors.add("メールアドレスの形式が正しくありません");
		}
		return errors;
	}
	
	/**
	 * メールの形が正しいか（Servlet が重複チェックをするかどうかの判断にも使う）
	 * @param email メールアドレス
	 * @return　正しければ true
	 */
	public static boolean isValidEmail(String email) {
		// nullを先に調べる（nullにcontainsを呼ぶとNullPointerException）
		return email != null && email.contains("@");
	}
	
	/**
	 * 文字列を整数に変換する
	 * @param str 画面で入力された文字列
	 * @return 整数（変換できなければnull）
	 */
	public static Integer toInteger(String str) {
		try {
			return Integer.parseInt(str);
		} catch (NumberFormatException e) {
			// 数字でない、または未入力　→　例外で止めず、nullを返してvalidateに判断を任せる
			// ※ int は nullを入れられないので、戻り値は Integerにしている
			return null;
		}
	}
}
