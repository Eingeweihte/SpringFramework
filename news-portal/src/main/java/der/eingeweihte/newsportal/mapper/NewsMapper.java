package der.eingeweihte.newsportal.mapper;

import der.eingeweihte.newsportal.dto.comment.response.GetCommentsResponse;
import der.eingeweihte.newsportal.dto.news.request.CreateNewsRequest;
import der.eingeweihte.newsportal.dto.news.request.UpdateNewsRequest;
import der.eingeweihte.newsportal.dto.news.response.GetNewsListResponse;
import der.eingeweihte.newsportal.dto.news.response.GetNewsPostAsListResponse;
import der.eingeweihte.newsportal.dto.news.response.GetNewsPostResponse;
import der.eingeweihte.newsportal.entity.NewsEntity;
import der.eingeweihte.newsportal.exception.EntityNotFoundException;
import der.eingeweihte.newsportal.repository.CategoryRepository;
import der.eingeweihte.newsportal.repository.NewsRepository;
import der.eingeweihte.newsportal.repository.UserAuthTokenRepository;
import lombok.AccessLevel;
import lombok.experimental.FieldDefaults;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.NullValueCheckStrategy;
import org.mapstruct.NullValuePropertyMappingStrategy;
import org.springframework.beans.factory.annotation.Autowired;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

import static org.mapstruct.MappingConstants.ComponentModel;

@Mapper(
    componentModel = ComponentModel.SPRING,
    nullValueCheckStrategy = NullValueCheckStrategy.ALWAYS,
    nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE,
    uses = CommentMapper.class
)
@FieldDefaults(level = AccessLevel.PROTECTED)
public abstract class NewsMapper
{
    CategoryRepository categoryRepository;
    UserAuthTokenRepository userAuthTokenRepository;
    NewsRepository newsRepository;
    CommentMapper commentMapper;

    public NewsEntity toEntity(CreateNewsRequest requestDto) throws EntityNotFoundException
    {
        var persistCategory = categoryRepository.findByCategory(requestDto.getCategory())
                                  .orElseThrow(() -> getDefMessageENFException("Category", requestDto.getCategory()));

        var userId = UUID.fromString(requestDto.getAuthorAuthToken());
        var persistUser = userAuthTokenRepository.findById(userId)
                              .orElseThrow(
                                  () -> getDefMessageENFException("User token", requestDto.getAuthorAuthToken())
                              )
                              .getUser();

        return new NewsEntity(
            persistCategory,
            requestDto.getHeader(),
            requestDto.getBody(),
            persistUser,
            List.of()
        );
    }

    public NewsEntity toEntity(UpdateNewsRequest requestDto) throws EntityNotFoundException
    {
        var persistCategory = categoryRepository.findByCategory(requestDto.getCategory())
                                  .orElseThrow(() -> getDefMessageENFException("Category", requestDto.getCategory()));

        var userId = UUID.fromString(requestDto.getAuthorAuthToken());
        var persistUser = userAuthTokenRepository.findById(userId)
                              .orElseThrow(
                                  () -> getDefMessageENFException("User token", requestDto.getAuthorAuthToken())
                              )
                              .getUser();

        return new NewsEntity(
            persistCategory,
            requestDto.getHeader(),
            requestDto.getBody(),
            persistUser,
            List.of()
        );
    }

    public NewsEntity toUpdatableEntity(String id, UpdateNewsRequest requestDto) throws EntityNotFoundException
    {
        var uuid = UUID.fromString(id);
        var persistNews = newsRepository.findById(uuid)
                              .orElseThrow(() -> getDefMessageENFException("News post", id));

        var persistCategory = categoryRepository.findByCategory(requestDto.getCategory())
                                  .orElseThrow(() -> getDefMessageENFException("Category", requestDto.getCategory()));

        if (requestDto.getCategory() != null && !requestDto.getCategory().isBlank())
            persistNews.setCategory(persistCategory);
        if (requestDto.getHeader() != null && !requestDto.getHeader().isBlank())
            persistNews.setHeader(requestDto.getHeader());
        if (requestDto.getBody() != null && !requestDto.getBody().isBlank())
            persistNews.setBody(requestDto.getBody());

        return persistNews;
    }

    public GetNewsPostResponse toResponse(NewsEntity newsEntity)
    {
        var commentsDto = new GetCommentsResponse(
            newsEntity.getComments()
                .stream()
                .map(commentMapper::toResponse)
                .toList()
        );

        Instant lastUpdated;
        return new GetNewsPostResponse(
            newsEntity.getId().toString(),
            newsEntity.getCategory().getCategory(),
            newsEntity.getHeader(),
            newsEntity.getBody(),
            newsEntity.getAuthor().getId().toString(),
            newsEntity.getCreationDate().toString(),
            (lastUpdated = newsEntity.getLastModificationDate()) == null
                ? "none"
                : lastUpdated.toString(),
            commentsDto
        );
    }

    @Mapping(target = "id", expression = "java(newsEntity.getId().toString())")
    @Mapping(target = "category", expression = "java(newsEntity.getCategory().getCategory())")
    @Mapping(target = "authorId", expression = "java(newsEntity.getAuthor().getId().toString())")
    @Mapping(target = "createdAt", source = "creationDate")
    @Mapping(target = "updatedAt", source = "lastModificationDate", defaultValue = "none")
    @Mapping(target = "comments", expression = "java(newsEntity.getComments().size())")
    public abstract GetNewsPostAsListResponse toAsListResponse(NewsEntity newsEntity);

    public GetNewsListResponse toNewsList(List<NewsEntity> newsEntities)
    {
        return new GetNewsListResponse(
            newsEntities.stream()
                .map(this::toAsListResponse)
                .toList()
        );
    }

    @Autowired
    public void setProps(
        CategoryRepository categoryRepository,
        UserAuthTokenRepository userAuthTokenRepository,
        NewsRepository newsRepository,
        CommentMapper commentMapper
    )
    {
        this.categoryRepository = categoryRepository;
        this.userAuthTokenRepository = userAuthTokenRepository;
        this.newsRepository = newsRepository;
        this.commentMapper = commentMapper;
    }

    private EntityNotFoundException getDefMessageENFException(String entity, String id)
    {
        return new EntityNotFoundException(entity + " with id '" + id + "' is not found");
    }
}
