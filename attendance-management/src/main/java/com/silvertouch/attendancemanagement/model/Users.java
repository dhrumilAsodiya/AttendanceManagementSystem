package com.silvertouch.attendancemanagement.model;

import com.silvertouch.attendancemanagement.utils.AuthMethods;
import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import org.hibernate.annotations.UuidGenerator;
import org.springframework.validation.annotation.Validated;

import java.time.Instant;
import java.util.UUID;
@Entity
@Table(name = "app_users")
public class Users {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(columnDefinition = "uuid", updatable = false, nullable = false)
    private UUID id;

    public UUID getId() {
        return id;
    }

    public void setId(UUID id) {
        this.id = id;
    }

    @Column(nullable = false, length = 100)
    private String name;

    @Column(nullable = false, length = 250, unique = true)
    private String email;

    @Column(nullable = false, length = 250)
    private String password;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "role_id", nullable = false)
    private Roles role;

    @Column(name = "last_logout")
    private Instant lastLogoutTime;


    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public Roles getRole() {
        return role;
    }

    public void setRole(Roles role) {
        this.role = role;
    }

    public Instant getLastLogoutTime() {
        return lastLogoutTime;
    }

    public void setLastLogoutTime(Instant lastLogoutTime) {
        this.lastLogoutTime = lastLogoutTime;
    }

}
