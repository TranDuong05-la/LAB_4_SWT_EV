package com.example.demo.entity;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.Pattern;
import lombok.Getter;
import lombok.Setter;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

import java.io.Serializable;
import java.util.Collection;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

@Entity // tự hiểu là bảng này sẽ đc generate xuống database
@Getter
@Setter

public class Account implements UserDetails {
    @Id // đánh dấu khóa main
    @GeneratedValue(strategy = GenerationType.IDENTITY)//id này sẽ tự generate khi thêm user
    long id;
    @NotEmpty(message = "Username cannot be empty")
    String username;

    @NotEmpty(message = "Password cannot be empty")
    String password;

    @Pattern(regexp = "^(0|\\+84)(\\s|\\.)?((3[2-9])|(5[689])|(7[06-9])|(8[1-689])|(9[0-46-9]))(\\d)(\\s|\\.)?(\\d{3})(\\s|\\.)?(\\d{3})$",
            message = "Phone number is invalid. Please use a valid Vietnamese phone number format.")
    String phone;

    @Email(message = "Email should be valid")
    String email;

    String driverLicense;

    String cccd;
    String role;
    // Thêm roles - Multiple roles cho một account
    @ElementCollection(fetch = FetchType.EAGER)
    @CollectionTable(name = "account_roles", joinColumns = @JoinColumn(name = "user_id"))
    @Enumerated(EnumType.STRING)
    @Column(name = "role")
    private Set<Role> roles = new HashSet<>();

    // Helper methods để quản lý roles
    public void addRole(Role role) {
        this.roles.add(role);
    }

    public void removeRole(Role role) {
        this.roles.remove(role);
    }

    public boolean hasRole(Role role) {
        return this.roles.contains(role);
    }

    // --- Added isDeleted field ---
    @Column(name = "is_deleted")
    boolean isDeleted = false; // Default to not deleted

    @OneToMany(mappedBy = "account")
    @JsonIgnore
    List<Bike> bikes;

    @OneToMany(mappedBy = "account")
    @JsonIgnore
    private List<Payment> payments;

    @Override
    public Collection<? extends GrantedAuthority> getAuthorities() {
        return List.of();
    }
    public String getRealUsername() {
        return this.username;
    }
    public String getUsername() {
        return this.getEmail();// muốn đăng nhập bằng j thì this.(get...)
    }
}
