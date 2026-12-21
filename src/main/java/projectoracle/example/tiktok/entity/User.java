
package projectoracle.example.tiktok.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "USERS")
public class User {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "USER_ID")
    private Long userId;

    @Column(name = "USERNAME", nullable = false, unique = true)
    private String username;

    @Column(name = "EMAIL", nullable = false, unique = true)
    private String email;

    @Column(name = "PASSWORD_HASH", nullable = false)
    private String passwordHash;

    @Column(name = "FULL_NAME")
    private String fullName;

    // CLOB: សម្រាប់អត្ថបទ
    @Lob
    @Column(name = "BIO", columnDefinition = "CLOB")
    private String bio;
    @Column(name = "IS_ADMIN", nullable = false)
    private Integer isAdmin = 0;

    // PROFILE_IMAGE ជា BFILE
    // មិន map ជា byte[] ឬ @Lob ក្នុង JPA ទេ។
    // យើងនឹងប្រើ JDBC ដើម្បីអាន BFILE ដោយឡែក។

    @Column(name = "PROFILE_IMAGE_TYPE")
    private String profileImageType;

    @Column(name = "CREATED_AT", updatable = false)
    private LocalDateTime createdAt;

    @Column(name = "STATUS")
    private String status;
    @Column(name="ROLE")
    private String role;

    @PrePersist
    public void onCreate() {
        if (createdAt == null) {
            createdAt = LocalDateTime.now();
        }

        if (status == null) {
            status = "ACTIVE";
        }
        if (isAdmin == null) {
          isAdmin = 0;
           }
    }

    public Long getUserId() {
        return userId;
    }

    public void setUserId(Long userId) {
        this.userId = userId;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getPasswordHash() {
        return passwordHash;
    }

    public void setPasswordHash(String passwordHash) {
        this.passwordHash = passwordHash;
    }

    public String getFullName() {
        return fullName;
    }

    public void setFullName(String fullName) {
        this.fullName = fullName;
    }

    public String getBio() {
        return bio;
    }

    public void setBio(String bio) {
        this.bio = bio;
    }

    public String getProfileImageType() {
        return profileImageType;
    }

    public void setProfileImageType(String profileImageType) {
        this.profileImageType = profileImageType;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }
    public String getRole() {
    return role;
}

public void setRole(String role) {
    this.role = role;
}
public Integer getIsAdmin() {
    return isAdmin;
}

public void setIsAdmin(Integer isAdmin) {
    this.isAdmin = isAdmin;
}
}