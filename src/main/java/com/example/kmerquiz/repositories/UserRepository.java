package com.example.kmerquiz.repositories;

import com.example.kmerquiz.entities.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface UserRepository extends JpaRepository<User, String> {

    User findByPseudoUser(String pseudoUser);

    Optional<User> findByPseudoUserIgnoreCase(String pseudoUser);
    List<User> findAllByPseudoUserContainingIgnoreCaseOrEmailUserContainingIgnoreCase(
            String pseudoUser, String emailUser);
    public boolean existsByPseudoUser(String pseudoUser);
    public boolean existsByEmailUser(String emailUser);

    boolean existsByPseudoUserIgnoreCase(String pseudoUser);}
