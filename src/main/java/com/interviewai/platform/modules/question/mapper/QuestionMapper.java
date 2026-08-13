package com.interviewai.platform.modules.question.mapper;

import com.interviewai.platform.modules.question.dto.QuestionResponse;
import com.interviewai.platform.modules.question.dto.TagDto;
import com.interviewai.platform.modules.question.entity.Question;
import com.interviewai.platform.modules.question.entity.Tag;
import org.mapstruct.Mapper;

import java.util.Set;

@Mapper(componentModel = "spring", uses = {CategoryMapper.class})
public interface QuestionMapper {

    QuestionResponse toDto(Question question);

    TagDto tagToTagDto(Tag tag);

    Set<TagDto> tagsToTagDtos(Set<Tag> tags);
}
