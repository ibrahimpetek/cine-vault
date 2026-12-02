package com.cinevault.cinevault_be.config;

import lombok.Getter;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

@Getter
@Setter
@Component
@ConfigurationProperties(prefix = "app.tmdb")
public class TmdbProperties {

    private String apiKey = "";
    private String readAccessToken = "";
    private String baseUrl = "https://api.themoviedb.org/3";
    private String language = "tr-TR";
    private String imageBaseUrl = "https://image.tmdb.org/t/p/w500";
    private String backdropBaseUrl = "https://image.tmdb.org/t/p/w1280";
}