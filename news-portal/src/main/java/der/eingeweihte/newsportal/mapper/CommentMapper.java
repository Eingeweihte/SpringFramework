package der.eingeweihte.newsportal.mapper;

import der.eingeweihte.newsportal.dto.comment.request.CreateCommentRequest;
import der.eingeweihte.newsportal.dto.comment.response.GetCommentResponse;
import der.eingeweihte.newsportal.entity.CommentEntity;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingConstants.ComponentModel;
import org.mapstruct.NullValueCheckStrategy;
import org.mapstruct.NullValuePropertyMappingStrategy;
import org.springframework.stereotype.Component;

@Mapper(
    componentModel = ComponentModel.SPRING,
    nullValueCheckStrategy = NullValueCheckStrategy.ALWAYS,
    nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE
)
@Component
public interface CommentMapper
{
    CommentEntity toEntity(CreateCommentRequest requestDto);

    @Mapping(target = "postId", expression = "java(commentEntity.getNewsPost().getId().toString())")
    @Mapping(target = "authorId", expression = "java(commentEntity.getAuthor().getId().toString())")
    @Mapping(source = "creationDate", target = "createdAt")
    @Mapping(source = "lastModificationDate", target = "updatedAt", defaultValue = "none")
    GetCommentResponse toResponse(CommentEntity commentEntity);
}
