package com.example.demo.controller;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

/*
 * 응답상태 확인 기능
 * 제작자 : 박경환
 * 제작일 : 2025-10-19 00:50
 * 수정일 : 2026-03-08 10:24
 * 설명 : 서버의 생존확인 기능(ping -> pong)
 * 엔드포인트 : /api_wonderland/ping
*/

@RestController
public class PingController {
    // 보안 + 충돌 방지를 위해 리버스 프록시 사용
    // api <-> api_wonderland 으로 각각 변환하여 전송함
    @GetMapping("/api/ping")
    public String ping() {
        return "pong";
    }
}
