package com.dashboardmonitoring.feature.user;


import com.dashboardmonitoring.feature.user.dto.UserRequest;
import com.dashboardmonitoring.feature.user.dto.UserResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/v1/users")
public class UserController {

    private final UserService userService;

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public void createUser(@RequestBody UserRequest userRequest) {
        userService.createUser(userRequest);
    }


    @GetMapping
    @ResponseStatus(HttpStatus.OK)
    @PreAuthorize("hasRole('ADMIN')")
    public Page<UserResponse> getUser ( @RequestParam(defaultValue = "0" ) int page,
                                        @RequestParam(defaultValue = "5") int size) {
        return userService.getUsers(page, size);
    }

}
