package com.example.kmerquiz.mappers;

import com.example.kmerquiz.dto.CategoryDTO;
import com.example.kmerquiz.entities.Category;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

import java.util.List;

@Mapper(componentModel = "spring")
public interface CategoryMapper {
    @Mapping(target = "IdCategory", source = "idCategory")
    CategoryDTO toDTO(Category category);

    @Mapping(target = "idCategory", ignore = true)
    @Mapping(target = "questions", ignore = true)
    Category toEntity(CategoryDTO categoryDTO);

    List<CategoryDTO> toDTOList(List<Category> categoryList);
    List<Category> toEntityList(List<CategoryDTO> categoryDTOList);

}
