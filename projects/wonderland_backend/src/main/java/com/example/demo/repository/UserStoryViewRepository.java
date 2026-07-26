package com.example.demo.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import com.example.demo.model.Story;
import com.example.demo.model.User;
import com.example.demo.model.UserStoryView;

/* 
 * 각 사용자별 스토리 뷰 인터페이스 정의
 * 제작자 : 박경환
 * 제작일 : 2026-03-12 19:46
 * 수정일 : (최초 작성)
 * 설명 : 이 코드는 UserStoryView의 서비스를 위해 데이터베이스에서 정보를 꺼내오거나 정보를 수집 하도록 기능한다.
 * 엔드포인트 : N/A
 * TODO : N/A
*/

public interface UserStoryViewRepository extends JpaRepository<UserStoryView, Long> {

    // 특정 유저의 최근 본 작품 10개 (최신순)
    @Query("SELECT v FROM UserStoryView v WHERE v.user = :user ORDER BY v.viewedAt DESC")
    List<UserStoryView> findRecentByUser(User user);

    // 유저와 스토리 기준으로 조회
    Optional<UserStoryView> findByUserAndStory(User user, Story story);
}