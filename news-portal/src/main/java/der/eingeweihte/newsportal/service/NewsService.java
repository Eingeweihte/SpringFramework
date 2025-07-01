package der.eingeweihte.newsportal.service;

import der.eingeweihte.newsportal.dto.news.request.CreateNewsRequest;
import der.eingeweihte.newsportal.dto.news.request.UpdateNewsRequest;
import der.eingeweihte.newsportal.dto.news.request.WithAuthTokenRequest;
import der.eingeweihte.newsportal.dto.news.response.GetNewsListResponse;
import der.eingeweihte.newsportal.dto.news.response.GetNewsPostResponse;
import der.eingeweihte.newsportal.exception.EntityNotFoundException;

public interface NewsService
{
    GetNewsPostResponse createNewsPost(CreateNewsRequest requestDto) throws EntityNotFoundException;

    GetNewsPostResponse getNewsPost(String id) throws EntityNotFoundException;

    GetNewsListResponse getAllNewsPosts(int page, int size, String hasCategory, String postedBy)
        throws EntityNotFoundException;

    void updateNewsPost(String id, UpdateNewsRequest requestDto) throws EntityNotFoundException;

    void deleteNewsPost(String id, WithAuthTokenRequest requestDto) throws EntityNotFoundException;
}
