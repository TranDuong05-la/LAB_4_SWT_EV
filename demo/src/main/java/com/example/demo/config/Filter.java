package com.example.demo.config;

import com.example.demo.entity.Account;
import com.example.demo.exception.exceptions.AuthenticationException;
import com.example.demo.service.TokenService;
import io.jsonwebtoken.ExpiredJwtException;
import io.jsonwebtoken.MalformedJwtException;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Component;
import org.springframework.util.AntPathMatcher;
import org.springframework.web.filter.OncePerRequestFilter;
import org.springframework.web.servlet.HandlerExceptionResolver;


import java.io.IOException;
import java.util.List;

// luôn chạy lớp filter đầu tiên trc khi qua controller
//
@Component
public class Filter extends OncePerRequestFilter {
    //OncePerRequestFilter chạy 1 lần mỗi cái request của FE　request

    @Autowired
    @Qualifier("handlerExceptionResolver")
    private HandlerExceptionResolver resolver;

    @Autowired
    TokenService tokenService;
//    public API
    private final List<String> PUBLIC_API = List.of(
            "GET:/swagger-ui/**",
            "GET:/v3/api-docs/**",
            "GET:/swagger-resources/**",
            "POST:/api/register",
            "POST:/api/login"
);
// Phân biệt có phải là public API ko
    public boolean isPublicAPI(String uri, String method) {
        AntPathMatcher matcher = new AntPathMatcher();

//        if(method.equals("GET")) return true;

        return PUBLIC_API.stream().anyMatch(pattern -> {
            String[] parts = pattern.split(":", 2);
            if (parts.length != 2) return false;

            String allowedMethod = parts[0];
            String allowedUri = parts[1];
            // fIX: Phải check cả method VÀ uri
            boolean methodMatch = allowedMethod.equalsIgnoreCase(method);
            boolean uriMatch = matcher.match(allowedUri, uri);

            return matcher.match(allowedUri, uri);
        });
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain) throws ServletException, IOException {
        System.out.println("filter running...");
//        trc khi xac dinh dc public API(lay 2 thong tin)
        String uri = request.getRequestURI();// xem no muoons truy cap vaof cai API naof
        String method = request.getMethod();// xem no muoon truy cap vaof method naof

        //

        // FIX 1: Cho phép OPTIONS request (CORS preflight) - Không check token
        if ("OPTIONS".equalsIgnoreCase(method)) {
            System.out.println("OPTIONS request - ALLOWING");
            filterChain.doFilter(request, response);
            return; // QUAN TRỌNG: Phải return để không chạy code phía dưới
        }

        if(isPublicAPI(uri, method)){
            // API public
            // => access
            filterChain.doFilter(request, response);
        }else{
            // API theo role
            // => check xem cos quyền hay ko?
            // => check token
            String token = getToken(request);
//            check
            if(token == null){
                resolver.resolveException(request, response, null, new AuthenticationException("Empty token!"));
            }
//            => có token
//            => Verify lại cái token này
            Account account = null;
            try{
                account = tokenService.extractToken(token);
            } catch (ExpiredJwtException expiredJwtException){
                //           1. Token hết hạn
                resolver.resolveException(request, response, null, new AuthenticationException("Expired token!"));

            } catch (MalformedJwtException malformedJwtException) {
                //           2. token sai
                resolver.resolveException(request, response, null, new AuthenticationException("Invalid token!"));
            }
            // lưu thông tin thk đang request
            // lưu vô session
            UsernamePasswordAuthenticationToken
                    authenToken =
                    new UsernamePasswordAuthenticationToken(account, token, account.getAuthorities());
            authenToken.setDetails(new WebAuthenticationDetailsSource().buildDetails(request));
            SecurityContextHolder.getContext().setAuthentication(authenToken);
            // => token chuẩn
            // => đc phép truy cập vào hệ thống
            filterChain.doFilter(request, response);
        }
    }
//    lay token
//    Fe khi truy cap APi dinh kem token se dinh trong header
    public String getToken(HttpServletRequest request) {
        String authHeader = request.getHeader("Authorization");
        if (authHeader == null) return null;
        return authHeader.substring(7);
    }
}
