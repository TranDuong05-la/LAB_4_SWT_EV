package com.example.demo.service;

import com.example.demo.entity.Account;
import com.example.demo.reponsitory.AuthenticationRepository;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import javax.crypto.SecretKey;

import java.util.Date;
import java.util.function.Function;


@Service
public class TokenService {
    //hệ thống bảo mật
    // để generate thì dùng:
    private final String SECRET_KEY = "Qk1qTndBR1ZxN2x2c0pZcE5PYmZqR3h5V2xkUnF1c1E="; // phải hơn 256-bit

    // laays database
    @Autowired
    AuthenticationRepository authenticationRepository;

    public SecretKey getSignInKey(){
        byte[] keyBytes = Decoders.BASE64.decode(SECRET_KEY);
        return Keys.hmacShaKeyFor(keyBytes);
    }// token laf duy nhaats
    // lần đầu login: generate token
//    token định danh cho mỗi account
    public String generateToken(Account account) {
        return Jwts.builder()
                .subject(account.getId() +"") //content: info chir 1 acc cos
                .issuedAt(new Date(System.currentTimeMillis())) // time taoj token
                .expiration(new Date(System.currentTimeMillis()+1000*60*60*24*7))// time heets hangj
                .signWith(getSignInKey())// secretkey vaof token
                .compact();//package

    }
    // lần tiếp theo: verify token
    // dịch ngược ra cái token để bt là verifi nào
    public Account extractToken(String token) {
        //value = id
        String value = extractClaim(token, Claims::getSubject);
        long id = Long.parseLong(value);
        return authenticationRepository.findAccountById(id);
    }
// lấy thông tin token
    public Claims extractAllClaims(String token) {
        return  Jwts.parser().
                verifyWith(getSignInKey())
                .build()
                .parseSignedClaims(token)
                .getPayload();
    }

    public <T> T extractClaim(String token, Function<Claims,T> resolver){
        Claims claims = extractAllClaims(token);
        return  resolver.apply(claims);
    }
}
