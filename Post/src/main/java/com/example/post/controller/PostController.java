package com.example.post.controller;

import com.example.post.helper.PageResponse;
import jakarta.validation.Valid;
import lombok.AllArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import com.example.post.helper.ApiResponse;
import com.example.post.model.dto.PostRequestDTO;
import com.example.post.model.dto.PostResponseDTO;
import com.example.post.service.PostService;

import java.util.List;

@RestController
@AllArgsConstructor
public class PostController {
    private final PostService postService;

    @PostMapping("/posts")
    public ResponseEntity<ApiResponse<PostResponseDTO>> creatPost(@Valid @RequestBody PostRequestDTO inputPost) {
        PostResponseDTO post = this.postService.createPost(inputPost);
        return ApiResponse.created(post);
    }

    @GetMapping("/posts")
    public ResponseEntity<?> getPosts(
            Pageable pageable) {

        Page<PostResponseDTO> posts = this.postService.fetchPosts(pageable);
        return ApiResponse.success(PageResponse.from(posts));
    }

    @GetMapping("/posts/{id}")
    public ResponseEntity<ApiResponse<PostResponseDTO>> getPostById(@PathVariable Long id) {
        PostResponseDTO post = this.postService.fetchPostById(id);
        return ApiResponse.success(post);
    }

    @PutMapping("/posts/{id}")
    public ResponseEntity<ApiResponse<PostResponseDTO>> putPost(@PathVariable Long id, @Valid @RequestBody PostRequestDTO inputPost) {
        PostResponseDTO post = this.postService.updatePostById(id, inputPost);
        return ApiResponse.success(post);
    }

    @DeleteMapping("/posts/{id}")
    public ResponseEntity<ApiResponse<String>> deletePost(@PathVariable Long id) {
        this.postService.deletePostById(id);
        return ApiResponse.success("delete post successfully");
    }
}
