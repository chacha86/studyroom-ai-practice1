package com.studyroom.member;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

@SpringBootTest
@Transactional
class AuthServiceTest {

    @Autowired
    MemberService memberService;

    @Test
    @DisplayName("[F01] 이메일 중복 가입은 거절된다")
    void duplicateEmail() {
        memberService.signup("dup@example.com", "pw1234", "중복");

        assertThatThrownBy(() -> memberService.signup("dup@example.com", "pw5678", "중복2"))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    @DisplayName("[F01] 올바른 비밀번호로 로그인된다")
    void login() {
        memberService.signup("login@example.com", "pw1234", "로그인");

        assertThat(memberService.login("login@example.com", "pw1234")).isNotBlank();
    }
}
