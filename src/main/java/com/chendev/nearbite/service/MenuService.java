package com.chendev.nearbite.service;

import com.chendev.nearbite.dto.MenuItemDto;

import java.util.List;

public interface MenuService {

    List<MenuItemDto> getMenuByRestaurant(Long restaurantId);

    MenuItemDto addMenuItem(MenuItemDto dto, Long ownerId);

    MenuItemDto updateMenuItem(Long itemId, MenuItemDto dto, Long ownerId);

    void deleteMenuItem(Long itemId, Long ownerId);
}