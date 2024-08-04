package com.chendev.nearbite.service;

import com.chendev.nearbite.dto.request.MenuItemRequest;
import com.chendev.nearbite.dto.response.MenuItemResponse;
import com.chendev.nearbite.exception.BadRequestException;
import com.chendev.nearbite.exception.ConflictException;
import com.chendev.nearbite.exception.ForbiddenException;
import com.chendev.nearbite.exception.ResourceNotFoundException;
import com.chendev.nearbite.entity.MenuItem;
import com.chendev.nearbite.entity.Restaurant;
import com.chendev.nearbite.repository.MenuItemRepository;
import com.chendev.nearbite.repository.RestaurantRepository;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class MenuService {

    private final MenuItemRepository menuItemRepository;
    private final RestaurantRepository restaurantRepository;

    public MenuService(MenuItemRepository menuItemRepository, RestaurantRepository restaurantRepository) {
        this.menuItemRepository = menuItemRepository;
        this.restaurantRepository = restaurantRepository;
    }

    @Transactional(readOnly = true)
    public List<MenuItemResponse> getMenuByRestaurant(Long restaurantId) {
        return menuItemRepository.findByRestaurantId(restaurantId)
                .stream()
                .map(MenuItemResponse::from)
                .toList();
    }

    @Transactional
    public MenuItemResponse addMenuItem(MenuItemRequest request, Long ownerId) {
        if (request.getRestaurantId() == null) {
            throw new BadRequestException("Restaurant ID is required");
        }

        Restaurant restaurant = restaurantRepository.findById(request.getRestaurantId())
                .orElseThrow(() -> new ResourceNotFoundException("Restaurant not found"));

        if (restaurant.getOwner() == null || !restaurant.getOwner().getId().equals(ownerId)) {
            throw new ForbiddenException("Not your restaurant");
        }

        MenuItem item = new MenuItem();
        applyFields(item, request);
        item.setRestaurant(restaurant);

        return MenuItemResponse.from(menuItemRepository.save(item));
    }

    @Transactional
    public MenuItemResponse updateMenuItem(Long itemId, MenuItemRequest request, Long ownerId) {
        MenuItem item = findItemAndCheckOwnership(itemId, ownerId);
        applyFields(item, request);
        return MenuItemResponse.from(menuItemRepository.save(item));
    }

    @Transactional
    public void deleteMenuItem(Long itemId, Long ownerId) {
        MenuItem item = findItemAndCheckOwnership(itemId, ownerId);

        try {
            menuItemRepository.delete(item);
            menuItemRepository.flush();
        } catch (DataIntegrityViolationException ex) {
            throw new ConflictException("Cannot delete menu item that has been ordered");
        }
    }

    private MenuItem findItemAndCheckOwnership(Long itemId, Long ownerId) {
        MenuItem item = menuItemRepository.findById(itemId)
                .orElseThrow(() -> new ResourceNotFoundException("Menu item not found with id: " + itemId));

        if (item.getRestaurant().getOwner() == null ||
                !item.getRestaurant().getOwner().getId().equals(ownerId)) {
            throw new ForbiddenException("Not your restaurant");
        }

        return item;
    }

    private void applyFields(MenuItem item, MenuItemRequest request) {
        item.setName(request.getName());
        item.setDescription(request.getDescription());
        item.setPrice(request.getPrice());
        item.setImgUrl(request.getImgUrl());
        item.setAvailable(request.isAvailable());
    }
}