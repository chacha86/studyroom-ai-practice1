package com.studyroom.member;

import com.studyroom.member.dto.LoginRequest;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

import static org.assertj.core.api.Assertions.assertThatThrownBy;

@SpringBootTest
@Transactional
class AuthControllerTest {

    @Autowired
    AuthController authController;

    @Autowired
    MemberService memberService;

    @Test
    @DisplayName("잘못된 비밀번호로는 로그인되지 않는다")
    void wrongPassword() {
        memberService.signup("wrong@example.com", "pw1234", "틀림");

        assertThatThrownBy(() -> authController.login(new LoginRequest("wrong@example.com", "nope")))
                .isInstanceOf(IllegalArgumentException.class);
    }
}
