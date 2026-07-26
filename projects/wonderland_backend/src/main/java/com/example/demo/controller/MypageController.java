package com.example.demo.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.example.demo.dto.NicknameRequest;
import com.example.demo.dto.PasswordChangeRequest;
import com.example.demo.model.User;
import com.example.demo.repository.UserRepository;

import jakarta.servlet.http.HttpSession;
import lombok.RequiredArgsConstructor;

/*
 * 회원정보 관리 기능
 * 제작자 : 박경환
 * 제작일 : 2025-10-19 00:50
 * 수정일 : 2026-07-21 07:10
 * 설명 : 서버의 사용자 관리 기능 설명 추가
 * 엔드포인트 : /api_wonderland/mypage/myinfo, /myinfoupdate, /nickname, /unregister
*/

@RestController
@RequestMapping("/api/mypage")
@RequiredArgsConstructor
public class MypageController {

    private final UserRepository userRepository;

    // 회원 정보 조회 (POST /mypage/myinfo)
    @PostMapping("/myinfo")
    public ResponseEntity<?> getMyInfo(HttpSession session) {
        User user = (User) session.getAttribute("user");
        if (user != null) {
            return ResponseEntity.ok(user);
        } else {
            return ResponseEntity.status(401).body("로그인 필요");
        }
    }

    // 회원 정보 수정 (PUT /mypage/myinfoupdate)
    @PutMapping("/myinfoupdate")
    public ResponseEntity<?> updateInfo(@RequestBody PasswordChangeRequest request, HttpSession session) {
        User user = (User) session.getAttribute("user");
        if (user == null) return ResponseEntity.status(401).body("로그인 필요");

        if (!user.getPassword().equals(request.getCurrentPassword())) {
            return ResponseEntity.status(400).body("현재 비밀번호 불일치");
        }

        user.setPassword(request.getNewPassword());
        userRepository.save(user);
        session.setAttribute("user", user);

        return ResponseEntity.ok("비밀번호 변경 성공");
    }

    // 닉네임 수정(PUT /mypage/nickname)
    @PutMapping("/nickname")
    public ResponseEntity<?> updateNickname(@RequestBody NicknameRequest request, HttpSession session) {
        User user = (User) session.getAttribute("user");
        if (user == null) return ResponseEntity.status(401).body("로그인 필요");

        user.setNickname(request.getNickname());
        userRepository.save(user);
        session.setAttribute("user", user);

        return ResponseEntity.ok("닉네임 변경 완료");
    }

    // 회원 탈퇴(DELETE /mypage/unregister)
    @DeleteMapping("/unregister")
    public ResponseEntity<?> deleteAccount(HttpSession session) {
        User user = (User) session.getAttribute("user");
        if (user == null) return ResponseEntity.status(401).body("로그인 필요");

        userRepository.deleteById(user.getUserId());
        session.invalidate(); // 세션 만료
        return ResponseEntity.ok("회원 탈퇴 성공");
    }


}
