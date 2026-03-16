package com.axeno.core.services.impl;

import com.axeno.core.services.ServiceUserResolverService;
import org.apache.sling.api.resource.LoginException;
import org.apache.sling.api.resource.ResourceResolver;
import org.apache.sling.api.resource.ResourceResolverFactory;
import org.osgi.service.component.annotations.Component;
import org.osgi.service.component.annotations.Reference;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.Collections;
import java.util.Map;

@Component(service = ServiceUserResolverService.class)
public class ServiceUserResolverServiceImpl implements ServiceUserResolverService {

    private static final String READER_SUBSERVICE="content-reader";
    private static final String WRITER_SUBSERVICE="content-writer";

    private static final Logger LOG= LoggerFactory.getLogger(ServiceUserResolverServiceImpl.class);


    @Reference
    private ResourceResolverFactory resourceResolverFactory;



    @Override
    public ResourceResolver getContentReaderResolver() {

        try {
            Map<String, Object> authInfo = Collections.singletonMap(
                    ResourceResolverFactory.SUBSERVICE, READER_SUBSERVICE
            );

            return resourceResolverFactory.getServiceResourceResolver(authInfo);

        } catch (LoginException e) {
            LOG.error("Failed to get reader resolver", e);
            throw new RuntimeException(e);
        }

    }

    @Override
    public ResourceResolver getContentWriterResolver() {
        try {
            Map<String, Object> authInfo = Collections.singletonMap(
                    ResourceResolverFactory.SUBSERVICE, WRITER_SUBSERVICE
            );

            return resourceResolverFactory.getServiceResourceResolver(authInfo);

        } catch (LoginException e) {
            LOG.error("Failed to get writer resolver", e);
            throw new RuntimeException(e);
        }
    }

}
