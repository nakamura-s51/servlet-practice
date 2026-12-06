package model;

import java.io.Serializable;

/**
 * 会員情報（web_members テーブルの1行）を入れる Bean
 * ※ Serializable：session に入れる物は、Tomcat がファイルに書き出すことがあるので付けておく
 */
public class Member implements Serializable {
	public static final long serialVersionUID = 1L;
	
	/** 会員番号 */
	private Integer id;
	/** 会員名 */
	private String name;
	/** 年齢 */
	private Integer age;
	/** メールアドレス */
	private String email;
	
	public Member() {
	
	}

	public String getName() {
		return name;
	}

	public void setName(String name) {
		this.name = name;
	}

	public Integer getAge() {
		return age;
	}

	public void setAge(Integer age) {
		this.age = age;
	}

	public String getEmail() {
		return email;
	}

	public void setEmail(String email) {
		this.email = email;
	}

	public Integer getId() {
		return id;
	}

	public void setId(Integer id) {
		this.id = id;
	}
	
	
}
