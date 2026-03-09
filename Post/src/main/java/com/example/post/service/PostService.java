package com.example.post.service;

import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import com.example.post.helper.exception.ResourceNotFoundException;
import com.example.post.model.Post;
import com.example.post.model.Tag;
import com.example.post.model.User;
import com.example.post.model.dto.PostRequestDTO;
import com.example.post.model.dto.PostResponseDTO;
import com.example.post.repository.PostRepository;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class PostService {
    private final PostRepository postRepository;

    public Post convertDTOtoPost(PostRequestDTO dto) {
        Post p = new Post();
        p.setTitle(dto.getTitle());
        p.setContent(dto.getContent());

        List<Tag> tags = dto.getTags().stream().map(inputTag -> {
            return new Tag(inputTag.getId(), inputTag.getName(), null);
                }).collect(Collectors.toList());
        p.setTags(tags);

        User u = new User();
        u.setId(dto.getUser().getId());
        p.setUser(u);
        return p;
    }

    public PostResponseDTO convertPostToDTO(Post post) {
        PostResponseDTO dto = new PostResponseDTO();
        dto.setId(post.getId());
        dto.setTitle(post.getTitle());
        dto.setContent(post.getContent());

        List<PostResponseDTO.OutputTag> tags = post.getTags().stream().map(tag -> {
            return new PostResponseDTO.OutputTag(tag.getId(), tag.getName());
                }).collect(Collectors.toList());
        dto.setTags(tags);

        return dto;
    }

    public PostResponseDTO createPost(PostRequestDTO postRequestDTO) {
        Post post = this.convertDTOtoPost(postRequestDTO);
        Post postInDB = this.postRepository.save(post);
        return this.convertPostToDTO(postInDB);
    }

    public Page<PostResponseDTO> fetchPosts(Pageable pageable) {

        return this.postRepository.findAll(pageable).map(post -> this.convertPostToDTO(post));
    }

    public PostResponseDTO updatePostById(Long id, PostRequestDTO postDTO) {
        Post post = this.postRepository.findById(id).orElseThrow(() -> new ResourceNotFoundException("Post không tồn tại"));

        post.setTitle(postDTO.getTitle());
        post.setContent(postDTO.getContent());
        if(postDTO.getTags().size() > 0) {
            List<Tag> tags = postDTO.getTags().stream().map(inputTag -> {
                return new Tag(inputTag.getId(), inputTag.getName(), null);
            }).collect(Collectors.toList());
            post.setTags(tags);
        }
        this.postRepository.save(post);
        return this.convertPostToDTO(post);
    }

    public PostResponseDTO fetchPostById(Long id) {
        Post post = this.postRepository.findById(id).orElseThrow(() -> new ResourceNotFoundException("Post không tồn tại"));
        return this.convertPostToDTO(post);
    }

    public void deletePostById(Long id) {
        this.postRepository.deleteById(id);
    }
}
