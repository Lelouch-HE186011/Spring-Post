package com.example.post.controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import com.example.post.helper.ApiResponse;
import com.example.post.model.Tag;
import com.example.post.service.TagService;

import java.util.List;

@RestController
@RequiredArgsConstructor
public class TagController {
    private final TagService tagService;

    @PostMapping("/tags")
    public ResponseEntity<ApiResponse<Tag>> createtag(@Valid @RequestBody Tag inputTag) {
        Tag tagInDB = this.tagService.createTag(inputTag);
        return ApiResponse.created(tagInDB);
    }

    @GetMapping("/tags")
    public ResponseEntity<ApiResponse<List<Tag>>> getAllTags() {
        List<Tag> tags = this.tagService.fetchTags();
        return ApiResponse.success(tags);
    }

    @GetMapping("/tags/{id}")
    public ResponseEntity<ApiResponse<Tag>> getTagById(@PathVariable Long id) {
        Tag tag = this.tagService.findTagById(id);
        return ApiResponse.success(tag);
    }

    @PutMapping("/tags/{id}")
    public ResponseEntity<ApiResponse<String>> updateTagById(@PathVariable Long id, @RequestBody Tag updateTag) {
        updateTag.setId(id);
        this.tagService.updateTag(updateTag);
        return ApiResponse.success("update tag successfully");
    }

    @DeleteMapping("/tags/{id}")
    public ResponseEntity<ApiResponse<String>> updatetagById(@PathVariable Long id) {
        this.tagService.deleteTagById(id);
        return ApiResponse.success("delete tag successfully");
    }
}
