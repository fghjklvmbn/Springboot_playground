package com.example.demo.service;

import java.time.LocalDateTime;
import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.example.demo.model.Story;
import com.example.demo.model.User;
import com.example.demo.model.UserStoryView;
import com.example.demo.repository.StoryRepository;
import com.example.demo.repository.UserRepository;
import com.example.demo.repository.UserStoryViewRepository;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class UserStoryViewService {

    private final UserRepository userRepository;
    private final StoryRepository storyRepository;
    private final UserStoryViewRepository userStoryViewRepository;

    /** ✅ 사용자가 작품을 볼 때 호출 (기록 또는 갱신) */
    @Transactional
    public void recordView(Long userId, Long storyId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new IllegalArgumentException("유저를 찾을 수 없습니다."));
        Story story = storyRepository.findById(storyId)
                .orElseThrow(() -> new IllegalArgumentException("스토리를 찾을 수 없습니다."));

        // 이미 본 기록이 있으면 update, 없으면 insert
        UserStoryView existing = userStoryViewRepository
                .findByUserAndStory(user, story)
                .orElse(null);

        if (existing != null) {
            existing.setViewedAt(LocalDateTime.now());
            userStoryViewRepository.save(existing);
        } else {
            userStoryViewRepository.save(
                UserStoryView.builder()
                    .user(user)
                    .story(story)
                    .viewedAt(LocalDateTime.now())
                    .build()
            );
        }
    }

    /** ✅ 최근 본 작품 목록 조회 */
    @Transactional(readOnly = true)
    public List<UserStoryView> getRecentViews(User user) {
        if (user == null) {
            throw new IllegalArgumentException("유저 정보가 없습니다.");
        }
        return userStoryViewRepository.findRecentByUser(user);
    }
}