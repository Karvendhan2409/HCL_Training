package com.ngo.repository;

import com.ngo.model.User;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;

public interface UserRepository extends JpaRepository<User, Long> {

    Optional<User> findByEmail(String email);

    boolean existsByEmail(String email);

    @Query("""
        select user from User user
        where lower(user.name) like lower(concat('%', :search, '%'))
           or lower(user.email) like lower(concat('%', :search, '%'))
           or lower(cast(user.role as string)) like lower(concat('%', :search, '%'))
        """)
    Page<User> search(@Param("search") String search, Pageable pageable);
}
