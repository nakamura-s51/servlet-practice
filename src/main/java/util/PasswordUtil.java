package util;

import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.security.spec.InvalidKeySpecException;
import java.util.Base64;

import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;

/**
 * パスワードのハッシュ化と照合
 * 保存形式：ソルト(Base64):ハッシュ(Base64)」
 */
public class PasswordUtil {
	private static final String ALGORITHM = "PBKDF2WithHmacSHA256";
	private static final int ITERATIONS = 210_000; //計算の繰り返し回数（多いほど総当たりに強い）
	private static final int KEY_LENGTH = 256; // ハッシュの長さ（ビット）
	private static final int SALT_LENGTH = 16; // ソルトの長さ（バイト）
	
	/**
	 * パスワードをハッシュ化する（登録時に使う）
	 * @param password　平文のパスワード
	 * @return　「ソルト：ハッシュ」の文字列（DBのpassword_hash に保存する）
	 * @throws InvalidKeySpecException 
	 */
	public static String hash(String password) {
		// ① ソルトを入れる箱を用意する（この時点では 0 が16個並んでいるだけ）
		byte[] salt = new byte[SALT_LENGTH];
		
		// ② 箱の中身をランダムな値で埋める
		// ※ nextBytes は戻り値で返すのではなく、渡した配列の中身を書き換える
		// ※ Random ではなく SecureRandom を使う（Random は次の値を予測されるおそれがある）
		new SecureRandom().nextBytes(salt);
		
		// ③ パスワードとソルトを混ぜてハッシュ化する
		byte[] hash = pbkdf2(password, salt);
		
		// ④ byte 配列のままだと VARCHAR の列に入れられないので、Base64 で文字列にする
		// ※ Base64 は「文字列への書き換え」で、元に戻せる。隠しているのはハッシュ化のほう
		Base64.Encoder encoder = Base64.getEncoder();
		// ⑤ ソルトもログイン時に必要なので、「:」でつないで一緒に返す
		return encoder.encodeToString(salt) + ":" + encoder.encodeToString(hash);
	}
		
	
	/**
	 * 入力されたパスワードが、保存されているハッシュと一致するか（ログイン時に使う）
	 * @param password　入力されたパスワード
	 * @param stored　DBのpassword_hash(「ソルト：ハッシュ」)
	 * @return　一致すれば true
	 * @throws InvalidKeySpecException 
	 */
	public static boolean verify(String password, String stored) {
		// ① 「ソルト:ハッシュ」を「:」で2つに分ける → parts[0]=ソルト、parts[1]=ハッシュ
		// ※ Base64 の文字に「:」は出てこないので、区切りに使っても混ざらない
		String[] parts = stored.split(":");
		
		// 2つに分かれない = 保存データの形がおかしい → 照合できないので「不一致」にする
		if (parts.length != 2) {
			return false;
		}
		
		// ② Base64 の文字列を、元の byte 配列に戻す（hash() の④の逆）
		Base64.Decoder decoder = Base64.getDecoder();
		byte[] salt = decoder.decode(parts[0]);
		byte[] expected = decoder.decode(parts[1]); // expected = 正解のハッシュ
		
		// ③ 入力されたパスワードを、登録時と「同じソルト」でハッシュ化する
		// ※ ソルトが違うと、正しいパスワードでも別のハッシュになってしまう
		byte[] actual = pbkdf2(password, salt); // actual = 今回のハッシュ
		
		// ④ 正解と今回のハッシュを比べる（ハッシュを元に戻すのではなく、ハッシュ同士で比べる）
		// ※ 途中で違いが見つかっても最後まで比べるので、処理時間から中身を推測されにくい
		return MessageDigest.isEqual(expected, actual);
	}
	
	
	/**
	 * 実際にハッシュの計算をする（hash と verify で同じ計算をするため、1か所にまとめた）
	 * private = このクラスの中からだけ呼べる
	 * @param password 平文のパスワード
	 * @param salt     ソルト
	 * @return ハッシュ
	 */
	private static byte[] pbkdf2(String password, byte[] salt) {
		try {
			// ① 計算の材料をまとめる（パスワード・ソルト・繰り返し回数・長さ）
			// ※ toCharArray は、PBEKeySpec が char 配列で受け取る決まりなので変換している
			PBEKeySpec spec = new PBEKeySpec(password.toCharArray(), salt, ITERATIONS, KEY_LENGTH);
			
			// ② 計算する道具を用意する（PBKDF2 の担当者を呼ぶ）
			 SecretKeyFactory factory =  SecretKeyFactory.getInstance(ALGORITHM);
			 
			// ③ 材料を渡して計算し、結果を byte 配列で取り出す
			 return factory.generateSecret(spec).getEncoded();
			
		} catch (NoSuchAlgorithmException | InvalidKeySpecException e) {
			// 「|」は「どちらの例外でも」という意味（マルチキャッチ）
			// NoSuchAlgorithm = 方式の名前が間違い、InvalidKeySpec = 材料がおかしい
			// どちらもコードの書き間違いが主な原因で、利用者の入力ミスではない
			// → 呼び出し側に毎回 try-catch を書かせないよう、非検査例外に包んで投げ直す
			// ※ ( ) の中の e は「元の原因」。渡しておくと、エラー画面に本当の原因も表示される
			throw new IllegalStateException(e);
		}
	}
	
	/**
	 * 初期アカウント用のハッシュを作るためのmain（Web アプリからは呼ばれない）
	 * Eclipceで右クリック→実行→Javaアプリケーション
	 * @param args
	 * @throws InvalidKeySpecException 
	 */
	public static void main(String[] args) {
		String hash = PasswordUtil.hash("password123");
		
		// DB に INSERT する文字列（ソルトがランダムなので、実行するたびに変わる）
		System.out.println(hash);
		// 正しいパスワード → true になるはず
		System.out.println("照合（正）：" + PasswordUtil.verify("password123", hash));
		// 1文字違い → false になるはず
		System.out.println("照合（偽）：" + PasswordUtil.verify("password124", hash));
	}
}


