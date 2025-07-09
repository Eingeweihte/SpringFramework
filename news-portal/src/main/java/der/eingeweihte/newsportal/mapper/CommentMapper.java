package der.eingeweihte.newsportal.mapper;

import der.eingeweihte.newsportal.dto.comment.response.GetCommentResponse;
import der.eingeweihte.newsportal.dto.comment.response.GetCommentsResponse;
import der.eingeweihte.newsportal.entity.CommentEntity;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingConstants.ComponentModel;
import org.mapstruct.NullValueCheckStrategy;
import org.mapstruct.NullValuePropertyMappingStrategy;
import org.springframework.stereotype.Component;

import java.util.List;

@Mapper(
    componentModel = ComponentModel.SPRING,
    nullValueCheckStrategy = NullValueCheckStrategy.ALWAYS,
    nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE
)
@Component
public abstract class CommentMapper
{
    @Mapping(target = "postId", expression = "java(commentEntity.getNewsPost().getId().toString())")
    @Mapping(target = "authorId", expression = "java(commentEntity.getAuthor().getId().toString())")
    @Mapping(source = "creationDate", target = "createdAt")
    @Mapping(source = "lastModificationDate", target = "updatedAt", defaultValue = "none")
    public abstract GetCommentResponse toResponse(CommentEntity commentEntity);

    public GetCommentsResponse toListResponse(List<CommentEntity> commentList)
    {
        if (commentList == null)
            return null;

        return new GetCommentsResponse(
            commentList.stream()
                .map(this::toResponse)
                .sorted()
                .toList()
        );
    }
}
