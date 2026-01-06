    package com.dashboardmonitoring.security;


    import com.dashboardmonitoring.doamin.User;
    import com.dashboardmonitoring.feature.user.UserRepository;
    import lombok.RequiredArgsConstructor;
    import org.springframework.security.core.userdetails.UserDetails;
    import org.springframework.security.core.userdetails.UserDetailsService;
    import org.springframework.security.core.userdetails.UsernameNotFoundException;
    import org.springframework.stereotype.Service;


    @Service
    @RequiredArgsConstructor
    public class CustomUserDetailsService implements UserDetailsService {


        private final UserRepository userRepository;



        @Override
        public UserDetails loadUserByUsername(String userName) throws UsernameNotFoundException {

            // get the user from the database using the email or username
            User user = userRepository.findByUsername(userName)
                    .orElseThrow(() -> new UsernameNotFoundException("User not found"));


            // create a custom user details object and set the user object to the custom user details object
            CustomUserDetails customUserDetails = new CustomUserDetails();
            // set the user object to the custom user details object
            customUserDetails.setUser(user);

            return customUserDetails;
        }


    }
