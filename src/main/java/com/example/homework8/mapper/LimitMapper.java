package com.example.homework8.mapper;

import com.example.homework8.dto.response.LimitResponse;
import com.example.homework8.entity.LimitAccount;
import org.mapstruct.Mapper;

@Mapper
public interface LimitMapper {

    LimitResponse toResponse(LimitAccount account);
}
