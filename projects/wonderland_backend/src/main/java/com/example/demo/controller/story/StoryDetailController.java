package com.example.demo.controller.story;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.example.demo.dto.StoryDTO;
import com.example.demo.model.Story;
import com.example.demo.model.User;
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
@RequestMapping("/api/story/view")
public class StoryDetailController {

    @Autowired
    private StoryRepository storyRepository;

    // 스토리 정보(제목+내용) 로드 기능
    @GetMapping("/{id}")
    public ResponseEntity<Map<String, Object>> getStoryById(@PathVariable Long id) {
        Optional<Story> optional = storyRepository.findById(id);
        if (optional.isEmpty()) return ResponseEntity.notFound().build();

        Story story = optional.get();
        ObjectMapper mapper = new ObjectMapper();

        try {
            JsonNode textRoot = mapper.readTree(story.getTextJson());
            JsonNode selectedRoot = mapper.readTree(story.getSelectedJson());

            JsonNode pagesNode = textRoot.path("pages");
            List<Map<String, String>> pages = new ArrayList<>();

            for (int i = 0; i < pagesNode.size(); i++) {
                String text = pagesNode.get(i).asText().trim();

                // 빈 텍스트는 건너뛰기
                if (text.isBlank()) continue;

                String imageUrl = selectedRoot.path(String.valueOf(i + 1)).asText();
                Map<String, String> page = new HashMap<>();
                page.put("text", text);
                page.put("image_url", imageUrl);
                pages.add(page);
            }

            Map<String, Object> result = new HashMap<>();
            result.put("title", story.getTitle());
            result.put("pages", pages);
            result.put("selected_json", selectedRoot);  // 표지 이미지용
            result.put("genre", story.getGenre());

            return ResponseEntity.ok(result);
        } catch (Exception e) {
            return ResponseEntity.status(500).body(Map.of("error", "JSON 파싱 실패"));
        }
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

    // Story 리스트를 DTO 리스트로 변환하는 기능
    private List<StoryDTO> toDtoList(List<Story> stories) {
        return stories.stream().map(story -> new StoryDTO(
                story.getStoryId(),
                story.getTitle(),
                extractThumbnailFromJson(story.getSelectedJson()),
                getAuthorName(story.getAuthor()),
                story.getGenre(),
                0,  // 좋아요 수는 추후 구현
                story.getIsShared()  // 공유 상태 추가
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

    // 작가 이름 추출
    private String getAuthorName(User user) {
        return user.getNickname() != null ? user.getNickname() : user.getName();
    }
    
}
