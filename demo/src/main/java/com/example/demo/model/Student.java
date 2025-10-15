package com.example.demo.model;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import lombok.Getter;
import lombok.NonNull;

//@Getter
public class Student {
//    request
    public int id;
    @NotNull (message = "Name can not be null! ")
    public String name;

    @Pattern(regexp = "SE\\d{6}", message = "You must follow format: SExxxxxx")
    public String code;
}
// ORM(object Relationship mapping)-> tự động xử lí, mỗi framework khác nhau thì có thư viện khác nhau
//=> data JPA(tự động update xuống database)
// mô hình code first