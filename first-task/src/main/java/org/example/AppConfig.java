package org.example;

import org.example.contacts.Contact;

import org.springframework.beans.factory.config.BeanDefinition;
import org.springframework.context.annotation.*;

import java.util.List;
import java.util.Scanner;

@Configuration
@PropertySource(value = "classpath:application.properties")
@ComponentScan
public class AppConfig
{
    @Bean
    @Scope(BeanDefinition.SCOPE_PROTOTYPE)
    public Contact newContact()
    {
        return new Contact();
    }

    /**
     * 'Could not autowire' error by SpringJavaInjectionPointsAutowiringInspection
     * caused because of {@code (Contact) context.getBean("newContactByAllProps", (Object[]) props)} call
     * from {@link org.example.parsing.ContactFromFileParseService#parse(List)}
     */
    @SuppressWarnings("SpringJavaInjectionPointsAutowiringInspection")
    @Bean
    @Scope(BeanDefinition.SCOPE_PROTOTYPE)
    public Contact newContactByAllProps(String fullName, String phoneNumber, String email)
    {
        return new Contact(fullName, phoneNumber, email);
    }

    @Bean(destroyMethod = "close")
    public Scanner scanner()
    {
        return new Scanner(System.in);
    }
}
