package com.caminomortal.auth.security;

import com.caminomortal.auth.domain.UserAccount;
import com.caminomortal.auth.repository.UserAccountRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UsernameNotFoundException;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class AppUserDetailsServiceTest {

    @Mock
    private UserAccountRepository repository;

    @Test
    void loadsExistingUser() {
        when(repository.findByUsername("valentina"))
                .thenReturn(Optional.of(new UserAccount("valentina", "hash")));

        UserDetails details = new AppUserDetailsService(repository).loadUserByUsername("valentina");

        assertThat(details.getUsername()).isEqualTo("valentina");
        assertThat(details.getPassword()).isEqualTo("hash");
    }

    @Test
    void throwsWhenUserNotFound() {
        when(repository.findByUsername("fantasma")).thenReturn(Optional.empty());

        assertThatThrownBy(() -> new AppUserDetailsService(repository).loadUserByUsername("fantasma"))
                .isInstanceOf(UsernameNotFoundException.class);
    }
}
