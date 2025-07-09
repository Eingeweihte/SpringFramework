package der.eingeweihte.newsportal.service.impl;

import der.eingeweihte.newsportal.aspect.annotation.Authenticate;
import der.eingeweihte.newsportal.controller.CommentController;
import der.eingeweihte.newsportal.controller.NewsController;
import der.eingeweihte.newsportal.dto.WithAuthTokenRequest;
import der.eingeweihte.newsportal.dto.news.request.CreateNewsRequest;
import der.eingeweihte.newsportal.dto.news.request.UpdateNewsRequest;
import der.eingeweihte.newsportal.dto.news.response.GetNewsListResponse;
import der.eingeweihte.newsportal.dto.news.response.GetNewsPostAsListResponse;
import der.eingeweihte.newsportal.dto.news.response.GetNewsPostResponse;
import der.eingeweihte.newsportal.entity.NewsEntity;
import der.eingeweihte.newsportal.exception.EntityNotFoundException;
import der.eingeweihte.newsportal.mapper.NewsMapper;
import der.eingeweihte.newsportal.repository.CategoryRepository;
import der.eingeweihte.newsportal.repository.NewsRepository;
import der.eingeweihte.newsportal.repository.UserAuthTokenRepository;
import der.eingeweihte.newsportal.service.NewsService;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;

import java.util.UUID;

import static der.eingeweihte.newsportal.specification.NewsSpecification.hasCategory;
import static der.eingeweihte.newsportal.specification.NewsSpecification.postedBy;
import static org.springframework.data.domain.Sort.Order.desc;
import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.linkTo;
import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.methodOn;

@Service
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class DefaultNewsService implements NewsService
{
    CategoryRepository categoryRepository;
    UserAuthTokenRepository authTokenRepository;
    NewsRepository newsRepository;
    NewsMapper newsMapper;

    @Override
    public GetNewsPostResponse createNewsPost(CreateNewsRequest requestDto) throws EntityNotFoundException
    {
        var persistCategory = categoryRepository.findByCategory(requestDto.getCategory())
                                  .orElseThrow(() -> getDefMessageENFException("Category", requestDto.getCategory()));

        var userId = UUID.fromString(requestDto.getAuthorAuthToken());
        var persistUser = authTokenRepository.findById(userId)
                              .orElseThrow(
                                  () -> getDefMessageENFException("User token", requestDto.getAuthorAuthToken())
                              )
                              .getUser();

        var newsEntity = newsMapper.toEntity(requestDto, persistCategory, persistUser);
        var persistNews = newsRepository.save(newsEntity);
        var responseDto = newsMapper.toResponse(persistNews);

        return addLinks(responseDto);
    }

    @Override
    public GetNewsPostResponse getNewsPost(String id) throws EntityNotFoundException
    {
        var uuid = UUID.fromString(id);
        var persistNews = newsRepository.findById(uuid)
                              .orElseThrow(() -> getDefMessageENFException("News post", id));
        var responseDto = newsMapper.toResponse(persistNews);

        return addLinks(responseDto);
    }

    @Override
    public GetNewsListResponse getAllNewsPosts(int page, int size, String category, String author)
        throws EntityNotFoundException
    {
        Specification<NewsEntity> specification = Specification.where(null);
        if (category != null)
            specification = specification.and(hasCategory(category));
        if (author != null)
            specification = specification.and(postedBy(author));

        var persistNews = newsRepository.findAll(
            specification,
            PageRequest.of(
                page - 1,
                size,
                Sort.by(desc("lastModificationDate"))
            )
        );
        var responseDto = newsMapper.toNewsListResponse(persistNews);

        return addLinks(responseDto, page, size, category, author);
    }

    @Authenticate
    @Override
    public void updateNewsPost(String id, UpdateNewsRequest requestDto) throws EntityNotFoundException
    {
        var newsId = UUID.fromString(id);
        var persistNews = newsRepository.findById(newsId)
                              .orElseThrow(() -> getDefMessageENFException("News post", id));

        var category = requestDto.getCategory();
        var persistCategory = category == null
                                  ? null
                                  : categoryRepository.findByCategory(category)
                                        .orElseThrow(
                                            () -> new EntityNotFoundException(
                                                "Category '" + category + "' is not found"
                                            )
                                        );

        var newsEntity = newsMapper.toUpdatableEntity(requestDto, persistNews, persistCategory);
        newsRepository.save(newsEntity);
    }

    @Authenticate
    @Override
    public void deleteNewsPost(String id, WithAuthTokenRequest requestDto) throws EntityNotFoundException
    {
        var uuid = UUID.fromString(id);
        var persistNews = newsRepository.findById(uuid)
                              .orElseThrow(() -> getDefMessageENFException("News post", id));

        newsRepository.delete(persistNews);
    }

    private EntityNotFoundException getDefMessageENFException(String entity, String id)
    {
        return new EntityNotFoundException(entity + " with id '" + id + "' is not found");
    }

    private GetNewsPostResponse addLinks(GetNewsPostResponse responseDto)
    {
        var getPostMethod = methodOn(NewsController.class)
                         .getNewsPost(responseDto.getId());
        var linkToGetPost = linkTo(getPostMethod).withSelfRel();
        responseDto.add(linkToGetPost);

        var commentsDto = responseDto.getComments().getComments();
        for (final var commentDto : commentsDto)
        {
            var getCommentMethod = methodOn(CommentController.class)
                                       .getComment(commentDto.getId());
            var linkToComment = linkTo(getCommentMethod).withSelfRel();
            commentDto.add(linkToComment);
        }

        return responseDto;
    }

    private void addLinks(GetNewsPostAsListResponse responseDto)
    {
        var method = methodOn(NewsController.class)
                         .getNewsPost(responseDto.getId());
        var link = linkTo(method).withSelfRel();
        responseDto.add(link);
    }

    private GetNewsListResponse addLinks(
        GetNewsListResponse responseDto,
        int page,
        int size,
        String category,
        String author
    )
    {
        for (final var post : responseDto.getNewsPosts())
            addLinks(post);

        var method = methodOn(NewsController.class)
                         .getAllNewsPosts(page, size, category, author);
        var link = linkTo(method).withSelfRel();
        responseDto.add(link);

        return responseDto;
    }
}
