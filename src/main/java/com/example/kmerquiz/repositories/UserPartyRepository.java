package com.example.kmerquiz.repositories;

import com.example.kmerquiz.entities.IdUserParty;
import com.example.kmerquiz.entities.UserParty;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface UserPartyRepository extends JpaRepository<UserParty, IdUserParty> {
    boolean existsByIdUserParty_idUser(String idUser);
    List<UserParty> findAllByIdUserParty_idUser(String idUser);

    List<UserParty> findByIdUserParty_idParty(Long idParty);
    long countByIdUserParty_idParty(Long idParty);

    List<UserParty> findByIdUserParty_idPartyOrderByScorePlayerDesc(Long idParty);

    List<UserParty> findByIdUserParty_idUser(String idUser);
}
