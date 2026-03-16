//package com.axeno.core.services.impl;
//
//
//import com.adobe.cq.wcm.core.components.models.Page;
//import com.axeno.core.services.DemoService;
//import com.day.cq.wcm.api.PageManager;
//import org.apache.sling.api.resource.ResourceResolver;
//import org.apache.xmlbeans.impl.common.ResolverUtil;
//import org.osgi.service.component.ComponentContext;
//import org.osgi.service.component.annotations.Activate;
//import org.osgi.service.component.annotations.Component;
//import org.osgi.service.component.annotations.Deactivate;
//import org.osgi.service.component.annotations.Modified;
//import org.slf4j.Logger;
//import org.slf4j.LoggerFactory;
//
//import javax.naming.spi.Resolver;
//import java.util.Iterator;
//
//
//@Component(service = DemoService.class,immediate = true)
//public class DemoServiceImpl implements DemoService{
//
//    private static final Logger LOG= LoggerFactory.getLogger(DemoServiceImpl.class);
//
//    @Activate
//    public void activate(ComponentContext componentContext)
//    {
//        LOG.info("\n ============INSIDE ACTIVATE===========");
//        LOG.info("\n {} = {}",componentContext.getBundleContext().getBundle().getBundleId(),componentContext.getBundleContext().getBundle().getSymbolicName());
//    }
//
//    @Deactivate
//    public void deactivate()
//    {
//        LOG.info("\n ============INSIDE DEACTIVATE===========");
//    }
//
//    @Modified
//    public void modified(ComponentContext componentContext)
//    {
//
//    }
//
////    @Override
////    public Iterator<Page> getPages()
////    {
////    try{
////        ResourceResolver resourceResolver=resourceResolverFactory.getSer
//////         PageManager pageManager = resourceResolver.adaptTo(PageManager.class);
//////         Page page = pageManager.getPage("/content/training/us/en");
//////
//////     }
////    }
//}
