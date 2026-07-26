package com.example.demo.controller.story;

import java.util.Iterator;
import java.util.List;

import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.example.demo.dto.RecentViewDTO;
import com.example.demo.dto.StoryDTO;
import com.example.demo.model.Story;
import com.example.demo.model.User;
import com.example.demo.service.*;
import com.example.demo.repository.StoryRepository;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;

import jakarta.servlet.http.HttpSession;

/*
 * 스토리 조회 및 관리 기능
 * 제작자 : 박경환
 * 제작일 : 2025-10-17 22:10
 * 수정일 : (최초 작성)
 * 설명 : 클라이언트에서 세션 유효성을 확인 및 연장하기 위한 API 제공
 * 엔드포인트 : /api/stories/shared, /api/stories/genre/{genre},
 * /api/stories/latest, /api/stories/{id}, /api/stories/mine 
*/

@RestController
@RequestMapping("/api/story/")
public class StoryController {

    @Autowired
    private StoryRepository storyRepository;

    @Autowired
    private UserStoryViewService userStoryViewService;

    // 공유된 이야기 목록 조회 기능
    // /api/story/show 형식으로 최신순, 장르별 정렬
    // 통합 예정(공유된 이야기 목록은 사실상 필요 없음 BL에서 shared된 목록 위주로 탐색을 하여 
    // 이후 로직으로 처리가 가능)
    @GetMapping("/shared")
    public List<StoryDTO> getSharedStories() {
        List<Story> stories = storyRepository.findByIsSharedTrue();
        return toDtoList(stories);
    }

    // 장르별 공유된 이야기 목록 조회 기능
    @GetMapping("/genre/{genre}")
    public List<StoryDTO> getStoriesByGenre(@PathVariable String genre) {
        List<Story> stories = storyRepository.findByGenreAndIsSharedTrue(genre);
        return toDtoList(stories);
    }

    // 최신순 공유된 이야기 목록 조회 기능
    @GetMapping("/latest")
    public List<StoryDTO> getLatestStories() {
        List<Story> stories = storyRepository.findByIsSharedTrueOrderByCreatedAtDesc();
        return toDtoList(stories);
    }

    // 세션 기반 사용자 이야기 조회
    @GetMapping("/mine")
    public ResponseEntity<?> getMyStories(HttpSession session) {
        User user = (User) session.getAttribute("user");
        if (user == null) {
            return ResponseEntity.status(401).body("로그인이 필요합니다.");
        }

        List<Story> stories = storyRepository.findByAuthor_UserId(user.getUserId());
        return ResponseEntity.ok(toDtoList(stories));
    }

    // 필수 모듈(포함)
    // 작가 이름 추출
    private String getAuthorName(User user) {
        return user.getNickname() != null ? user.getNickname() : user.getName();
    }

    // Story 리스트를 DTO 리스트로 변환
    private List<StoryDTO> toDtoList(List<Story> stories) {
        return stories.stream().map(story -> new StoryDTO(
                story.getStoryId(),
                story.getTitle(),
                extractThumbnailFromJson(story.getSelectedJson()),
                getAuthorName(story.getAuthor()),
                story.getGenre(),
                0,  // 좋아요 수는 추후 구현
                story.getIsShared()  // 🔹 공유 상태 추가
        )).collect(Collectors.toList());
    }

        private String extractThumbnailFromJson(String selected_json) {
        try {
            ObjectMapper mapper = new ObjectMapper();
            JsonNode root = mapper.readTree(selected_json);
            // 첫 번째 키(예: "1")의 값을 가져오기
            Iterator<String> fieldNames = root.fieldNames();
            if (fieldNames.hasNext()) {
                String firstKey = fieldNames.next();
                return root.path(firstKey).asText();
            }
            return null;
        } catch (Exception e) {
            return null;
        }
    }

    @GetMapping("/genres")
    public List<String> getGenresBySharedCount() {
        List<Object[]> rows = storyRepository.findGenreWithSharedStoryCount();
        return rows.stream()
                .map(row -> (String) row[0])
                .collect(Collectors.toList());
    }

    // 최근 본 작품 목록 조회
    @Deprecated
    @GetMapping("/recent/legacy")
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
    
}
