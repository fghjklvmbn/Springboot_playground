package com.example.demo.controller.auth;

import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.example.demo.dto.LoginRequest;
import com.example.demo.model.User;
import com.example.demo.repository.UserRepository;

import jakarta.servlet.http.HttpSession;

/*
 * 유저 체크 컨트롤러
 * 제작자 : 박경환
 * 제작일 : 2025-10-17 22:10
 * 수정일 : 2025-10-19 00:00
 * 설명 : 클라이언트에서 로그인 및 유효성을 확인하기 위한 API 제공
 * 엔드포인트 : /api/users/signup, /api/users/login, 
 * /api/users/logout, /api/users/me, 
 * /api/users/reset-password, /api/users/find-email
*/

@RestController
@RequestMapping("/api/users")
public class UserController {

    @Autowired
    private UserRepository userRepository;

    // 회원가입
    @PostMapping("/signup")
    public ResponseEntity<String> signup(@RequestBody User user) {
        if (userRepository.existsByEmail(user.getEmail())) {
            return ResponseEntity.badRequest().body("이미 등록된 이메일입니다.");
        }
        userRepository.save(user);
        return ResponseEntity.ok("회원가입 성공");
    }

    // 로그인
    @PostMapping("/login")
    public ResponseEntity<?> login(@RequestBody LoginRequest request, HttpSession session) {
        // 이미 로그인된 상태인지 확인
        Object existingUser = session.getAttribute("user");
        if (existingUser != null) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(Map.of(
                            "status", "already_logged_in",
                            "message", "이미 로그인된 상태이거나 유효하지 않은 요청입니다."
                    ));
        }

        return userRepository.findByEmail(request.getEmail())
                .filter(user -> user.getPassword().equals(request.getPassword()))
                .map(user -> {
                    // ✅ 세션에 User 객체 자체를 저장
                    session.setAttribute("user", user);
                    session.setMaxInactiveInterval(60 * 30); // 30분 유지

                    System.out.println("세션에 저장된 유저 ID: " + user.getUserId());

                    Map<String, Object> response = Map.of(
                            "status", "success",
                            "message", "로그인 성공",
                            "data", Map.of(
                                    "userId", user.getUserId(),
                                    "email", user.getEmail(),
                                    "nickname", user.getNickname()
                            )
                    );
                    return ResponseEntity.ok(response);
                })
                .orElseGet(() -> {
                    Map<String, Object> error = Map.of(
                            "status", "fail",
                            "message", "이메일 또는 비밀번호가 올바르지 않습니다."
                    );
                    return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(error);
                });
    }

    // 구버전 로그인 API
    // @PostMapping("/login")
    // public ResponseEntity<?> login(@RequestBody LoginRequest request, HttpSession session) {
    //     return userRepository.findByEmail(request.getEmail())
    //             .filter(user -> user.getPassword().equals(request.getPassword()))
    //             .map(user -> {
    //                 session.setAttribute("user", user);
    //                 System.out.println("세션에 저장된 유저: " + user);
    //                 return ResponseEntity.ok("로그인 성공");
    //             })
    //             .orElse(ResponseEntity.status(401).body("이메일 또는 비밀번호가 올바르지 않습니다."));
    // }

    // 로그아웃
    @PostMapping("/logout")
    public ResponseEntity<?> logout(HttpSession session) {
        session.invalidate(); // ✅ 세션 제거
        return ResponseEntity.ok("로그아웃 성공");
    }

    // 본인 정보 호출
    @GetMapping("/me")
    public ResponseEntity<?> me(HttpSession session) {
        Long userId = (Long) session.getAttribute("user");
        String email = (String) session.getAttribute("userEmail");

        if (userId == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(Map.of("status", "unauthorized", "message", "로그인 상태가 아닙니다."));
        }

        Map<String, Object> response = Map.of(
            "status", "success",
            "userId", userId,
            "email", email
        );
        return ResponseEntity.ok(response);
    }

    // 비밀번호 변경
    @PostMapping("/reset-password")
    public ResponseEntity<String> resetPassword(@RequestBody Map<String, String> request) {
        String email = request.get("email");
        String newPassword = request.get("newPassword");

        User user = userRepository.findByEmail(email).orElse(null);
        if (user == null) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body("등록되지 않은 이메일입니다.");
        }

        user.setPassword(newPassword);
        userRepository.save(user);
        return ResponseEntity.ok("비밀번호가 변경되었습니다.");
    }

    // 이메일 찾기
    @PostMapping("/find-email")
    public ResponseEntity<String> findEmail(@RequestBody Map<String, String> request) {
        String name = request.get("name");
        String phoneNumber = request.get("phone_number");

        User user = userRepository.findByNameAndPhoneNumber(name, phoneNumber).orElse(null);

        if (user == null) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body("일치하는 사용자를 찾을 수 없습니다.");
        }

        return ResponseEntity.ok(user.getEmail());
    }
}
