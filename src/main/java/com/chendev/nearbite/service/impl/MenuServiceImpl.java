package com.chendev.nearbite.service.impl;

import com.chendev.nearbite.dto.MenuItemDto;
import com.chendev.nearbite.exception.ResourceNotFoundException;
import com.chendev.nearbite.entity.MenuItem;
import com.chendev.nearbite.entity.Restaurant;
import com.chendev.nearbite.repository.MenuItemRepository;
import com.chendev.nearbite.repository.RestaurantRepository;
import com.chendev.nearbite.service.MenuService;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class MenuServiceImpl implements MenuService {

    private final MenuItemRepository menuItemRepository;
    private final RestaurantRepository restaurantRepository;

    public MenuServiceImpl(MenuItemRepository menuItemRepository, RestaurantRepository restaurantRepository) {
        this.menuItemRepository = menuItemRepository;
        this.restaurantRepository = restaurantRepository;
    }

    @Override
    public List<MenuItemDto> getMenuByRestaurant(Long restaurantId) {
        return menuItemRepository.findByRestaurantId(restaurantId)
                .stream()
                .map(MenuItemDto::fromEntity)
                .collect(Collectors.toList());
    }

    @Override
    public MenuItemDto addMenuItem(MenuItemDto dto, Long ownerId) {
        Restaurant restaurant = getRestaurantAndCheckOwner(dto.getRestaurantId(), ownerId);

        MenuItem item = new MenuItem();
        item.setName(dto.getName());
        item.setDescription(dto.getDescription());
        item.setPrice(dto.getPrice());
        item.setImgUrl(dto.getImgUrl());
        item.setAvailable(dto.isAvailable());
        item.setRestaurant(restaurant);
        return MenuItemDto.fromEntity(menuItemRepository.save(item));
    }

    @Override
    public MenuItemDto updateMenuItem(Long itemId, MenuItemDto dto, Long ownerId) {
        MenuItem item = menuItemRepository.findById(itemId)
                .orElseThrow(() -> new ResourceNotFoundException("Menu item not found with id: " + itemId));

        // make sure the owner actually owns this restaurant
        if (!item.getRestaurant().getOwner().getId().equals(ownerId)) {
            throw new RuntimeException("Not your restaurant");
        }

        item.setName(dto.getName());
        item.setDescription(dto.getDescription());
        item.setPrice(dto.getPrice());
        item.setImgUrl(dto.getImgUrl());
        item.setAvailable(dto.isAvailable());
        return MenuItemDto.fromEntity(menuItemRepository.save(item));
    }

    @Override
    public void deleteMenuItem(Long itemId, Long ownerId) {
        MenuItem item = menuItemRepository.findById(itemId)
                .orElseThrow(() -> new ResourceNotFoundException("Menu item not found with id: " + itemId));

        if (!item.getRestaurant().getOwner().getId().equals(ownerId)) {
            throw new RuntimeException("Not your restaurant");
        }

        menuItemRepository.delete(item);
    }

    private Restaurant getRestaurantAndCheckOwner(Long restaurantId, Long ownerId) {
        Restaurant restaurant = restaurantRepository.findById(restaurantId)
                .orElseThrow(() -> new ResourceNotFoundException("Restaurant not found with id: " + restaurantId));

        if (!restaurant.getOwner().getId().equals(ownerId)) {
            throw new RuntimeException("Not your restaurant");
        }

        return restaurant;
    }
}