package com.example.shopproject.services;


import com.example.shopproject.dto.UserCreateDTO;
import com.example.shopproject.dto.UserDTO;
import com.example.shopproject.models.Basket;
import com.example.shopproject.models.Role;
import com.example.shopproject.models.User;
import com.example.shopproject.repositories.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;


@Service
@RequiredArgsConstructor
public class UserService implements UserDetailsService {
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    @Override
    public UserDTO loadUserByUsername(String username) throws UsernameNotFoundException {
        return userRepository.findByUsername(username)
                .map(UserDTO::new)
                .orElseThrow(() -> new UsernameNotFoundException("Не найден: " + username));
    }

    public void createUser(UserCreateDTO dto) {
        User user = new User();
        user.setUsername(dto.getUsername());
        user.setPassword(passwordEncoder.encode(dto.getPassword()));
        user.setEmail(dto.getEmail());
        user.setRole(Role.USER);
        user.setBasket(new Basket());

        userRepository.save(user);
    }
}
