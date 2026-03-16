
package com.axeno.core.services.impl;

import com.axeno.core.services.GreetingService;
import org.osgi.service.component.annotations.Component;

@Component(service = GreetingService.class,immediate = true)
public class GreetingServiceAImpl implements GreetingService {

@Override
    public String greet()
{
    return "Hello from GreetingServiceImpl";
}

}
