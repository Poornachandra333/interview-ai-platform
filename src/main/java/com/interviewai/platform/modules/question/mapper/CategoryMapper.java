package com.interviewai.platform.modules.question.mapper;

import com.interviewai.platform.modules.question.dto.CategoryDto;
import com.interviewai.platform.modules.question.entity.Category;
import org.mapstruct.Mapper;

import java.util.List;

@Mapper(componentModel = "spring")
public interface CategoryMapper {

    CategoryDto toDto(Category category);

    Category toEntity(CategoryDto categoryDto);

    List<CategoryDto> toDtoList(List<Category> categories);
}
