package com.example.demo.reponsitory;

import com.example.demo.entity.Account;
import com.example.demo.entity.Role;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface AuthenticationRepository extends JpaRepository<Account, Long> {

    // Tìm account theo email
    Optional<Account> findByEmail(String email);

    // Tìm account theo username
    Optional<Account> findByUsername(String username);

    // Tìm account theo email và chưa bị xóa
    Optional<Account> findByEmailAndIsDeletedFalse(String email);

    // Tìm account theo ID và chưa bị xóa
    Optional<Account> findByIdAndIsDeletedFalse(Long id);

    // Tìm account theo ID (có thể null)
    Account findAccountById(Long id);

    // Kiểm tra email đã tồn tại chưa
    boolean existsByEmail(String email);

    // Kiểm tra username đã tồn tại chưa
    boolean existsByUsername(String username);

    // Lấy tất cả accounts chưa bị xóa
    List<Account> findByIsDeletedFalse();

    // Tìm accounts theo role
    @Query("SELECT a FROM Account a JOIN a.roles r WHERE r = :role AND a.isDeleted = false")
    List<Account> findByRole(@Param("role") Role role);

    // Search accounts theo username
    @Query("SELECT a FROM Account a WHERE LOWER(a.username) LIKE LOWER(CONCAT('%', :username, '%')) AND a.isDeleted = false")
    List<Account> searchByUsername(@Param("username") String username);
}
