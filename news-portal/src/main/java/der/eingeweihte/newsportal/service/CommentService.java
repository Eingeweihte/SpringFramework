package der.eingeweihte.newsportal.service;

import der.eingeweihte.newsportal.dto.comment.request.CreateCommentRequest;
import der.eingeweihte.newsportal.dto.comment.request.UpdateCommentRequest;
import der.eingeweihte.newsportal.dto.comment.request.WithAuthTokenRequest;
import der.eingeweihte.newsportal.dto.comment.response.GetCommentResponse;
import der.eingeweihte.newsportal.dto.comment.response.GetCommentsResponse;
import der.eingeweihte.newsportal.exception.EntityNotFoundException;

public interface CommentService
{
    GetCommentResponse createComment(CreateCommentRequest requestDto) throws EntityNotFoundException;

    GetCommentResponse getComment(String id) throws EntityNotFoundException;

    GetCommentsResponse getPostComments(String postId) throws EntityNotFoundException;

    GetCommentsResponse getUserComments(String userId, int page, int size) throws EntityNotFoundException;

    void updateComment(String id, UpdateCommentRequest requestDto) throws EntityNotFoundException;

    void deleteComment(String id, WithAuthTokenRequest requestDto) throws EntityNotFoundException;
}
