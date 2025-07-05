package der.eingeweihte.newsportal.service.impl;

import der.eingeweihte.newsportal.aspect.annotation.Authenticate;
import der.eingeweihte.newsportal.controller.CommentController;
import der.eingeweihte.newsportal.dto.WithAuthTokenRequest;
import der.eingeweihte.newsportal.dto.comment.request.CreateCommentRequest;
import der.eingeweihte.newsportal.dto.comment.request.UpdateCommentRequest;
import der.eingeweihte.newsportal.dto.comment.response.GetCommentResponse;
import der.eingeweihte.newsportal.dto.comment.response.GetCommentsResponse;
import der.eingeweihte.newsportal.entity.CommentEntity;
import der.eingeweihte.newsportal.exception.EntityNotFoundException;
import der.eingeweihte.newsportal.mapper.CommentMapper;
import der.eingeweihte.newsportal.repository.CommentRepository;
import der.eingeweihte.newsportal.service.CommentService;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;

import java.util.UUID;

import static der.eingeweihte.newsportal.specification.CommentSpecification.hasBelongToPost;
import static der.eingeweihte.newsportal.specification.CommentSpecification.hasBelongToUser;
import static org.springframework.data.domain.Sort.Order.desc;
import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.linkTo;
import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.methodOn;

@Service
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class DefaultCommentService implements CommentService
{
    CommentRepository commentRepository;
    CommentMapper commentMapper;

    @Override
    public GetCommentResponse createComment(CreateCommentRequest requestDto) throws EntityNotFoundException
    {
        var commentEntity = commentMapper.toEntity(requestDto);
        var persistComment = commentRepository.save(commentEntity);
        var responseDto = commentMapper.toResponse(persistComment);

        return addLinks(responseDto);
    }

    @Override
    public GetCommentResponse getComment(String id) throws EntityNotFoundException
    {
        var uuid = UUID.fromString(id);
        var persistComment = commentRepository.findById(uuid)
                                 .orElseThrow(() -> getDefMessageENFException(id));
        var responseDto = commentMapper.toResponse(persistComment);

        return addLinks(responseDto);
    }

    @Override
    public GetCommentsResponse getComments(int page, int size, String postId, String userId)
        throws EntityNotFoundException
    {
        Specification<CommentEntity> specification = Specification.where(null);
        if (postId != null)
            specification = specification.and(hasBelongToPost(postId));
        if (userId != null)
            specification = specification.and(hasBelongToUser(userId));

        var persistComment = commentRepository.findAll(
            specification,
            PageRequest.of(
                page - 1,
                size,
                Sort.by(desc("creationDate"))
            )
        );
        var responseDto = commentMapper.toListResponse(persistComment);

        return addLinks(responseDto, page, size, postId, userId);
    }

    @Authenticate
    @Override
    public void updateComment(String id, UpdateCommentRequest requestDto) throws EntityNotFoundException
    {
        var persistComment = commentMapper.toUpdatableEntity(id, requestDto);
        commentRepository.save(persistComment);
    }

    @Authenticate
    @Override
    public void deleteComment(String id, WithAuthTokenRequest requestDto) throws EntityNotFoundException
    {
        var uuid = UUID.fromString(id);
        var persistComment = commentRepository.findById(uuid)
                                 .orElseThrow(() -> getDefMessageENFException(id));

        commentRepository.delete(persistComment);
    }

    private EntityNotFoundException getDefMessageENFException(String id)
    {
        return new EntityNotFoundException("Comment with id '" + id + "' is not found");
    }

    private GetCommentResponse addLinks(GetCommentResponse responseDto)
    {
        var method = methodOn(CommentController.class)
                         .getComment(responseDto.getId());
        var link = linkTo(method).withSelfRel();
        responseDto.add(link);

        return responseDto;
    }

    private GetCommentsResponse addLinks(
        GetCommentsResponse responseDto, int page, int size, String postId, String userId
    )
    {
        var method = methodOn(CommentController.class)
                         .getComments(page, size, postId, userId);

        for (final var category : responseDto.getComments())
            addLinks(category);

        var link = linkTo(method).withSelfRel();
        responseDto.add(link);

        return responseDto;
    }
}
