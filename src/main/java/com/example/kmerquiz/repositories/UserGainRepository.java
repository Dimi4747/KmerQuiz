package com.example.kmerquiz.repositories;

import com.example.kmerquiz.entities.IdUserGain;
import com.example.kmerquiz.entities.UserGain;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface UserGainRepository extends JpaRepository<UserGain, IdUserGain> {
  boolean existsByIdUserGain_IdUser(String idUser);
  List<UserGain> findAllByIdUserGain_IdUser(String idUser);

    List<UserGain> findByIdUserGain_IdUser(String idUser);

  List<UserGain> findByIdUserGain_IdGain(Long idGain);
}
