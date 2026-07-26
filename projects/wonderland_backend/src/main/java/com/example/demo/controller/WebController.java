package com.example.demo.controller;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.RequestMapping;

/*
 * 사이트 우회 기능
 * 제작자 : 박경환
 * 제작일 : 2026-03-12 19:32
 * 수정일 : (최초 작성)
 * 설명 : 404 오류를 일어나지 않도록 주소 오입력시 메인 사이트로 이동하는 기능이다.
 * 엔드포인트 : /, /{path:[^\\.]*}
*/

@Controller
public class WebController {
    // 404 방지 우회 기능(전부 main.html으로 이동하도록)
    @RequestMapping(value = {"/{path:[^\\.]*}", "/"})
    public String redirect() {
        return "forward:/main.html";
    }
}
