package com.example.demo.controller.management;

import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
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
public class StoryManageController {

    @Autowired
    private StoryRepository storyRepository;

    // 스토리 공유/비공유 전환 기능
    @PatchMapping("/{id}/toggle-share")
    public ResponseEntity<?> toggleShare(
            @PathVariable Long storyId,
            @RequestBody Map<String, Boolean> body,
            HttpSession session) {

        User user = (User) session.getAttribute("user");
        if (user == null) {
            return ResponseEntity.status(401).body("로그인된 사용자가 없습니다.");
        }

        Boolean toShare = body.get("isShared");
        if (toShare == null) {
            return ResponseEntity.badRequest().body("isShared 값을 보내주세요.");
        }

        Story story = storyRepository.findById(storyId).orElse(null);
        if (story == null || !story.getAuthor().getUserId().equals(user.getUserId())) {
            return ResponseEntity.status(403).body("스토리를 찾을 수 없거나 권한이 없습니다.");
        }

        story.setIsShared(toShare);
        storyRepository.save(story);

        return ResponseEntity.ok(Map.of("isShared", story.getIsShared()));
    }

    // 이야기 수정
    @PutMapping("/{id}")
    public ResponseEntity<String> updateStory(@PathVariable Long id, @RequestBody Map<String, String> body) {
        Optional<Story> optional = storyRepository.findById(id);
        if (optional.isEmpty()) return ResponseEntity.notFound().build();

        Story story = optional.get();
        story.setTitle(body.getOrDefault("title", story.getTitle()));
        story.setGenre(body.getOrDefault("genre", story.getGenre()));
        storyRepository.save(story);

        return ResponseEntity.ok("수정 완료");
    }

    // 이야기 삭제
    @DeleteMapping("/{id}")
    public ResponseEntity<String> deleteStory(@PathVariable Long id) {
        if (!storyRepository.existsById(id)) return ResponseEntity.notFound().build();
        storyRepository.deleteById(id);
        return ResponseEntity.ok("삭제 완료");
    }

    // 공통: Story 리스트를 DTO 리스트로 변환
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

    // 작가 이름 추출(-> Story 리스트를 DTO 리스트로 변환 기능 호환)
    private String getAuthorName(User user) {
        return user.getNickname() != null ? user.getNickname() : user.getName();
    }
    
}
