package com.agritrace.service;

import com.agritrace.dto.BaseDTO;
import com.agritrace.entity.FarmBase;

import java.util.List;

public interface BaseService {

    List<FarmBase> list(String keyword);

    FarmBase detail(Long id);

    Long create(BaseDTO dto);

    void update(BaseDTO dto);

    void delete(Long id);
}
