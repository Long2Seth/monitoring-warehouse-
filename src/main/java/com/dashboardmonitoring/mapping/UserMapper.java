package com.dashboardmonitoring.mapping;


import com.dashboardmonitoring.doamin.Role;
import com.dashboardmonitoring.doamin.User;
import com.dashboardmonitoring.feature.user.dto.UserRequest;
import com.dashboardmonitoring.feature.user.dto.UserResponse;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.Named;

@Mapper(componentModel = "spring")
public interface UserMapper {

    User userToUserRequest(UserRequest request);

    UserResponse userToUserResponse(User user);

    @Named("roleToString")
    default String roleToString(Role role) {
        return role != null ? role.getName() : null;
    }

}
