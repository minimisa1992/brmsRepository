package com.example.demo.form;

import lombok.Data;

/**
 * ログイン画面 form
 * 
 * @author minim
 */

//@Data が getter と setter を勝手に作ってくれる
//ソース → getter、setter を設定してもよい
@Data
public class LoginForm {

	//ログインID
	private String loginId;

	//パスワード
	private String password;

}
