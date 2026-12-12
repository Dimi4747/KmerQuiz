package com.example.kmerquiz.mappers;

import com.example.kmerquiz.dto.CategoryDTO;
import com.example.kmerquiz.dto.DifficultyDTO;
import com.example.kmerquiz.dto.GainDTO;
import com.example.kmerquiz.entities.Category;
import com.example.kmerquiz.entities.Difficulty;
import com.example.kmerquiz.entities.Gain;
import com.example.kmerquiz.utils.TypeGain;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
@ActiveProfiles("test")
class MapperCoverageTest {

    @Autowired
    private CategoryMapper categoryMapper;

    @Autowired
    private DifficultyMapper difficultyMapper;

    @Autowired
    private GainMapper gainMapper;

    @Test
    void categoryMapper_shouldMapEntityDtoAndLists() {
        Category category = new Category();
        category.setIdCategory(1L);
        category.setLabelCategory("History");
        category.setDescription("World history");
        CategoryDTO dto = categoryMapper.toDTO(category);

        assertThat(dto.IdCategory()).isEqualTo(1L);
        assertThat(dto.labelCategory()).isEqualTo("History");
        assertThat(dto.description()).isEqualTo("World history");
        assertThat(categoryMapper.toEntity(dto).getLabelCategory()).isEqualTo("History");
        assertThat(categoryMapper.toDTOList(List.of(category))).containsExactly(dto);
        assertThat(categoryMapper.toEntityList(List.of(dto))).hasSize(1);
        assertThat(categoryMapper.toDTO(null)).isNull();
        assertThat(categoryMapper.toDTOList(null)).isNull();
    }

    @Test
    void difficultyMapper_shouldMapEntityDtoAndLists() {
        Difficulty difficulty = new Difficulty();
        difficulty.setIdDifficulty(2L);
        difficulty.setLabelDifficulty("Advanced");
        DifficultyDTO dto = difficultyMapper.toDTO(difficulty);

        assertThat(dto.IdDifficulty()).isEqualTo(2L);
        assertThat(dto.labelDifficulty()).isEqualTo("Advanced");
        assertThat(difficultyMapper.toEntity(dto).getLabelDifficulty()).isEqualTo("Advanced");
        assertThat(difficultyMapper.toDTOList(List.of(difficulty))).containsExactly(dto);
        assertThat(difficultyMapper.toEntityList(List.of(dto))).hasSize(1);
        assertThat(difficultyMapper.toDTO(null)).isNull();
        assertThat(difficultyMapper.toDTOList(null)).isNull();
    }

    @Test
    void gainMapper_shouldMapAndUpdateEntityDtoAndLists() {
        Gain gain = new Gain();
        gain.setIdGain(3L);
        gain.setScoreMin(5.0);
        gain.setTypeGain(TypeGain.MONEY);
        gain.setLabelGain("Prize");
        GainDTO dto = gainMapper.toDTO(gain);

        assertThat(dto.IdGain()).isEqualTo(3L);
        assertThat(dto.scoreMin()).isEqualTo(5.0);
        assertThat(dto.typeGain()).isEqualTo(TypeGain.MONEY);
        assertThat(gainMapper.toEntity(dto).getLabelGain()).isEqualTo("Prize");
        assertThat(gainMapper.toDTOList(List.of(gain))).containsExactly(dto);
        assertThat(gainMapper.toEntityList(List.of(dto))).hasSize(1);

        GainDTO update = new GainDTO(99L, 8.0, TypeGain.MONEY, "Updated prize");
        gainMapper.updateEntityFromDTO(update, gain);
        assertThat(gain.getIdGain()).isEqualTo(3L);
        assertThat(gain.getScoreMin()).isEqualTo(8.0);
        assertThat(gain.getLabelGain()).isEqualTo("Updated prize");
        gainMapper.updateEntityFromDTO(null, gain);
        assertThat(gainMapper.toDTO(null)).isNull();
        assertThat(gainMapper.toDTOList(null)).isNull();
    }
}
