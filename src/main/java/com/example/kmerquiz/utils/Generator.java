package com.example.kmerquiz.utils;

import com.example.kmerquiz.repositories.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.concurrent.ThreadLocalRandom;
import lombok.extern.slf4j.Slf4j;

@Service
@RequiredArgsConstructor
@Slf4j
public class Generator {
    private final UserRepository userRepository;

    public String generateUserID(RoleUser role) {
        int year = LocalDate.now().getYear();
        String type = "";

        if (role.name().equals("PLAYER")) {
            type = "PYR" + year;
        } else if (role.name().equals("ADMIN")) {
            type = "ADM";
        }

        int attempts = 0;
        String userID;

        do {
            attempts++;

            int randomNum = ThreadLocalRandom.current()
                    .nextInt(100000, 1_000_000);

            userID = type + randomNum;

        } while (userRepository.existsById(userID));

        log.debug("Identifiant utilisateur généré : userID={}, tentatives={}",
                userID, attempts);

        return userID;
    }
}
