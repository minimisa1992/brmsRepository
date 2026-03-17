package com.example.demo.config;

import org.dozer.DozerBeanMapper;
import org.dozer.Mapper;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;

@Configuration
public class BeanDefine {

	@Bean
	PasswordEncoder passwordEncoder() {
		return new BCryptPasswordEncoder();
	}

	@Bean
	Mapper mapper() {
		return new DozerBeanMapper();
	}
}
//@Configuration と セットで＠Bean を付与したメソッドはDIコンテナに登録され
//DI注入 (RequiredArgsConstructor 配下で private final してインスタンス化) することができる
