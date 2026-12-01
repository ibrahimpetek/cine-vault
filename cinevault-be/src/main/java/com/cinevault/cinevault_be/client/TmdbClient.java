package com.cinevault.cinevault_be.client;

import com.cinevault.cinevault_be.config.TmdbProperties;
import com.cinevault.cinevault_be.exceptions.ExternalServiceException;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.client.JdkClientHttpRequestFactory;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestClientResponseException;

import java.net.http.HttpClient;
import java.time.Duration;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Slf4j
@Component
public class TmdbClient {

    private final TmdbProperties properties;
    private final RestClient restClient;

    public TmdbClient(TmdbProperties properties) {
        this.properties = properties;

        HttpClient httpClient = HttpClient.newBuilder()
                .connectTimeout(Duration.ofSeconds(3))
                .build();
        JdkClientHttpRequestFactory requestFactory = new JdkClientHttpRequestFactory(httpClient);
        requestFactory.setReadTimeout(Duration.ofSeconds(5));

        this.restClient = RestClient.builder()
                .baseUrl(properties.getBaseUrl())
                .requestFactory(requestFactory)
                .build();
    }

    public SearchPayload searchMovies(String query, int page) {
        Map<String, Object> params = new LinkedHashMap<>();
        params.put("query", query);
        params.put("page", page);
        params.put("language", properties.getLanguage());
        return get("/search/movie", params, SearchPayload.class);
    }

    private <T> T get(String path, Map<String, Object> queryParams, Class<T> type) {
        boolean useBearer = hasText(properties.getReadAccessToken());
        if (!useBearer && !hasText(properties.getApiKey())) {
            throw new ExternalServiceException(
                    "TMDB yapılandırılmamış: TMDB_API_KEY veya TMDB_READ_ACCESS_TOKEN tanımlayın");
        }

        Map<String, Object> params = new LinkedHashMap<>(queryParams);
        if (!useBearer) {
            params.put("api_key", properties.getApiKey());
        }

        try {
            T body = restClient.get()
                    .uri(builder -> {
                        builder.path(path);
                        params.keySet().forEach(name -> builder.queryParam(name, "{" + name + "}"));
                        return builder.build(params);
                    })
                    .headers(headers -> {
                        if (useBearer) {
                            headers.setBearerAuth(properties.getReadAccessToken());
                        }
                    })
                    .retrieve()
                    .body(type);

            if (body == null) {
                throw new ExternalServiceException("TMDB boş yanıt döndürdü");
            }
            return body;

        } catch (RestClientResponseException ex) {
            int status = ex.getStatusCode().value();
            log.warn("TMDB isteği başarısız: HTTP {}", status);
            if (status == 401) {
                throw new ExternalServiceException("TMDB anahtarı geçersiz");
            }
            throw new ExternalServiceException("TMDB servisi şu an yanıt vermiyor");
        } catch (RestClientException ex) {
            log.warn("TMDB isteği başarısız: {}", ex.getClass().getSimpleName());
            throw new ExternalServiceException("TMDB servisine ulaşılamadı");
        }
    }

    private boolean hasText(String value) {
        return value != null && !value.isBlank();
    }

    @JsonIgnoreProperties(ignoreUnknown = true)
    public record SearchPayload(
            Integer page,
            List<MoviePayload> results,
            @JsonProperty("total_pages") Integer totalPages,
            @JsonProperty("total_results") Long totalResults
    ) {
    }

    @JsonIgnoreProperties(ignoreUnknown = true)
    public record MoviePayload(
            Long id,
            String title,
            @JsonProperty("original_title") String originalTitle,
            String overview,
            @JsonProperty("release_date") String releaseDate,
            @JsonProperty("poster_path") String posterPath,
            @JsonProperty("vote_average") Double voteAverage
    ) {
    }
}