package com.example.demo.controller.auth;

import java.util.Map;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import jakarta.servlet.http.HttpSession;

/*
 * 세션 체크 기능
 * 제작자 : 박경환
 * 제작일 : 2025-10-17 22:10
 * 수정일 : (최초 작성)
 * 설명 : 클라이언트에서 세션 유효성을 확인 및 연장하기 위한 API 제공
 * 엔드포인트 : /session/check, /session/refresh
*/

@RestController
@RequestMapping("/api/session")
public class SessionController {

    @GetMapping("/check")
    public ResponseEntity<?> checkSession(HttpSession session) {
        Object user = session.getAttribute("user");
        if (user != null) {
            return ResponseEntity.ok(Map.of("active", true));
        } else {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(Map.of("active", false, "message", "세션이 만료되었습니다."));
        }
    }

    @PostMapping("/refresh")
    public ResponseEntity<?> refreshSession(HttpSession session) {
        Object user = session.getAttribute("user");
        if (user == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body("세션이 만료되었습니다.");
        }

        // 세션 타이머를 연장
        session.setMaxInactiveInterval(5 * 60); // 5분
        return ResponseEntity.ok("세션 연장 성공");
    }
}