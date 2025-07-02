package der.eingeweihte.newsportal.mapper;

import der.eingeweihte.newsportal.dto.comment.request.CreateCommentRequest;
import der.eingeweihte.newsportal.dto.comment.request.UpdateCommentRequest;
import der.eingeweihte.newsportal.dto.comment.response.GetCommentResponse;
import der.eingeweihte.newsportal.dto.comment.response.GetCommentsResponse;
import der.eingeweihte.newsportal.entity.CommentEntity;
import der.eingeweihte.newsportal.entity.NewsEntity;
import der.eingeweihte.newsportal.entity.UserEntity;
import der.eingeweihte.newsportal.exception.EntityNotFoundException;
import der.eingeweihte.newsportal.repository.CommentRepository;
import der.eingeweihte.newsportal.repository.NewsRepository;
import der.eingeweihte.newsportal.repository.UserAuthTokenRepository;
import lombok.AccessLevel;
import lombok.experimental.FieldDefaults;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingConstants.ComponentModel;
import org.mapstruct.NullValueCheckStrategy;
import org.mapstruct.NullValuePropertyMappingStrategy;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.UUID;

@Mapper(
    componentModel = ComponentModel.SPRING,
    nullValueCheckStrategy = NullValueCheckStrategy.ALWAYS,
    nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE
)
@Component
@FieldDefaults(level = AccessLevel.PRIVATE)
public abstract class CommentMapper
{
    NewsRepository newsRepository;
    UserAuthTokenRepository authTokenRepository;
    CommentRepository commentRepository;

    @Autowired
    public void setProps(
        NewsRepository newsRepository,
        UserAuthTokenRepository authTokenRepository,
        CommentRepository commentRepository
    )
    {
        this.newsRepository = newsRepository;
        this.authTokenRepository = authTokenRepository;
        this.commentRepository = commentRepository;

    }

    public CommentEntity toEntity(CreateCommentRequest requestDto)
    {
        if (requestDto == null)
            return null;

        var postId = UUID.fromString(requestDto.getPostId());
        var persistPost = newsRepository.findById(postId)
                              .orElseThrow(() -> getDefMessageENFException("News post", requestDto.getPostId()));

        var authorAuthToken = UUID.fromString(requestDto.getAuthorAuthToken());
        var persistUser = authTokenRepository.findById(authorAuthToken)
                              .orElseThrow(
                                  () -> getDefMessageENFException("Auth token", requestDto.getAuthorAuthToken())
                              )
                              .getUser();

        return new CommentEntity(requestDto.getText(), persistPost, persistUser);
    }

    public CommentEntity toUpdatableEntity(String id, UpdateCommentRequest requestDto)
    {
        if (id == null || requestDto == null)
            return null;

        var uuid = UUID.fromString(id);
        var persistComment = commentRepository.findById(uuid)
                                 .orElseThrow(() -> getDefMessageENFException("Comment", id));
        persistComment.setText(requestDto.getText());

        return persistComment;
    }

    @Mapping(target = "postId", expression = "java(commentEntity.getNewsPost().getId().toString())")
    @Mapping(target = "authorId", expression = "java(commentEntity.getAuthor().getId().toString())")
    @Mapping(source = "creationDate", target = "createdAt")
    @Mapping(source = "lastModificationDate", target = "updatedAt", defaultValue = "none")
    public abstract GetCommentResponse toResponse(CommentEntity commentEntity);

    public GetCommentsResponse toListResponse(NewsEntity newsEntity)
    {
        if (newsEntity == null)
            return null;

        return new GetCommentsResponse(
            newsEntity.getComments()
                .stream()
                .map(this::toResponse)
                .sorted()
                .toList()
        );
    }

    public GetCommentsResponse toListResponse(UserEntity userEntity)
    {
        if (userEntity == null)
            return null;

        return new GetCommentsResponse(
            userEntity.getComments()
                .stream()
                .map(this::toResponse)
                .sorted()
                .toList()
        );
    }

    private EntityNotFoundException getDefMessageENFException(String entity, String id)
    {
        return new EntityNotFoundException(entity + " with id '" + id + "' is not found");
    }
}
