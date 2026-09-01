package com.example.demo.service;

import com.example.demo.dto.UserWithOrdersCache;
import com.example.demo.model.Orders;
import com.example.demo.model.User;
import com.example.demo.respository.UserRepo;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class UserCacheService {

    private final UserRepo userRepo;

    public UserCacheService(UserRepo userRepo) {
        this.userRepo = userRepo;
    }

    @Cacheable(value = "usersWithOrders")
    public List<UserWithOrdersCache> getUsersWithOrders() {

        System.out.println("========== DATABASE HIT ==========");
        return userRepo.findAllWithOrders()
                .stream()
                .map(user -> new UserWithOrdersCache(
                        user.getId(),
                        user.getName(),
                        user.getOrders()
                                .stream()
                                .map(Orders::getProductName)
                                .collect(Collectors.toList())
                ))
                .collect(Collectors.toList());
    }
}