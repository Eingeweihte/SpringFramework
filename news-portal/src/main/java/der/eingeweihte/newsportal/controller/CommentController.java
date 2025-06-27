package der.eingeweihte.newsportal.controller;

import der.eingeweihte.newsportal.dto.comment.request.CreateCommentRequest;
import der.eingeweihte.newsportal.dto.comment.request.UpdateCommentRequest;
import der.eingeweihte.newsportal.dto.comment.request.WithAuthTokenRequest;
import der.eingeweihte.newsportal.dto.comment.response.GetCommentResponse;
import der.eingeweihte.newsportal.dto.comment.response.GetCommentsResponse;
import der.eingeweihte.newsportal.service.CommentService;
import der.eingeweihte.newsportal.validation.annotation.EntityId;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.net.URI;

@RestController
@RequestMapping("/api/v1/comment")
@RequiredArgsConstructor
@Validated
public class CommentController
{
    private final CommentService commentService;

    @PostMapping(path = "/new", produces = { "application/hal+json" })
    public ResponseEntity<GetCommentResponse> createComment(
        @RequestBody CreateCommentRequest requestDto
    )
    {
        var responseDto = commentService.createComment(requestDto);
        var uri = URI.create(
            responseDto.getLink("self")
                .orElseThrow()
                .getHref()
        );

        return ResponseEntity.created(uri).body(responseDto);
    }

    @GetMapping(produces = { "application/hal+json" })
    public ResponseEntity<GetCommentResponse> getComment(
        @RequestParam @EntityId String id
    )
    {
        var responseDto = commentService.getComment(id);
        return ResponseEntity.ok(responseDto);
    }

    @GetMapping(path = "/post", produces = { "application/hal+json" })
    public ResponseEntity<GetCommentsResponse> getPostComments(
        @RequestParam @EntityId String postId
    )
    {
        var responseDto = commentService.getPostComments(postId);
        return ResponseEntity.ok(responseDto);
    }

    @GetMapping(path = "/user", produces = { "application/hal+json" })
    public ResponseEntity<GetCommentsResponse> getUserComments(
        @RequestParam @EntityId String userId,
        @RequestParam(defaultValue = "1") int page,
        @RequestParam(defaultValue = "50") int size
    )
    {
        var responseDto = commentService.getUserComments(userId, page, size);
        return ResponseEntity.ok(responseDto);
    }

    @PutMapping(produces = { "application/hal+json" })
    public ResponseEntity<?> updateComment(
        @RequestParam @EntityId String id,
        @RequestBody UpdateCommentRequest requestDto
    )
    {
        commentService.updateComment(id, requestDto);
        return ResponseEntity.noContent().build();
    }

    @DeleteMapping(produces = { "application/hal+json" })
    public ResponseEntity<?> deleteComment(
        @RequestParam @EntityId String id,
        @RequestBody WithAuthTokenRequest requestDto
    )
    {
        commentService.deleteComment(id, requestDto);
        return ResponseEntity.noContent().build();
    }
}
