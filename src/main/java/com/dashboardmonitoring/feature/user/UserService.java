package com.dashboardmonitoring.feature.user;

import com.dashboardmonitoring.feature.user.dto.UserRequest;
import com.dashboardmonitoring.feature.user.dto.UserResponse;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface UserService {

    void  createUser(UserRequest userRequest);

    Page<UserResponse> getUsers(int page, int size);

}
