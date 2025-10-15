package com.example.demo.reponsitory;

import com.example.demo.entity.Account;
import org.springframework.data.jpa.repository.JpaRepository;

public interface AuthenticationRepository extends JpaRepository<Account, Long> {
    //JpaRepository<Account, Long>: cung cấp entity và variable
    // timf account thoong qua phone(finr(obj)(where=By)(variable))
    Account findAccountByEmail(String email);
    Account findAccountById(long id);

}
