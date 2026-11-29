package com.cinevault.cinevault_be.service;

import com.cinevault.cinevault_be.dtos.request.WatchedItemRequest;
import com.cinevault.cinevault_be.dtos.response.WatchedItemResponse;
import com.cinevault.cinevault_be.enums.WatchStatus;

import java.util.List;

public interface LibraryService {

    WatchedItemResponse upsertItem(String usernameOrEmail, WatchedItemRequest request);

    List<WatchedItemResponse> getUserLibrary(String usernameOrEmail, WatchStatus status);

    WatchedItemResponse getItemById(String usernameOrEmail, Long itemId);

    void removeItem(String usernameOrEmail, Long itemId);
}
