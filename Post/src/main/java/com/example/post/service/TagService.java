package com.example.post.service;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import com.example.post.helper.exception.ResourceAlreadyExistsException;
import com.example.post.helper.exception.ResourceNotFoundException;
import com.example.post.model.Post;
import com.example.post.model.Tag;
import com.example.post.repository.PostRepository;
import com.example.post.repository.TagRepository;

import java.util.List;

@Service
@RequiredArgsConstructor
public class TagService {
    private final TagRepository tagRepository;
    private final PostRepository postRepository;

    public List<Tag> fetchTags() {
        List<Tag> userTag = this.tagRepository.findAll();
        return userTag;
    }

    public Tag createTag(Tag tag) {
        // save user to database
        // orm
        if(this.tagRepository.existsByName(tag.getName())) {
            throw new ResourceAlreadyExistsException("Tag already exists with name: " + tag.getName());
        }
        return this.tagRepository.save(tag);
    }

    public Tag findTagById(Long id) {
        return this.tagRepository.findById(id).orElseThrow(() -> new ResourceNotFoundException("Tag not found with id: " + id));
    }

    public Tag updateTag(Tag tag) {
        Tag currentTagInDB = this.findTagById(tag.getId());
        if (currentTagInDB != null) {
            if(this.tagRepository.existsByName(tag.getName()) && !currentTagInDB.getName().equals(tag.getName())) {
                throw new ResourceAlreadyExistsException("Tag already exists with name: " + tag.getName());
            }
            currentTagInDB.setName(tag.getName());
            return this.tagRepository.save(currentTagInDB);
        }
        return null;
    }

    public void deleteTagById(Long id) {
        Tag tagToDelete = this.tagRepository.findById(id).orElseThrow(() -> new ResourceNotFoundException("Tag not found with id: " + id));

        List<Post> postsToUpdate = this.postRepository.findByTagsContains(tagToDelete);
        for (Post post : postsToUpdate) {
            post.getTags().remove(tagToDelete);

            //update post -> update post_tag
            this.postRepository.save(post);
        }

        this.tagRepository.deleteById(id);
    }
}
