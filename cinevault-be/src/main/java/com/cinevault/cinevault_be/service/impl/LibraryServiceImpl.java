package com.cinevault.cinevault_be.service.impl;

import com.cinevault.cinevault_be.dtos.request.WatchedItemRequest;
import com.cinevault.cinevault_be.dtos.response.WatchedItemResponse;
import com.cinevault.cinevault_be.entity.Movie;
import com.cinevault.cinevault_be.entity.User;
import com.cinevault.cinevault_be.entity.WatchedItem;
import com.cinevault.cinevault_be.enums.WatchStatus;
import com.cinevault.cinevault_be.exceptions.ResourceNotFoundException;
import com.cinevault.cinevault_be.mapper.WatchedItemMapper;
import com.cinevault.cinevault_be.repository.MovieRepository;
import com.cinevault.cinevault_be.repository.UserRepository;
import com.cinevault.cinevault_be.repository.WatchedItemRepository;
import com.cinevault.cinevault_be.service.LibraryService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class LibraryServiceImpl implements LibraryService {

    private final WatchedItemRepository watchedItemRepository;
    private final UserRepository userRepository;
    private final MovieRepository movieRepository;
    private final WatchedItemMapper watchedItemMapper;

    @Override
    @Transactional
    public WatchedItemResponse upsertItem(String usernameOrEmail, WatchedItemRequest request) {
        User user = findActiveUser(usernameOrEmail);
        Movie movie = findActiveMovie(request.getMovieId());

        WatchedItem item = watchedItemRepository
                .findByUser_IdAndMovie_IdAndDeletedFalse(user.getId(), movie.getId())
                .map(existing -> {
                    watchedItemMapper.updateEntity(existing, request);
                    return existing;
                })
                .orElseGet(() -> watchedItemMapper.toEntity(request, user, movie));

        WatchedItem saved = watchedItemRepository.save(item);
        recalculateMovieAverageRating(movie);
        return watchedItemMapper.toResponse(saved);
    }

    @Override
    public List<WatchedItemResponse> getUserLibrary(String usernameOrEmail, WatchStatus status) {
        User user = findActiveUser(usernameOrEmail);
        List<WatchedItem> items = status != null
                ? watchedItemRepository.findByUser_IdAndStatusAndDeletedFalse(user.getId(), status)
                : watchedItemRepository.findByUser_IdAndDeletedFalse(user.getId());

        return items.stream()
                .map(watchedItemMapper::toResponse)
                .toList();
    }

    @Override
    public WatchedItemResponse getItemById(String usernameOrEmail, Long itemId) {
        User user = findActiveUser(usernameOrEmail);
        WatchedItem item = watchedItemRepository.findByUser_IdAndDeletedFalse(user.getId()).stream()
                .filter(i -> i.getId().equals(itemId))
                .findFirst()
                .orElseThrow(() -> new ResourceNotFoundException("Kütüphane kaydı bulunamadı: id=" + itemId));

        return watchedItemMapper.toResponse(item);
    }

    @Override
    @Transactional
    public void removeItem(String usernameOrEmail, Long itemId) {
        User user = findActiveUser(usernameOrEmail);
        WatchedItem item = watchedItemRepository.findByUser_IdAndDeletedFalse(user.getId()).stream()
                .filter(i -> i.getId().equals(itemId))
                .findFirst()
                .orElseThrow(() -> new ResourceNotFoundException("Kütüphane kaydı bulunamadı: id=" + itemId));

        Movie movie = item.getMovie();
        item.setDeleted(true);
        watchedItemRepository.save(item);

        if (movie != null) {
            recalculateMovieAverageRating(movie);
        }
    }

    private void recalculateMovieAverageRating(Movie movie) {
        List<Double> ratings = watchedItemRepository.findAll().stream()
                .filter(i -> !i.isDeleted()
                        && i.getMovie() != null
                        && i.getMovie().getId().equals(movie.getId())
                        && i.getMyRating() != null)
                .map(WatchedItem::getMyRating)
                .toList();

        if (ratings.isEmpty()) {
            movie.setAverageRating(null);
        } else {
            double avg = ratings.stream().mapToDouble(Double::doubleValue).average().orElse(0.0);
            double rounded = BigDecimal.valueOf(avg)
                    .setScale(1, RoundingMode.HALF_UP)
                    .doubleValue();
            movie.setAverageRating(rounded);
        }
        movieRepository.save(movie);
    }

    private User findActiveUser(String usernameOrEmail) {
        return userRepository.findByUsername(usernameOrEmail)
                .filter(u -> !u.isDeleted())
                .or(() -> userRepository.findByEmail(usernameOrEmail).filter(u -> !u.isDeleted()))
                .orElseThrow(() -> new ResourceNotFoundException("Kullanıcı bulunamadı: " + usernameOrEmail));
    }

    private Movie findActiveMovie(Long movieId) {
        return movieRepository.findById(movieId)
                .filter(movie -> !movie.isDeleted())
                .orElseThrow(() -> new ResourceNotFoundException("Film bulunamadı: id=" + movieId));
    }
}