package com.axeno.core.config;


import org.osgi.service.metatype.annotations.AttributeDefinition;
import org.osgi.service.metatype.annotations.ObjectClassDefinition;

@ObjectClassDefinition(
        name="Email Service Configuration",
        description = "Configuration for sending mail using Mail Service"
)

public @interface EmailServiceConfig {

    @AttributeDefinition(name = "Sender Email")
    String senderEmail() ;

    @AttributeDefinition(name = "Sender Name")
    String senderName() ;

    @AttributeDefinition(name = "Receiver Email")
    String receiverEmail() ;

    @AttributeDefinition(name ="Receiver Name" )
    String receiverName() ;

    @AttributeDefinition(name = "Email Subject")
    String emailSubject();


}
