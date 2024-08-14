package der.eingeweihte.studentslist;

import org.springframework.boot.Banner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.shell.command.annotation.CommandScan;
import org.springframework.shell.command.annotation.EnableCommand;

@SpringBootApplication
@EnableCommand
@CommandScan
public class App
{
    public static void main(String[] args)
    {
        var context = new SpringApplication(App.class);
        context.setBannerMode(Banner.Mode.OFF);
        context.run(args);
    }
}
