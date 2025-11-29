package com.edstruments.multitenant.security;

import com.edstruments.multitenant.entity.Role;
import com.edstruments.multitenant.entity.SuperAdmin;
import com.edstruments.multitenant.entity.User;
import com.edstruments.multitenant.repository.SuperAdminRepository;
import com.edstruments.multitenant.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import java.util.Collection;
import java.util.Collections;

@Service
public class CustomUserDetailsService implements UserDetailsService {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private SuperAdminRepository superAdminRepository;

    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        SuperAdmin superAdmin = superAdminRepository.findByUsername(username).orElse(null);
        if (superAdmin != null) {
            return new org.springframework.security.core.userdetails.User(
                    superAdmin.getUsername(),
                    superAdmin.getPassword(),
                    Collections.singletonList(new SimpleGrantedAuthority("ROLE_SUPER_ADMIN")));
        }

        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new UsernameNotFoundException("User not found: " + username));

        return new org.springframework.security.core.userdetails.User(
                user.getUsername(),
                user.getPassword(),
                getAuthorities(user.getRole()));
    }

    private Collection<? extends GrantedAuthority> getAuthorities(Role role) {
        return Collections.singletonList(new SimpleGrantedAuthority("ROLE_" + role.name()));
    }
}
