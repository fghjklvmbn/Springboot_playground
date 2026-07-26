package com.example.demo.controller;

import java.util.Map;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.example.demo.model.Story;
import com.example.demo.model.User;
import com.example.demo.repository.StoryRepository;
import com.fasterxml.jackson.databind.ObjectMapper;

import jakarta.servlet.http.HttpSession;
import lombok.RequiredArgsConstructor;

/*
 * 스토리 관리 컨트롤러
 * 제작자 : 박경환
 * 수정일 : 2026-03-12 19:48
 * 설명 : 클라이언트에서 스토리를 관리하기 위한 유효성을 확인후 각종 기능들을 위한 API 제공
 * 기능 : 스토리 수정, 좋아요 처리, 스토리 작성
 * 엔드포인트 : /api/story/update_manualDB, /api/story/like, /api/story/write_manualDB
*/


@RestController
@RequestMapping("/api/story")
@RequiredArgsConstructor
public class StoryManualController {
    private final StoryRepository storyRepository;
    private final ObjectMapper objectMapper = new ObjectMapper();

    @PutMapping("/update_manualDB")
    public ResponseEntity<?> updateManualStory(
            @RequestBody Map<String, Object> request,
            HttpSession session
    ) {
        User user = (User) session.getAttribute("user");
        if (user == null) {
            return ResponseEntity.status(401).body("로그인된 사용자가 없습니다.");
        }

        Integer storyIdInt = (Integer) request.get("storyId");
        String title = (String) request.get("title");
        String genre = (String) request.get("genre");
        @SuppressWarnings("unchecked")
        Map<String, Object> textJson = (Map<String, Object>) request.get("textJson");

        if (storyIdInt == null || title == null || genre == null || textJson == null) {
            return ResponseEntity.badRequest().body("필수 항목이 누락되었습니다.");
        }

        try {
            Story story = storyRepository.findById(Long.valueOf(storyIdInt))
                    .orElse(null);

            if (story == null) {
                return ResponseEntity.badRequest().body("해당 storyId를 찾을 수 없습니다.");
            }


            String textJsonStr = objectMapper.writeValueAsString(textJson);

            story.setTitle(title);
            story.setGenre(genre);
            story.setTextJson(textJsonStr);

            storyRepository.save(story);

            return ResponseEntity.ok(Map.of(
                    "message", "스토리 업데이트 성공",
                    "storyId", story.getStoryId()
            ));
        } catch (Exception e) {
            return ResponseEntity.status(500).body("스토리 업데이트 중 오류 발생");
        }
    }
    @GetMapping("/likeCount/{storyId}")
    public ResponseEntity<?> getLikeCount(@PathVariable Long storyId) {
        try {
            return storyRepository.findById(storyId)
                .map(story -> ResponseEntity.<Object>ok(story.getLikeCount())) // Integer 또는 int 반환
                .orElseGet(() -> ResponseEntity.status(HttpStatus.NOT_FOUND)
                                                .body((Object)("스토리를 찾을 수 없습니다. id=" + storyId)));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                                    .body("좋아요 수 조회 중 오류 발생 : " + e.getMessage());
        }
    }

    // 좋아요 기능
    @PostMapping("/like")
    public ResponseEntity<?> likeStory(
            @RequestBody Map<String, Object> request,
            HttpSession session
        ) {
        User user = (User) session.getAttribute("user");
        if (user == null) {
            return ResponseEntity.status(401).body("로그인된 사용자가 없습니다.");
        }
        Integer storyId = (Integer) request.get("storyId");
        
        // 유효성 검사(storyId, likeCount, isShared
        if (storyId == null) {
            return ResponseEntity.badRequest().body("스토리 이름이 누락되었습니다. 다시시도해주세요");
        }
        try {
            Story story = storyRepository.findById(Long.valueOf(storyId))
                    .orElse(null);
            
            // 스토리 존재 여부 및 공개 상태 확인
            if (story == null) {
                return ResponseEntity.badRequest().body("해당 storyId를 찾을 수 없습니다.");
            }

            if (story.getIsShared() == false) {
                return ResponseEntity.badRequest().body("비공개되어 있는 스토리입니다. 공개되어 있는 스토리에 대해 다시시도해주세요");
            }

            int likes = story.getLikeCount();
            story.setLikeCount(likes + 1);
            storyRepository.save(story);

            // DB 반영후 결과 산출
            // 이때 기존에 있는 좋아요수를 사용하지 않고 DTO에서 가져온다
            return ResponseEntity.ok(Map.of(
                    "message", "스토리 좋아요 성공",
                    "storyId", story.getStoryId(),
                    "totalLikes", story.getLikeCount()
            ));
        } catch (Exception e) {
            return ResponseEntity.status(500).body("스토리 좋아요 중 오류 발생");
        }
    }

    @PostMapping("/write_manualDB")
    public ResponseEntity<?> saveManualStory(
            @RequestBody Map<String, Object> request,
            HttpSession session
    ) {
        // 1. 로그인 사용자 확인
        User user = (User) session.getAttribute("user");
        if (user == null) {
            return ResponseEntity.status(401).body("로그인된 사용자가 없습니다.");
        }

        // 2. 파라미터 추출
        String title = (String) request.get("title");
        String genre = (String) request.get("genre");
        @SuppressWarnings("unchecked")
        Map<String, Object> textJson = (Map<String, Object>) request.get("textJson");

        if (title == null || genre == null || textJson == null) {
            return ResponseEntity.badRequest().body("필수 항목이 누락되었습니다.");
        }

        try {
            // 3. JSON 직렬화
            String textJsonStr = objectMapper.writeValueAsString(textJson);

            // 4. 새로운 Story 저장
            Story story = Story.builder()
                    .author(user)
                    .title(title)
                    .genre(genre)
                    .textJson(textJsonStr)
                    .selectedJson("{}")
                    .isDraft(true)
                    .isShared(false)
                    .build();
            storyRepository.save(story);

            return ResponseEntity.ok(Map.of(
                    "message", "스토리 저장 성공",
                    "storyId", story.getStoryId()
            ));
        } catch (Exception e) {
            return ResponseEntity.status(500).body("스토리 저장 중 오류 발생");
        }
    }
}