package com.example.demo.service;

import com.example.demo.dto.UserWithOrdersCache;
import com.example.demo.model.Orders;
import com.example.demo.model.User;
import com.example.demo.respository.UserRepo;
import lombok.RequiredArgsConstructor;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

import java.time.LocalTime;
import java.util.List;
import java.util.concurrent.CompletableFuture;

@Service
@RequiredArgsConstructor
public class UserService {

    private final UserRepo userRepo;
    private final UserCacheService userCacheService;

    @Async
    public CompletableFuture<String> getUser() {

        System.out.println(
                LocalTime.now() +
                        " Worker: " +
                        Thread.currentThread().getName()
        );
        try {
            Thread.sleep(10000);
        } catch (InterruptedException e) {
            throw new RuntimeException(e);
        }

        return CompletableFuture.completedFuture("User Loaded");
    }

    public void deleteCascade(){
        User user = userRepo.findById(1L).get();
        userRepo.delete(user);
    }

    public String nPlus1() {

        List<UserWithOrdersCache> users =
                userCacheService.getUsersWithOrders();

        for (UserWithOrdersCache user : users) {

            System.out.println(user.name());

            for (String product : user.products()) {
                System.out.println(product);
            }

            System.out.println();
        }

        return "Done";
    }
}