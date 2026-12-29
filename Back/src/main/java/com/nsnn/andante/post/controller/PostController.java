package com.nsnn.andante.post.controller;

import com.nsnn.andante.post.dto.*;
import com.nsnn.andante.post.service.CommentService;
import com.nsnn.andante.post.service.PostDetailService;
import com.nsnn.andante.post.service.LikeService;
import com.nsnn.andante.post.service.PostService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.constraints.Min;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

@Validated
@RestController
@RequiredArgsConstructor
@RequestMapping("/api/posts")
public class PostController {

    private final PostService postService;
    private final PostDetailService postDetailService;
    private final LikeService likeService;
    private final CommentService commentService;

    @PostMapping
    public ResponseEntity<PostCreateResponseDTO> createPost(HttpServletRequest request,
                                                            @RequestBody PostCreateRequestDTO postCreateRequestDTO) {
        Long userId = (Long) request.getAttribute("userId");
        PostCreateResponseDTO postCreateResponseDTO = postService.createPost(userId, postCreateRequestDTO);
        return ResponseEntity.ok(postCreateResponseDTO);
    }

    @PatchMapping("/{postId}")
    public ResponseEntity<Void> updatePost(HttpServletRequest request,
                                           @PathVariable @Min(1) Long postId,
                                           @RequestBody PostUpdateRequestDTO postUpdateRequestDTO) {
        Long userId = (Long) request.getAttribute("userId");
        postService.updatePost(postId, userId, postUpdateRequestDTO);
        return ResponseEntity.ok().build();
    }

    @DeleteMapping("/{postId}")
    public ResponseEntity<Void> deletePost(HttpServletRequest request,
                                           @PathVariable @Min(1) Long postId) {
        Long userId = (Long) request.getAttribute("userId");
        postService.deletePost(postId, userId);
        return ResponseEntity.ok().build();
    }

    @GetMapping("/{postId}")
    public ResponseEntity<PostDetailResponseDTO> getPostDetail(HttpServletRequest request,
                                                               @PathVariable @Min(1) Long postId) {
        Long userId = (Long) request.getAttribute("userId");
        PostDetailResponseDTO postDetailResponseDTO = postDetailService.getPostDetail(postId, userId);
        return ResponseEntity.ok(postDetailResponseDTO);
    }

    @PostMapping("/{postId}/likes")
    public ResponseEntity<PostLikeResponseDTO> likePost(HttpServletRequest request,
                                                        @PathVariable @Min(1) Long postId) {
        Long userId = (Long) request.getAttribute("userId");
        PostLikeResponseDTO response = likeService.likePost(userId, postId);
        return ResponseEntity.ok(response);
    }

    @PostMapping("/{postId}/comments")
    public ResponseEntity<CommentResponseDTO> createComment(HttpServletRequest request,
                                                            @PathVariable @Min(1) Long postId,
                                                            @RequestBody CommentCreateRequestDTO requestDTO) {
        Long userId = (Long) request.getAttribute("userId");
        CommentResponseDTO createdComment = commentService.createComment(postId, userId, requestDTO);
        return ResponseEntity.ok(createdComment);
    }

    @DeleteMapping("/{postId}/comments/{commentId}")
    public ResponseEntity<Void> deleteComment(
            @PathVariable @Min(1) Long commentId,
            HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        commentService.deleteComment(commentId, userId);
        return ResponseEntity.ok().build();
    }

    @GetMapping("/{postId}/comments")
    public ResponseEntity<CommentDetailDTO> getAllComments(HttpServletRequest request,
                                                               @PathVariable @Min(1) Long postId) {
        Long userId = (Long) request.getAttribute("userId");
        CommentDetailDTO commentDetailResponseDTO = commentService.getAllComments(postId, userId);
        return ResponseEntity.ok(commentDetailResponseDTO);
    }

    @PostMapping("/{postId}/comments/{commentId}/likes")
    public ResponseEntity<CommentLikeResponseDTO> likeComment(HttpServletRequest request,
                                                        @PathVariable @Min(1) Long commentId) {
        Long userId = (Long) request.getAttribute("userId");
        CommentLikeResponseDTO response = likeService.likeComment(userId, commentId);
        return ResponseEntity.ok(response);
    }
}
