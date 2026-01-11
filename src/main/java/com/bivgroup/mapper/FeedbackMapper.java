package com.bivgroup.mapper;

import com.bivgroup.dto.FeedbackDto;
import com.bivgroup.model.Feedback;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface FeedbackMapper {

    Feedback toFeedback(FeedbackDto feedbackDto);
}
