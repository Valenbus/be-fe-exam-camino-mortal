package com.caminomortal.auth.security;

import com.caminomortal.auth.domain.UserAccount;
import com.caminomortal.auth.repository.UserAccountRepository;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import java.util.Collections;

/**
 * Adapta las cuentas de usuario de la base de datos al modelo de seguridad de
 * Spring. Lo usa el filtro JWT para reconstruir el usuario autenticado a partir del
 * token.
 */
@Service
public class AppUserDetailsService implements UserDetailsService {

    private final UserAccountRepository repository;

    public AppUserDetailsService(UserAccountRepository repository) {
        this.repository = repository;
    }

    @Override
    public UserDetails loadUserByUsername(String username) {
        UserAccount user = repository.findByUsername(username)
                .orElseThrow(() -> new UsernameNotFoundException("Usuario no encontrado: " + username));
        return new User(user.getUsername(), user.getPasswordHash(), Collections.emptyList());
    }
}
