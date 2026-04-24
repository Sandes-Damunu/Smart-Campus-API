/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.smartcampus.config;

import org.glassfish.jersey.server.ResourceConfig;
import org.glassfish.jersey.jackson.JacksonFeature;
import javax.ws.rs.ApplicationPath;


public class ApplicationConfig extends ResourceConfig {
    public ApplicationConfig() {
        // This tells Jersey which packages to scan for your Resources and Mappers
        packages("com.smartcampus.resources", "com.smartcampus.exceptions");
        
        // This registers the JSON provider included in your pom.xml
        register(JacksonFeature.class);
    }
}
