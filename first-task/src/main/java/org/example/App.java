package org.example;

import org.springframework.context.ApplicationContext;
import org.springframework.context.annotation.AnnotationConfigApplicationContext;

import java.util.Scanner;

public class App
{
    private static final ApplicationContext CONTEXT =
        new AnnotationConfigApplicationContext(AppConfig.class);

    private static boolean isClose = false;

    public static void main(String[] args)
    {
        var contactsController = CONTEXT.getBean(ContactsController.class);
        var scanner = CONTEXT.getBean(Scanner.class);

        while (!isClose)
        {
            var cmd = scanner.nextLine();
            contactsController.handleUserInput(cmd);
        }

        scanner.close();
    }

    public static void close()
    {
        isClose = true;
    }
}
