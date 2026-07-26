package com.example.demo.dto;
import java.time.LocalDateTime;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class RecentViewDTO {
    private Long storyId;
    private String title;
    private String genre;
    private LocalDateTime viewedAt;
}