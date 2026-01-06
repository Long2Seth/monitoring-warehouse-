package com.dashboardmonitoring.feature.user;


import com.dashboardmonitoring.doamin.User;
import com.dashboardmonitoring.feature.user.dto.UserRequest;
import com.dashboardmonitoring.feature.user.dto.UserResponse;
import com.dashboardmonitoring.mapping.UserMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class UserServiceImpl implements UserService {

    private final UserRepository userRepository;
    private final UserMapper userMapper;

    @Override
    public void createUser(UserRequest userRequest) {

        User user = userMapper.userToUserRequest(userRequest);
        user.setUuid(UUID.randomUUID().toString());

        userRepository.save(user);

    }

    @Override
    public Page<UserResponse> getUsers(int page, int size) {

        Sort sortByDatedAt = Sort.by(Sort.Direction.DESC, "createdAt");

        Pageable pageable = PageRequest.of(page, size, sortByDatedAt);

        Page<User> users = userRepository.findAll(pageable);

        return users.map(userMapper::userToUserResponse);

    }

}
