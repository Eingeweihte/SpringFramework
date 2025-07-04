package der.eingeweihte.newsportal.controller;

import der.eingeweihte.newsportal.dto.news.request.CreateNewsRequest;
import der.eingeweihte.newsportal.dto.news.request.UpdateNewsRequest;
import der.eingeweihte.newsportal.dto.news.request.WithAuthTokenRequest;
import der.eingeweihte.newsportal.dto.news.response.GetNewsListResponse;
import der.eingeweihte.newsportal.dto.news.response.GetNewsPostResponse;
import der.eingeweihte.newsportal.service.NewsService;
import der.eingeweihte.newsportal.validation.annotation.EntityId;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.net.URI;

@RestController
@RequestMapping(path = "/api/v1/news")
@RequiredArgsConstructor
@Validated
public class NewsController
{
    private final NewsService newsService;

    @PostMapping(path = "/new", produces = { "application/hal+json" })
    public ResponseEntity<GetNewsPostResponse> createNewsPost(
        @RequestBody @Validated CreateNewsRequest requestDto
    )
    {
        var responseDto = newsService.createNewsPost(requestDto);
        var uri = URI.create(
            responseDto.getLink("self")
                .orElseThrow()
                .getHref()
        );

        return ResponseEntity.created(uri).body(responseDto);
    }

    @GetMapping(produces = { "application/hal+json" })
    public ResponseEntity<GetNewsPostResponse> getNewsPost(
        @RequestParam @EntityId String id
    )
    {
        var responseDto = newsService.getNewsPost(id);
        return ResponseEntity.ok(responseDto);
    }

    @GetMapping(path = "/list", produces = { "application/hal+json" })
    public ResponseEntity<GetNewsListResponse> getAllNewsPosts(
        @RequestParam(defaultValue = "1") int page,
        @RequestParam(defaultValue = "50") int size,
        @RequestParam(required = false) String hasCategory,
        @RequestParam(required = false) @EntityId(nullable = true) String postedBy
    )
    {
        var responseDto = newsService.getAllNewsPosts(page, size, hasCategory, postedBy);
        return ResponseEntity.ok(responseDto);
    }

    @PutMapping
    public ResponseEntity<?> updateNewsPost(
        @RequestParam @EntityId String id,
        @RequestBody @Validated UpdateNewsRequest requestDto
    )
    {
        newsService.updateNewsPost(id, requestDto);
        return ResponseEntity.noContent().build();
    }

    @DeleteMapping
    public ResponseEntity<?> deleteNewsPost(
        @RequestParam @EntityId String id,
        @RequestBody @Validated WithAuthTokenRequest requestDto
    )
    {
        newsService.deleteNewsPost(id, requestDto);
        return ResponseEntity.noContent().build();
    }
}
