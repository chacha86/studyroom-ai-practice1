package com.studyroom.global.auth;

import com.studyroom.member.Member;
import com.studyroom.member.MemberRepository;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.stereotype.Component;
import org.springframework.web.method.HandlerMethod;
import org.springframework.web.servlet.HandlerInterceptor;

@Component
public class AdminOnlyInterceptor implements HandlerInterceptor {

    private final MemberRepository memberRepository;

    public AdminOnlyInterceptor(MemberRepository memberRepository) {
        this.memberRepository = memberRepository;
    }

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) throws Exception {
        if (!(handler instanceof HandlerMethod method) || !method.hasMethodAnnotation(AdminOnly.class)) {
            return true;
        }
        Long memberId = (Long) request.getAttribute(AuthInterceptor.LOGIN_MEMBER_ID);
        boolean admin = memberId != null && memberRepository.findById(memberId).map(Member::isAdmin).orElse(false);
        if (!admin) {
            response.sendError(HttpServletResponse.SC_FORBIDDEN);
            return false;
        }
        return true;
    }
}
