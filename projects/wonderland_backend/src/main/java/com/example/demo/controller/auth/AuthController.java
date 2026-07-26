package com.example.demo.controller.auth;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.example.demo.repository.UserRepository;

import jakarta.servlet.http.HttpSession;
import lombok.RequiredArgsConstructor;

/*
 * 로그인 체크 컨트롤러
 * 제작자 : 박경환
 * 수정일 : 2026-03-13 13:42
 * 설명 : 클라이언트에서 로그인 유효성을 확인하기 위한 기능 제공
 * 엔드포인트 : /api/auth/me
*/


@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {

    private final UserRepository userRepository;

    @GetMapping("/me")
    public ResponseEntity<?> me(HttpSession session) {
        Object user = session.getAttribute("user");
        if (user != null) {
            return ResponseEntity.ok(user);
            
        } else {
            return ResponseEntity.status(401).body("로그인 상태가 아닙니다.");
        }
    }

}