package com.forum.config;

import com.forum.entity.Post;
import com.forum.repository.PostRepository;
import com.forum.service.PostService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * 定时任务：周期性地刷新帖子的热度分数
 * 每 5 分钟执行一次
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class HotScoreScheduler {

    private final PostRepository postRepository;
    private final PostService postService;

    @Scheduled(fixedRate = 5 * 60 * 1000)
    @Transactional
    public void refreshHotScores() {
        List<Post> published = postRepository.findByStatusOrderByCreatedAtDesc(1,
                org.springframework.data.domain.PageRequest.of(0, 1000)).getContent();
        int count = 0;
        for (Post post : published) {
            double newScore = postService.calcHotScore(post);
            if (Math.abs(newScore - post.getHotScore()) > 0.001) {
                postRepository.updateHotScore(post.getId(), newScore);
                count++;
            }
        }
        log.debug("Hot score refresh done, updated={}/{}", count, published.size());
    }
}
