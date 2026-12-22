package com.ecotrack.service;

import com.ecotrack.exception.BusinessException;
import com.ecotrack.exception.ResourceNotFoundException;
import com.ecotrack.model.entity.User;
import com.ecotrack.model.entity.Zone;
import com.ecotrack.model.enums.Role;
import com.ecotrack.repository.UserRepository;
import com.ecotrack.repository.ZoneRepository;
import com.ecotrack.util.Check;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class UserService {
    private final UserRepository users;
    private final ZoneRepository zones;
    private final PasswordEncoder encoder;

    public UserService(UserRepository users, ZoneRepository zones, PasswordEncoder encoder) {
        this.users = users;
        this.zones = zones;
        this.encoder = encoder;
    }

    @Transactional
    public User registerCitizen(String username, String password, String confirm, String fullName, String email) {
        Check.that(password != null && password.equals(confirm), "Passwords do not match");
        return create(username, password, fullName, email, Role.CITIZEN, null);
    }

    /** Privileged roles are created only by administrators (or the development seeder). */
    @Transactional
    public User create(String username, String password, String fullName, String email, Role role, Long zoneId) {
        String u = Check.text(username, "Username", 50);
        Check.that(u.matches("[A-Za-z0-9._-]+"), "Username may contain letters, digits, '.', '_' and '-' only");
        Check.that(password != null && password.length() >= 8, "Password must be at least 8 characters");
        Check.that(!users.existsByUsername(u), "Username already taken");
        Check.that(role != null, "Role is required");
        String mail = email == null || email.isBlank() ? null : email.trim();
        Check.that(mail == null || (mail.contains("@") && mail.length() <= 120), "Invalid email address");
        User user = new User();
        user.username = u;
        user.passwordHash = encoder.encode(password);
        user.fullName = Check.text(fullName, "Full name", 100);
        user.email = mail;
        user.role = role;
        if (zoneId != null) {
            Zone z = zones.findById(zoneId).orElseThrow(() -> new ResourceNotFoundException("Zone", zoneId));
            user.zone = z;
        }
        return users.save(user);
    }

    @Transactional
    public void setEnabled(Long id, boolean enabled, String actingUsername) {
        User u = users.findById(id).orElseThrow(() -> new ResourceNotFoundException("User", id));
        if (!enabled && u.username.equals(actingUsername)) throw new BusinessException("You cannot disable your own account");
        u.enabled = enabled;
        users.save(u);
    }

    public User byUsername(String username) {
        return users.findByUsername(username).orElseThrow(() -> new ResourceNotFoundException("User", username));
    }

    public List<User> all() { return users.findAllByOrderByRoleAscUsernameAsc(); }
    public List<User> activeByRole(Role role) { return users.findByRoleAndEnabledTrue(role); }
}
