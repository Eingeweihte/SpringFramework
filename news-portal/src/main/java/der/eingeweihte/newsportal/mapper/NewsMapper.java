package der.eingeweihte.newsportal.mapper;

import der.eingeweihte.newsportal.dto.comment.response.GetCommentsResponse;
import der.eingeweihte.newsportal.dto.news.request.CreateNewsRequest;
import der.eingeweihte.newsportal.dto.news.request.UpdateNewsRequest;
import der.eingeweihte.newsportal.dto.news.response.GetNewsListResponse;
import der.eingeweihte.newsportal.dto.news.response.GetNewsPostAsListResponse;
import der.eingeweihte.newsportal.dto.news.response.GetNewsPostResponse;
import der.eingeweihte.newsportal.entity.Category;
import der.eingeweihte.newsportal.entity.News;
import der.eingeweihte.newsportal.entity.User;
import der.eingeweihte.newsportal.exception.EntityNotFoundException;
import lombok.AccessLevel;
import lombok.experimental.FieldDefaults;
import org.mapstruct.Mapper;
import org.mapstruct.MappingConstants.ComponentModel;
import org.mapstruct.NullValueCheckStrategy;
import org.mapstruct.NullValuePropertyMappingStrategy;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.List;

@Mapper(
    componentModel = ComponentModel.SPRING,
    nullValueCheckStrategy = NullValueCheckStrategy.ALWAYS,
    nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE,
    uses = CommentMapper.class
)
@FieldDefaults(level = AccessLevel.PROTECTED)
public abstract class NewsMapper
{
    CommentMapper commentMapper;

    @Autowired
    private void setProps(CommentMapper commentMapper)
    {
        this.commentMapper = commentMapper;
    }

    public News toEntity(CreateNewsRequest requestDto, Category categoryEntity, User userEntity)
    {
        return new News(
            categoryEntity,
            requestDto.getHeader(),
            requestDto.getBody(),
            userEntity
        );
    }

    public News toUpdatableEntity(
        UpdateNewsRequest requestDto,
        News newsEntity,
        Category categoryEntity
    ) throws EntityNotFoundException
    {
        if (requestDto == null || newsEntity == null)
            return null;

        if (categoryEntity != null)
            newsEntity.setCategory(categoryEntity);

        if (requestDto.getHeader() != null)
            newsEntity.setHeader(requestDto.getHeader());

        if (requestDto.getBody() != null)
            newsEntity.setBody(requestDto.getBody());

        return newsEntity;
    }

    public GetNewsPostResponse toResponse(News newsEntity)
    {
        if (newsEntity == null)
            return null;

        var category = newsEntity.getCategory();
        var lastUpdated = newsEntity.getLastModificationDate();
        var commentsDto = new GetCommentsResponse(
            newsEntity.getComments()
                .stream()
                .map(commentMapper::toResponse)
                .toList()
        );

        return new GetNewsPostResponse(
            newsEntity.getId().toString(),
            category == null
                ? "none"
                : category.getCategory(),
            newsEntity.getHeader(),
            newsEntity.getBody(),
            newsEntity.getAuthor().getId().toString(),
            newsEntity.getCreationDate().toString(),
            lastUpdated == null
                ? "none"
                : lastUpdated.toString(),
            commentsDto
        );
    }

    public GetNewsPostAsListResponse toAsListResponse(News newsEntity)
    {
        if (newsEntity == null)
            return null;

        var category = newsEntity.getCategory();
        var lastUpdated = newsEntity.getLastModificationDate();

        return new GetNewsPostAsListResponse(
            newsEntity.getId().toString(),
            category == null
                ? "none"
                : category.getCategory(),
            newsEntity.getHeader(),
            newsEntity.getBody(),
            newsEntity.getAuthor().getId().toString(),
            newsEntity.getCreationDate().toString(),
            lastUpdated == null
                ? "none"
                : lastUpdated.toString(),
            newsEntity.getComments().size()
        );
    }

    public GetNewsListResponse toNewsListResponse(List<News> newsEntities)
    {
        if (newsEntities == null)
            return null;

        return new GetNewsListResponse(
            newsEntities.stream()
                .map(this::toAsListResponse)
                .toList()
        );
    }
}
