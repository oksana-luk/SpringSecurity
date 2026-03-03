package com.example.demo.user;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class MyUserDetailsService {    
    @Autowired
    UserStorage userRepository;
    
    // @Override
    // public UserDetails loadUserByUsername(String email) {
    //     User user = userRepository.findByEmail(email);
    //     if (Objects.isNull(user)) {
    //         throw new UserNotFoundException("No user found with username " + email);
    //     }

    //     // boolean enabled = true;
    //     // boolean accountNonExpired = true;
    //     // boolean credentialsNonExpired = true;
    //     // boolean accountNonLocked = true;

    //     return (UserDetails) org.springframework.security.core.userdetails.User
    //         .withUsername(user.getEmail())
    //         .password(user.getPassword())
    //         .authorities(getAuthorities(user.getRoles()))
    //         .build();
    // }

    // private Collection<? extends GrantedAuthority> getAuthorities(Set<Role> roles) {
    //     return roles.stream()
    //             .map(role -> new SimpleGrantedAuthority("ROLE_" + role.name()))
    //             .toList();
    // }
}
