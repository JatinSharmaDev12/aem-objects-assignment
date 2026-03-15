package com.axeno.core.services.impl;

import com.axeno.core.services.PracticeService;
import org.osgi.service.component.annotations.Component;


@Component(service = PracticeService.class)
public class PracticeServiceImpl implements PracticeService {

    @Override
    public String getName()
    {
        return "hello Jatin";
    }
}
