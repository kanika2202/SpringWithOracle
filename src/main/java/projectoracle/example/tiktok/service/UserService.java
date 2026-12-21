
package projectoracle.example.tiktok.service;

import projectoracle.example.tiktok.entity.User;
import projectoracle.example.tiktok.dto.UserRequest;
import projectoracle.example.tiktok.Repository.UserRepository;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.List;

@Service
public class UserService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public UserService(
            UserRepository userRepository,
            PasswordEncoder passwordEncoder) {

        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    // CREATE USER / REGISTER
    @Transactional
    public User createUser(UserRequest request) {

        // Validate required fields
        if (request.getFullName() == null
                || request.getFullName().isBlank()) {
            throw new RuntimeException("Full name is required");
        }

        if (request.getUsername() == null
                || request.getUsername().isBlank()) {
            throw new RuntimeException("Username is required");
        }

        if (request.getEmail() == null
                || request.getEmail().isBlank()) {
            throw new RuntimeException("Email is required");
        }

        if (request.getPassword() == null
                || request.getPassword().length() < 8) {
            throw new RuntimeException(
                    "Password must be at least 8 characters"
            );
        }

        String username = request.getUsername().trim();
        String email = request.getEmail().trim().toLowerCase();

        // Check duplicate username
        if (userRepository.existsByUsername(username)) {
            throw new RuntimeException(
                    "Username already exists"
            );
        }

        // Check duplicate email
        if (userRepository.existsByEmail(email)) {
            throw new RuntimeException(
                    "Email already exists"
            );
        }

        // Create new user
        User user = new User();

        user.setFullName(request.getFullName().trim());
        user.setUsername(username);
        user.setEmail(email);

        // Hash password
        user.setPasswordHash(
                passwordEncoder.encode(request.getPassword())
        );

        user.setBio(request.getBio());

 user.setRole("USER");
user.setStatus("ACTIVE");

        return userRepository.save(user);
    }

    // GET ALL USERS
    public List<User> getAllUsers() {

        return userRepository.findAll();
    }

    // GET USER BY ID
    public User getUserById(Long id) {

        return userRepository.findById(id)
                .orElseThrow(() ->
                        new RuntimeException("User not found")
                );
    }

    // UPDATE USER
    @Transactional
    public User updateUser(Long id, UserRequest request) {

        User user = getUserById(id);

        // Update username
        if (request.getUsername() != null
                && !request.getUsername().isBlank()) {

            String username = request.getUsername().trim();

            if (!username.equals(user.getUsername())
                    && userRepository.existsByUsername(username)) {

                throw new RuntimeException(
                        "Username already exists"
                );
            }

            user.setUsername(username);
        }

        // Update email
        if (request.getEmail() != null
                && !request.getEmail().isBlank()) {

            String email = request.getEmail()
                    .trim().toLowerCase();

            if (!email.equalsIgnoreCase(user.getEmail())
                    && userRepository.existsByEmail(email)) {

                throw new RuntimeException(
                        "Email already exists"
                );
            }

            user.setEmail(email);
        }

        // Update full name
        if (request.getFullName() != null) {
            user.setFullName(request.getFullName().trim());
        }

        // Update bio
        if (request.getBio() != null) {
            user.setBio(request.getBio());
        }

        // Update password
        if (request.getPassword() != null
                && !request.getPassword().isBlank()) {

            if (request.getPassword().length() < 8) {
                throw new RuntimeException(
                        "Password must be at least 8 characters"
                );
            }

            user.setPasswordHash(
                    passwordEncoder.encode(request.getPassword())
            );
        }

        // Do not allow changing role through this method
        return userRepository.save(user);
    }

    // DELETE USER
    @Transactional
    public void deleteUser(Long id) {

        User user = getUserById(id);

        userRepository.delete(user);
    }
}
