package com.studyroom.member;

import com.studyroom.member.dto.LoginRequest;
import com.studyroom.member.dto.LoginResponse;
import com.studyroom.member.dto.SignupRequest;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final MemberService memberService;

    public AuthController(MemberService memberService) {
        this.memberService = memberService;
    }

    @PostMapping("/signup")
    public ResponseEntity<Long> signup(@RequestBody @Valid SignupRequest request) {
        return ResponseEntity.ok(memberService.signup(request.email(), request.password(), request.name()));
    }

    @PostMapping("/login")
    public ResponseEntity<LoginResponse> login(@RequestBody @Valid LoginRequest request) {
        String token = memberService.login(request.email(), request.password());
        return ResponseEntity.ok(new LoginResponse(token));
    }
}
