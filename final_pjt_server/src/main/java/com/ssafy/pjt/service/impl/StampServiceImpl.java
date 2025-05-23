package com.ssafy.pjt.service.impl;

import com.ssafy.pjt.repository.StampRepository;
import com.ssafy.pjt.service.StampService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class StampServiceImpl implements StampService {

    private final StampRepository stampRepository;

    @Autowired
    public StampServiceImpl(StampRepository stampRepository) {
        this.stampRepository = stampRepository;
    }
}
