package com.example.demo.controller.management;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import com.example.demo.model.Image;
import com.example.demo.model.Story;
import com.example.demo.model.User;
import com.example.demo.repository.ImageRepository;
import com.example.demo.repository.StoryRepository;
import com.example.demo.service.OciStorageService;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;

import jakarta.servlet.http.HttpSession;
import lombok.RequiredArgsConstructor;


/*
 * 이미지 관리 컨트롤러(스토리 기능 분리)
 * 제작자 : 박경환
 * 수정일 : 2026-03-13 13:39
 * 설명 : 스토리 내부의 이미지 관련 기능을 처리하는 로직, 스토리 내부의 이미지의 업로드를 담당한다.
 * 기능 : 이미지 저장(업로드), 썸네일 생성(예정)
 * 엔드포인트 : /api/story/image/upload, /api/story/{id}/thubnail
 * TODO : 전면 재설계 필요함
*/


@RestController
@RequestMapping("/api/story/image")
@RequiredArgsConstructor
public class ImageManageController {

    private final StoryRepository storyRepository;
    private final ImageRepository imageRepository;
    private final OciStorageService ociStorageService; // ✅ OCI 서비스 주입

    /**
     * 이미지 업로드 후 DB에 저장
     */
    @PostMapping("/upload")
    public ResponseEntity<?> uploadImage(
            @RequestParam("storyId") Long storyId,
            @RequestParam("pageNumber") Integer pageNumber,
            @RequestParam("file") MultipartFile file,
            HttpSession session) {

        User user = (User) session.getAttribute("user");
        if (user == null) {
            return ResponseEntity.status(401).body("로그인된 사용자가 없습니다.");
        }

        Story story = storyRepository.findById(storyId).orElse(null);
        if (story == null || !story.getAuthor().getUserId().equals(user.getUserId())) {
            return ResponseEntity.status(403).body("스토리를 찾을 수 없거나 권한이 없습니다.");
        }

        try {
            // OCI에 업로드
            String objectName = "gen_" + storyId + "_page_" + pageNumber + "_" + file.getOriginalFilename();
            String url = ociStorageService.upload(objectName, file.getInputStream(), file.getSize());

            // DB 저장
            Image img = Image.builder()
                    .user(user)
                    .story(story)
                    .pageNumber(pageNumber)
                    .imageUrl(url)
                    .createdAt(LocalDateTime.now())
                    .build();
            imageRepository.save(img);

            return ResponseEntity.ok(Map.of("url", url));
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.status(500).body("이미지 업로드 실패");
        }
    }

    /**
     * 기존 방식: 여러 URL을 한 번에 저장 (필요 시 유지)
     */
    @PostMapping("/save")
    public ResponseEntity<?> savePageImages(
            @RequestBody Map<String, Object> request,
            HttpSession session) {

        User user = (User) session.getAttribute("user");
        if (user == null) {
            return ResponseEntity.status(401).body("로그인된 사용자가 없습니다.");
        }

        try {
            Long storyId = Long.valueOf(request.get("storyId").toString());
            Integer pageNumber = Integer.valueOf(request.get("pageNumber").toString());
            ObjectMapper mapper = new ObjectMapper();
            List<String> imageUrls = mapper.convertValue(request.get("imageUrls"), new TypeReference<List<String>>() {});

            if (storyId == null || pageNumber == null || imageUrls == null || imageUrls.size() != 5) {
                return ResponseEntity.badRequest().body("필수 데이터가 부족하거나 잘못되었습니다.");
            }

            Story story = storyRepository.findById(storyId).orElse(null);
            if (story == null || !story.getAuthor().getUserId().equals(user.getUserId())) {
                return ResponseEntity.status(403).body("스토리를 찾을 수 없거나 권한이 없습니다.");
            }

            for (String url : imageUrls) {
                Image img = Image.builder()
                        .user(user)
                        .story(story)
                        .pageNumber(pageNumber)
                        .imageUrl(url)
                        .createdAt(LocalDateTime.now())
                        .build();
                imageRepository.save(img);
            }

            return ResponseEntity.ok("이미지 저장 완료");
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.status(500).body("서버 에러");
        }
    }

    /**
     * 페이지 이미지 조회
     */
    @GetMapping("/list")
    public ResponseEntity<?> getPageImages(
            @RequestParam Long storyId,
            @RequestParam Integer pageNumber,
            HttpSession session) {

        User user = (User) session.getAttribute("user");
        if (user == null) {
            return ResponseEntity.status(401).body("로그인된 사용자가 없습니다.");
        }

        Story story = storyRepository.findById(storyId).orElse(null);
        if (story == null) {
            return ResponseEntity.status(404).body("스토리를 찾을 수 없습니다.");
        }

        boolean isOwner = story.getAuthor().getUserId().equals(user.getUserId());
        boolean isShared = Boolean.TRUE.equals(story.getIsShared());

        if (!isOwner && !isShared) {
            return ResponseEntity.status(403).body("스토리에 접근할 수 없습니다.");
        }

        List<Image> images = imageRepository.findByStory_StoryIdAndPageNumber(storyId, pageNumber);

        List<String> imageUrls = images.stream()
                .map(Image::getImageUrl)
                .toList();

        return ResponseEntity.ok(imageUrls);
    }
}
