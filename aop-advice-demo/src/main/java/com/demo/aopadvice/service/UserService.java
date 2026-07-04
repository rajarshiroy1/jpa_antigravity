package com.demo.aopadvice.service;

import com.demo.aopadvice.annotation.LogExecutionTime;
import com.demo.aopadvice.dto.UserDto;
import com.demo.aopadvice.exception.UserNotFoundException;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;

@Service
public class UserService {
    private final Map<Long, UserDto> userDatabase = new ConcurrentHashMap<>();
    private final AtomicLong idGenerator = new AtomicLong(1);

    public UserService() {
        // Seed some initial data
        createUser(new UserDto(null, "Alice Johnson", "alice@example.com", 25));
        createUser(new UserDto(null, "Bob Smith", "bob@example.com", 30));
    }

    public List<UserDto> getAllUsers() {
        return new ArrayList<>(userDatabase.values());
    }

    public UserDto getUserById(Long id) {
        UserDto user = userDatabase.get(id);
        if (user == null) {
            throw new UserNotFoundException("User not found with ID: " + id);
        }
        return user;
    }

    public UserDto createUser(UserDto userDto) {
        Long id = idGenerator.getAndIncrement();
        userDto.setId(id);
        userDatabase.put(id, userDto);
        return userDto;
    }

    @LogExecutionTime
    public UserDto getSlowUserInfo(Long id) {
        UserDto user = getUserById(id);
        try {
            // Simulate a slow database or external API call
            Thread.sleep(800);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
        return user;
    }
}
