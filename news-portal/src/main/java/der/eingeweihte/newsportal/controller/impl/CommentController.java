package der.eingeweihte.newsportal.controller.impl;

import der.eingeweihte.newsportal.controller.CommentOperations;
import der.eingeweihte.newsportal.dto.WithAuthTokenRequest;
import der.eingeweihte.newsportal.dto.comment.request.CreateCommentRequest;
import der.eingeweihte.newsportal.dto.comment.request.UpdateCommentRequest;
import der.eingeweihte.newsportal.dto.comment.response.GetCommentResponse;
import der.eingeweihte.newsportal.dto.comment.response.GetCommentsResponse;
import der.eingeweihte.newsportal.service.CommentService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
public class CommentController implements CommentOperations
{
    private final CommentService commentService;

    @Override
    public GetCommentResponse createComment(CreateCommentRequest requestDto)
    {
        return commentService.createComment(requestDto);
    }

    @Override
    public GetCommentResponse getComment(String id)
    {
        return commentService.getComment(id);
    }

    @Override
    public GetCommentsResponse getComments(int page, int size, String postId, String userId)
    {
        return commentService.getComments(page, size, postId, userId);
    }

    @Override
    public void updateComment(String id, UpdateCommentRequest requestDto)
    {
        commentService.updateComment(id, requestDto);
    }

    @Override
    public void deleteComment(String id, WithAuthTokenRequest requestDto)
    {
        commentService.deleteComment(id, requestDto);
    }
}
