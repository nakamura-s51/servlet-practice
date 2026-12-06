package model;

import java.io.Serializable;


/**
 * ログインするアカウント（web_accounts テーブルの1行）を入れる Bean
 * 【Member との違い】Member = 管理されるデータ、Account = アプリを操作する人
 * ※ Serializable：session に入れる物は、Tomcat がファイルに書き出すことがあるので付けておく
 */
public class Account implements Serializable {
	// 書き出したものを読み戻すとき、「同じ形のクラスか」を確認するための番号
	private static final long serialVersionUID = 1L;
		
	/** アカウントID */
	private Integer id;
	/** ログインID */
	private String loginId;
	/** ハッシュ化したパスワード */
	private String passwordHash;
	/** アカウント名 */
	private String name;
	
	public Account() {}

	public Integer getId() {
		return id;
	}

	public void setId(Integer id) {
		this.id = id;
	}

	public String getLoginId() {
		return loginId;
	}

	public void setLoginId(String loginId) {
		this.loginId = loginId;
	}

	public String getPasswordHash() {
		return passwordHash;
	}

	public void setPasswordHash(String passwordHash) {
		this.passwordHash = passwordHash;
	}

	public String getName() {
		return name;
	}

	public void setName(String name) {
		this.name = name;
	}
	
	
	

}
