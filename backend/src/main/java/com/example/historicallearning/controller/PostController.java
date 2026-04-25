package com.example.historicallearning.controller;

import com.example.historicallearning.model.Post;
import com.example.historicallearning.service.PostService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/posts")
public class PostController {
    @Autowired
    private PostService postService;

    // 创建帖子
    @PostMapping
    public Post createPost(@RequestBody Post post) {
        return postService.createPost(post);
    }

    // 获取帖子列表
    @GetMapping
    public List<Post> getPosts() {
        return postService.getAllPosts();
    }

    // 获取帖子详情
    @GetMapping("/{id}")
    public Post getPost(@PathVariable Long id) {
        // 增加浏览量
        postService.incrementViewCount(id);
        return postService.getPostById(id);
    }

    // 更新帖子
    @PutMapping("/{id}")
    public Post updatePost(@PathVariable Long id, @RequestBody Post post) {
        return postService.updatePost(id, post);
    }

    // 删除帖子
    @DeleteMapping("/{id}")
    public void deletePost(@PathVariable Long id) {
        postService.deletePost(id);
    }

    // 按分类获取帖子
    @GetMapping("/category/{category}")
    public List<Post> getPostsByCategory(@PathVariable String category) {
        return postService.getPostsByCategory(category);
    }

    // 按作者ID获取帖子
    @GetMapping("/author/{authorId}")
    public List<Post> getPostsByAuthorId(@PathVariable Long authorId) {
        return postService.getPostsByAuthorId(authorId);
    }

    // 搜索帖子
    @GetMapping("/search")
    public List<Post> searchPosts(@RequestParam String keyword) {
        return postService.searchPosts(keyword);
    }

    // 获取热门帖子（按浏览量）
    @GetMapping("/hot/view")
    public List<Post> getHotPostsByViewCount() {
        return postService.getHotPostsByViewCount();
    }

    // 获取热门帖子（按评论数）
    @GetMapping("/hot/comment")
    public List<Post> getHotPostsByCommentCount() {
        return postService.getHotPostsByCommentCount();
    }

    // 获取热门帖子（按点赞数）
    @GetMapping("/hot/like")
    public List<Post> getHotPostsByLikeCount() {
        return postService.getHotPostsByLikeCount();
    }
}