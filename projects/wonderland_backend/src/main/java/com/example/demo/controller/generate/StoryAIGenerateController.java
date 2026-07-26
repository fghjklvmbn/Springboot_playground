package com.example.demo.controller.generate;

import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.example.demo.dto.RecentViewDTO;
import com.example.demo.model.Story;
import com.example.demo.model.User;
import com.example.demo.repository.StoryRepository;
import com.example.demo.service.UserStoryViewService;
import com.fasterxml.jackson.databind.ObjectMapper;

import jakarta.servlet.http.HttpSession;
import lombok.RequiredArgsConstructor;

/*
 * 스토리 인공지능 도움 생성 기능
 * 제작자 : 박경환
 * 제작일 : 2026-03-12 19:48
 * 수정일 : (최초 작성)
 * 설명 : 이야기 관련 DB 작업 처리
 * 엔드포인트 : /api/story, /api/story/recent/{storyId}, 
 * /api/story/create, /api/story/{storyId}/toggle-share
 * TODO : 호출시 recent 테이블에 기록 남기기 로직 추가 
*/

@RestController
@RequestMapping("/api/story")
@RequiredArgsConstructor
public class StoryAIGenerateController {

    private final StoryRepository storyRepository;
    private final UserStoryViewService userStoryViewService;
    private final ObjectMapper mapper = new ObjectMapper();

    /** ✅ 최근 본 작품 목록 조회 */
    @GetMapping("/recent")
    public ResponseEntity<?> getRecentViews(HttpSession session) {
        User user = (User) session.getAttribute("user");
        if (user == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body("로그인이 필요합니다.");
        }

        try {
            List<RecentViewDTO> recentList = userStoryViewService.getRecentViews(user).stream()
                    .map(v -> new RecentViewDTO(
                            v.getStory().getStoryId(),
                            v.getStory().getTitle(),
                            v.getStory().getGenre(),
                            v.getViewedAt()
                    ))
                    .collect(Collectors.toList());

            if (recentList.isEmpty()) {
                return ResponseEntity.status(HttpStatus.NO_CONTENT).body("최근 본 작품이 없습니다.");
            }

            return ResponseEntity.ok(recentList);

        } catch (IllegalArgumentException e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(e.getMessage());
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("최근 작품 조회 중 오류가 발생했습니다.");
        }
    }

    /** ✅ 최근 본 작품 추가 (작품 클릭 시 호출) */
    @PostMapping("/recent/{storyId}")
    public ResponseEntity<?> addRecentView(@PathVariable Long storyId, HttpSession session) {
        User user = (User) session.getAttribute("user");

        if (user == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body("로그인이 필요합니다.");
        }

        try {
            userStoryViewService.recordView(user.getUserId(), storyId);
            return ResponseEntity.ok(Map.of("status", "success", "message", "최근 본 작품에 추가됨"));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(e.getMessage());
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("최근 본 작품 추가 중 오류 발생");
        }
    }

    // 이야기 생성 API
    @PostMapping("/create")
    public ResponseEntity<?> createStory(
            @RequestBody Map<String, Object> request//,
            // HttpSession session
    ) {
        // 1) 로그인 사용자 체크
        // User user = (User) session.getAttribute("user");
        // if (user == null) {
        //     return ResponseEntity.status(401).body("로그인된 사용자가 없습니다.");
        // }

        // 2) 필수 데이터 추출
        String title = (String) request.get("title");
        String genre = (String) request.get("genre");
        Object pagesObj = request.get("pages");

        @SuppressWarnings("unchecked")
        Map<String, String> selectedImages = (Map<String, String>) request.get("selectedImages");

        // storyId가 전달되었는지 확인
        Long storyId = null;
        if (request.containsKey("storyId")) {
            Object idObj = request.get("storyId");
            if (idObj instanceof Integer) {
                storyId = ((Integer) idObj).longValue();
            } else if (idObj instanceof Long) {
                storyId = (Long) idObj;
            }
        }

        if (title == null || genre == null || pagesObj == null || selectedImages == null) {
            return ResponseEntity.badRequest().body("필수 항목이 누락되었습니다.");
        }

        // 3) pages를 JSON 문자열로 변환
        String textJsonStr;
        try {
            textJsonStr = mapper.writeValueAsString(Map.of("pages", pagesObj));
        } catch (Exception e) {
            return ResponseEntity.status(500).body("pages 변환 실패");
        }

        // 4) selectedImages를 JSON 문자열로 변환
        String selectedJsonStr;
        try {
            selectedJsonStr = mapper.writeValueAsString(selectedImages);
        } catch (Exception e) {
            return ResponseEntity.status(500).body("selectedImages 변환 실패");
        }

        Story story;

        // 5) storyId가 있다면 기존 엔티티 수정, 없으면 새로 생성
        if (storyId != null) {
            Optional<Story> optionalStory = storyRepository.findById(storyId);
            if (optionalStory.isPresent()) {
                story = optionalStory.get();
                // 로그인한 사용자만 자신의 글을 수정할 수 있게 제한 (선택 사항)
                // if (!story.getAuthor().getUserId().equals(user.getUserId())) {
                //     return ResponseEntity.status(403).body("해당 스토리에 대한 권한이 없습니다.");
                // }

                story.setTitle(title);
                story.setGenre(genre);
                story.setTextJson(textJsonStr);
                story.setSelectedJson(selectedJsonStr);
                story.setIsDraft(true);  // draft 상태로 저장
                story.setIsShared(false);
            } else {
                // 존재하지 않는 ID로 요청한 경우 새로 생성
                story = Story.builder()
                        // .author(user)
                        .title(title)
                        .genre(genre)
                        .textJson(textJsonStr)
                        .selectedJson(selectedJsonStr)
                        .isDraft(true)
                        .isShared(false)
                        .build();
            }
        } else {
            // 신규 생성
            story = Story.builder()
                    // .author(user)
                    .title(title)
                    .genre(genre)
                    .textJson(textJsonStr)
                    .selectedJson(selectedJsonStr)
                    .isDraft(true)
                    .isShared(false)
                    .build();
        }

        // 저장
        storyRepository.save(story);

        return ResponseEntity.ok(Map.of("message", "스토리 저장 완료", "id", story.getStoryId()));
    }

    // 이야기 공유 상태 토글 API
    @PatchMapping("/{storyId}/toggle-share")
    public ResponseEntity<?> toggleShareStatus(
            @PathVariable Long storyId,
            HttpSession session
    ) {
        User user = (User) session.getAttribute("user");
        if (user == null) {
            return ResponseEntity.status(401).body("로그인이 필요합니다.");
        }

        Story story = storyRepository.findById(storyId).orElse(null);
        if (story == null || !story.getAuthor().getUserId().equals(user.getUserId())) {
            return ResponseEntity.status(403).body("수정 권한이 없습니다.");
        }

        // 현재 값의 반대로 설정
        story.setIsShared(!story.getIsShared());
        storyRepository.save(story);

        return ResponseEntity.ok(Map.of("message", "공유 상태 변경 완료", "isShared", story.getIsShared()));
    }

}
