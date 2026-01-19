package mk.dmt.msg.controller;

import jakarta.validation.Valid;
import mk.dmt.msg.dto.CreatePostRequest;
import mk.dmt.msg.dto.PostResponse;
import mk.dmt.msg.dto.UpdatePostRequest;
import mk.dmt.msg.security.UserPrincipal;
import mk.dmt.msg.service.PostService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.concurrent.ExecutionException;

@RestController
@RequestMapping("/api/posts")
public class PostController {

    private final PostService postService;

    public PostController(PostService postService) {
        this.postService = postService;
    }

    @GetMapping
    public ResponseEntity<List<PostResponse>> getAllPosts() throws ExecutionException, InterruptedException {
        List<PostResponse> posts = postService.getAllPosts();
        return ResponseEntity.ok(posts);
    }

    @GetMapping("/{id}")
    public ResponseEntity<PostResponse> getPostById(@PathVariable String id) throws ExecutionException, InterruptedException {
        PostResponse post = postService.getPostById(id);
        return ResponseEntity.ok(post);
    }

    @GetMapping("/author/{authorId}")
    public ResponseEntity<List<PostResponse>> getPostsByAuthor(@PathVariable String authorId)
            throws ExecutionException, InterruptedException {
        List<PostResponse> posts = postService.getPostsByAuthor(authorId);
        return ResponseEntity.ok(posts);
    }

    @GetMapping("/my-posts")
    public ResponseEntity<List<PostResponse>> getMyPosts(@AuthenticationPrincipal UserPrincipal currentUser)
            throws ExecutionException, InterruptedException {
        List<PostResponse> posts = postService.getPostsByAuthor(String.valueOf(currentUser.getId()));
        return ResponseEntity.ok(posts);
    }

    @PostMapping
    public ResponseEntity<PostResponse> createPost(
            @Valid @RequestBody CreatePostRequest request,
            @AuthenticationPrincipal UserPrincipal currentUser) throws Exception {
        PostResponse post = postService.createPost(request, currentUser.getId());
        return new ResponseEntity<>(post, HttpStatus.CREATED);
    }

    @PutMapping("/{id}")
    public ResponseEntity<PostResponse> updatePost(
            @PathVariable String id,
            @Valid @RequestBody UpdatePostRequest request,
            @AuthenticationPrincipal UserPrincipal currentUser) throws ExecutionException, InterruptedException {
        PostResponse post = postService.updatePost(id, request, String.valueOf(currentUser.getId()));
        return ResponseEntity.ok(post);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deletePost(
            @PathVariable String id,
            @AuthenticationPrincipal UserPrincipal currentUser) throws ExecutionException, InterruptedException {
        postService.deletePost(id, String.valueOf(currentUser.getId()));
        return ResponseEntity.noContent().build();
    }
}
