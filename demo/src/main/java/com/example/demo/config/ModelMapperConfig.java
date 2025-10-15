package com.example.demo.config;

import org.modelmapper.ModelMapper;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class ModelMapperConfig {
    @Bean
    public ModelMapper modelMapper(){
        return new ModelMapper();
    }
    // khi cung cấp cho 2 cái obj nó sẽ tự mapping các
    // Method giống tên nhau nó sẽ map qua thk còn lại

}
