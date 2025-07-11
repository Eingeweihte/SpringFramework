package der.eingeweihte.newsportal.controller.impl;

import der.eingeweihte.newsportal.controller.NewsOperations;
import der.eingeweihte.newsportal.dto.WithAuthTokenRequest;
import der.eingeweihte.newsportal.dto.news.request.CreateNewsRequest;
import der.eingeweihte.newsportal.dto.news.request.UpdateNewsRequest;
import der.eingeweihte.newsportal.dto.news.response.GetNewsListResponse;
import der.eingeweihte.newsportal.dto.news.response.GetNewsPostResponse;
import der.eingeweihte.newsportal.service.NewsService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
public class NewsController implements NewsOperations
{
    private final NewsService newsService;

    @Override
    public GetNewsPostResponse createNewsPost(CreateNewsRequest requestDto)
    {
        return newsService.createNewsPost(requestDto);
    }

    @Override
    public GetNewsPostResponse getNewsPost(String id)
    {
        return newsService.getNewsPost(id);
    }

    @Override
    public GetNewsListResponse getAllNewsPosts(int page, int size, String hasCategory, String postedBy)
    {
        return newsService.getAllNewsPosts(page, size, hasCategory, postedBy);
    }

    @Override
    public void updateNewsPost(String id, UpdateNewsRequest requestDto)
    {
        newsService.updateNewsPost(id, requestDto);
    }

    @Override
    public void deleteNewsPost(String id, WithAuthTokenRequest requestDto)
    {
        newsService.deleteNewsPost(id, requestDto);
    }
}
