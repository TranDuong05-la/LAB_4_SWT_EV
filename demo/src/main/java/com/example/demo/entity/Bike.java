package com.example.demo.entity;

import com.fasterxml.jackson.annotation.JsonIgnore;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

@Entity
@Getter
@Setter
public class Bike {
    @Id
        @GeneratedValue(strategy = GenerationType.IDENTITY)
    long id;

    String name;
    String description;
//   1 xe thif dc tạo bởi 1 Accpount
    @ManyToOne
//        lưu khóa ngoại
    @JoinColumn(name = "account_id")
    @JsonIgnore // chi tra ve account
    Account account;
}
