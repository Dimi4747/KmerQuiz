package com.example.kmerquiz.utils;

import com.example.kmerquiz.repositories.UserRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.util.concurrent.atomic.AtomicInteger;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.anyString;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
@ExtendWith(MockitoExtension.class)
class GeneratorTest {

    @Mock
    private UserRepository userRepository;

    @Test
    void generateUserID_shouldCreatePlayerIdWithCurrentYearAndSixDigitSuffix() {
        when(userRepository.existsById(anyString())).thenReturn(false);

        String id = new Generator(userRepository).generateUserID(RoleUser.PLAYER);

        assertThat(id).matches("PYR" + LocalDate.now().getYear() + "[1-9]\\d{5}");
        verify(userRepository).existsById(id);
    }

    @Test
    void generateUserID_shouldCreateAdminIdWithSixDigitSuffix() {
        when(userRepository.existsById(anyString())).thenReturn(false);

        String id = new Generator(userRepository).generateUserID(RoleUser.ADMIN);

        assertThat(id).matches("ADM[1-9]\\d{5}");
        verify(userRepository).existsById(id);
    }

    @Test
    void generateUserID_shouldRetryWhenCandidateAlreadyExists() {
        AtomicInteger attempts = new AtomicInteger();
        when(userRepository.existsById(anyString()))
                .thenAnswer(invocation -> attempts.getAndIncrement() == 0);

        String id = new Generator(userRepository).generateUserID(RoleUser.PLAYER);

        assertThat(id).matches("PYR" + LocalDate.now().getYear() + "[1-9]\\d{5}");
        ArgumentCaptor<String> attemptedIds = ArgumentCaptor.forClass(String.class);
        verify(userRepository, times(2)).existsById(attemptedIds.capture());
        assertThat(attemptedIds.getAllValues()).hasSize(2);
    }
}
