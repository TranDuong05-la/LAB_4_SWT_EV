package com.example.demo.service;

import com.example.demo.entity.Account;
import com.example.demo.model.request.LoginRequest;
import com.example.demo.model.response.AccountResponse;
import com.example.demo.reponsitory.AuthenticationRepository;
import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class AuthenticationService implements UserDetailsService {
    // Sử lý logic của thk controller đưa qua

    @Autowired
    AuthenticationRepository authenticationRepository;
    //

//    trc khi save phải mã hoa
    @Autowired
    PasswordEncoder passwordEncoder;

    @Autowired
    AuthenticationManager authenticationManager;

//    Mapper
    @Autowired
    ModelMapper modelMapper;
    // token
    @Autowired
    TokenService tokenService;

    public Account register(Account account){
        // xử lý logic cho register
//       lấy data để register
//        Account account = new Account();
        account.setUsername(account.getUsername());
        account.setEmail(account.getEmail());
        account.setPassword(passwordEncoder.encode(account.getPassword()));// set password cũ thành pass đã mã hóa
        // lưu vô DB
        return authenticationRepository.save(account);// ko cần vt query, đc thực hiện tự động

    }

    public AccountResponse login(LoginRequest loginRequest){
        // xử lí logic
//        xác thực tài khoảng

           Authentication authentication = authenticationManager.authenticate(new UsernamePasswordAuthenticationToken(
                   loginRequest.getEmail(),
                   loginRequest.getPassword()
           ));
           Account account = (Account) authentication.getPrincipal();
           // account => AccountResponse
            // map(sd thu vien mapper)
//        map từ dữ liệu của account thành data của account reponse
            AccountResponse accountResponse = modelMapper.map(account, AccountResponse.class);
            // create token
            String token = tokenService.generateToken(account);
            accountResponse.setToken(token);
            return accountResponse;

        
    }

    public List<Account> getAllAccount( ){
        List<Account> accounts = authenticationRepository.findAll();
        return accounts;
    }

    @Override
    public UserDetails loadUserByUsername(String email) throws UsernameNotFoundException {
        return authenticationRepository.findAccountByEmail(email);

    }
// cơ chế
    // B1: Lấy username người dùng nhập
    //B2: Tìm trong DB xem có account nào trùng với usernamne đó ko(loadUserByUsername)
    // B3: authenticationMânger => compare tk password dưới DB <=> password người dùng nhập
    public Account getCurreentAccount(){
        return (Account) SecurityContextHolder.getContext().getAuthentication().getPrincipal();
    }
}
