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
import java.util.List;

@Entity // tự hiểu là bảng này sẽ đc generate xuống database
@Getter
@Setter

public class Account implements UserDetails {
    @Id // đánh dấu khóa main
            @GeneratedValue(strategy = GenerationType.IDENTITY)//id này sẽ tự generate khi thêm user
    long id;
    @NotEmpty(message = "UserName not empty")
    String username;
    @Email
    String email;
    String gender;
    @NotEmpty(message = "password not empty")
    String password;
    @Pattern(regexp = "^(03|05|07|08|09|012|016|018|019)[0-9]{8}$",
            message = "Phone invalid")
    String phone;
//    account vs role j
    @Override
    public Collection<? extends GrantedAuthority> getAuthorities() {
        return List.of();
    }
    public String getUsername() {
        return this.getEmail();// muốn đăng nhập bằng j thì this.(get...)
    }

//    1 account có thể tạo ra nhiều chiếc xe
    @OneToMany(mappedBy = "account")
        @JsonIgnore
    List<Bike> bikes;
}
