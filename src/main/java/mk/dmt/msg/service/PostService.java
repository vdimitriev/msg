package mk.dmt.msg.service;

import mk.dmt.msg.dto.AuthorResponse;
import mk.dmt.msg.dto.CreatePostRequest;
import mk.dmt.msg.dto.PostResponse;
import mk.dmt.msg.dto.UpdatePostRequest;
import mk.dmt.msg.entity.Post;
import mk.dmt.msg.entity.User;
import mk.dmt.msg.exception.ResourceNotFoundException;
import mk.dmt.msg.exception.UnauthorizedException;
import mk.dmt.msg.repository.PostRepository;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.concurrent.ExecutionException;
import java.util.stream.Collectors;

@Service
public class PostService {

    private final PostRepository postRepository;
    private final UserService userService;
    private final PubSubService pubSubService;

    public PostService(PostRepository postRepository, UserService userService, PubSubService pubSubService) {
        this.postRepository = postRepository;
        this.userService = userService;
        this.pubSubService = pubSubService;
    }

    public List<PostResponse> getAllPosts() throws ExecutionException, InterruptedException {
        return postRepository.findAllByOrderByCreatedAtDesc().stream()
                .map(this::mapToPostResponse)
                .collect(Collectors.toList());
    }

    public PostResponse getPostById(String id) throws ExecutionException, InterruptedException {
        Post post = postRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Post not found with id: " + id));
        return mapToPostResponse(post);
    }

    public List<PostResponse> getPostsByAuthor(String authorId) throws ExecutionException, InterruptedException {
        return postRepository.findByAuthorIdOrderByCreatedAtDesc(authorId).stream()
                .map(this::mapToPostResponse)
                .collect(Collectors.toList());
    }

    public PostResponse createPost(CreatePostRequest request, String userId) throws Exception {
        User author = userService.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with id: " + userId));

        Post post = new Post();
        post.setTitle(request.getTitle());
        post.setContent(request.getContent());
        post.setAuthorId(author.getId());
        post.setAuthorName(author.getName());
        post.setAuthorEmail(author.getEmail());

        Post savedPost = postRepository.save(post);
        pubSubService.publishPost(savedPost);
        return mapToPostResponse(savedPost);
    }

    public PostResponse updatePost(String id, UpdatePostRequest request, String userId) throws ExecutionException, InterruptedException {
        Post post = postRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Post not found with id: " + id));

        if (!post.getAuthorId().equals(userId)) {
            throw new UnauthorizedException("You are not authorized to update this post");
        }

        post.setTitle(request.getTitle());
        post.setContent(request.getContent());

        Post updatedPost = postRepository.save(post);
        return mapToPostResponse(updatedPost);
    }

    public void deletePost(String id, String userId) throws ExecutionException, InterruptedException {
        Post post = postRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Post not found with id: " + id));

        if (!post.getAuthorId().equals(userId)) {
            throw new UnauthorizedException("You are not authorized to delete this post");
        }

        postRepository.delete(post);
    }

    private PostResponse mapToPostResponse(Post post) {
        AuthorResponse author = new AuthorResponse(
                post.getAuthorId(),
                post.getAuthorName(),
                post.getAuthorEmail()
        );

        return new PostResponse(
                post.getId(),
                post.getTitle(),
                post.getContent(),
                author,
                post.getCreatedAt(),
                post.getUpdatedAt()
        );
    }
}
