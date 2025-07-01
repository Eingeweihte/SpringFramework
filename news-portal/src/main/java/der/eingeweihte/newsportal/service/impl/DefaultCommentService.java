package der.eingeweihte.newsportal.service.impl;

import der.eingeweihte.newsportal.controller.CommentController;
import der.eingeweihte.newsportal.dto.comment.request.CreateCommentRequest;
import der.eingeweihte.newsportal.dto.comment.request.UpdateCommentRequest;
import der.eingeweihte.newsportal.dto.comment.request.WithAuthTokenRequest;
import der.eingeweihte.newsportal.dto.comment.response.GetCommentResponse;
import der.eingeweihte.newsportal.dto.comment.response.GetCommentsResponse;
import der.eingeweihte.newsportal.exception.EntityNotFoundException;
import der.eingeweihte.newsportal.mapper.CommentMapper;
import der.eingeweihte.newsportal.repository.CommentRepository;
import der.eingeweihte.newsportal.repository.NewsRepository;
import der.eingeweihte.newsportal.repository.UserAuthTokenRepository;
import der.eingeweihte.newsportal.repository.UserRepository;
import der.eingeweihte.newsportal.service.CommentService;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;

import java.util.UUID;

import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.linkTo;
import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.methodOn;

@Service
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class DefaultCommentService implements CommentService  // TODO: Verify auth tokens
{
    CommentRepository commentRepository;
    NewsRepository newsRepository;
    UserRepository userRepository;
    UserAuthTokenRepository userAuthTokenRepository;
    CommentMapper commentMapper;

    @Override
    public GetCommentResponse createComment(CreateCommentRequest requestDto) throws EntityNotFoundException
    {
        var postId = UUID.fromString(requestDto.getPostId());
        var persistPost = newsRepository.findById(postId)
                              .orElseThrow(() -> getDefMessageENFException("News post", requestDto.getPostId()));

        var authorAuthToken = UUID.fromString(requestDto.getAuthorAuthToken());
        var persistUser = userAuthTokenRepository.findById(authorAuthToken)
                              .orElseThrow(
                                  () -> getDefMessageENFException("Auth token", requestDto.getAuthorAuthToken())
                              )
                              .getUser();

        var commentEntity = commentMapper.toEntity(requestDto);
        commentEntity.setNewsPost(persistPost);
        commentEntity.setAuthor(persistUser);
        var persistComment = commentRepository.save(commentEntity);

        var responseDto = commentMapper.toResponse(persistComment);

        return addLinks(responseDto);
    }

    @Override
    public GetCommentResponse getComment(String id) throws EntityNotFoundException
    {
        var uuid = UUID.fromString(id);
        var persistComment = commentRepository.findById(uuid)
                                 .orElseThrow(() -> getDefMessageENFException("Comment", id));

        var responseDto = commentMapper.toResponse(persistComment);

        return addLinks(responseDto);
    }

    @Override
    public GetCommentsResponse getPostComments(String postId) throws EntityNotFoundException
    {
        var postUuid = UUID.fromString(postId);
        var persistPost = newsRepository.findById(postUuid)
                              .orElseThrow(() -> getDefMessageENFException("Post", postId));

        var responseDto = new GetCommentsResponse(
            persistPost.getComments()
                .stream()
                .map(commentMapper::toResponse)
                .sorted()
                .toList()
        );

        return addLinksOnPost(responseDto, postId);
    }

    @Override
    public GetCommentsResponse getUserComments(String userId, int page, int size) throws EntityNotFoundException
    {
        var userUuid = UUID.fromString(userId);
        var persistUser = userRepository.findById(userUuid)
                              .orElseThrow(() -> getDefMessageENFException("User", userId));

        var responseDto = new GetCommentsResponse(
            persistUser.getComments()
                .stream()
                .map(commentMapper::toResponse)
                .sorted()
                .toList()
        );

        return addLinksOnUser(responseDto, userId, page, size);
    }

    @Override
    public void updateComment(String id, UpdateCommentRequest requestDto) throws EntityNotFoundException
    {
        var uuid = UUID.fromString(id);
        var persistComment = commentRepository.findById(uuid)
                                 .orElseThrow(() -> getDefMessageENFException("Comment", id));

        persistComment.setText(requestDto.getText());
        commentRepository.save(persistComment);
    }

    @Override
    public void deleteComment(String id, WithAuthTokenRequest requestDto) throws EntityNotFoundException
    {
        var uuid = UUID.fromString(id);
        var persistComment = commentRepository.findById(uuid)
                                 .orElseThrow(() -> getDefMessageENFException("Comment", id));

        commentRepository.delete(persistComment);
    }

    private EntityNotFoundException getDefMessageENFException(String entity, String id)
    {
        return new EntityNotFoundException(entity + " with id '" + id + "' is not found");
    }

    private GetCommentResponse addLinks(GetCommentResponse responseDto)
    {
        var method = methodOn(CommentController.class)
                         .getComment(responseDto.getId());
        var link = linkTo(method).withSelfRel();
        responseDto.add(link);

        return responseDto;
    }

    private GetCommentsResponse addLinks(GetCommentsResponse responseDto, ResponseEntity<GetCommentsResponse> method)
    {
        for (final var category : responseDto.getComments())
            addLinks(category);

        var link = linkTo(method).withSelfRel();
        responseDto.add(link);

        return responseDto;
    }

    private GetCommentsResponse addLinksOnPost(GetCommentsResponse responseDto, String postId)
    {
        var method = methodOn(CommentController.class)
                         .getPostComments(postId);

        return addLinks(responseDto, method);
    }

    private GetCommentsResponse addLinksOnUser(GetCommentsResponse responseDto, String userId, int page, int size)
    {
        var method = methodOn(CommentController.class)
                         .getUserComments(userId, page, size);

        return addLinks(responseDto, method);
    }
}
