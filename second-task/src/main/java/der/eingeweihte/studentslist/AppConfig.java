package der.eingeweihte.studentslist;

import de.vandermeer.asciitable.AsciiTable;
import de.vandermeer.asciitable.CWC_LongestLine;
import der.eingeweihte.studentslist.util.impl.DefaultAsciiTable;
import der.eingeweihte.studentslist.util.impl.DefaultPrintFormatter;
import der.eingeweihte.studentslist.util.PrintFormatter;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class AppConfig
{
    /**
     * {@link DefaultAsciiTable} - is an inherit from {@link AsciiTable} with supplements <p />
     * ASCII Table - a simple tool to format tables with various row/column options
     *
     * @see <a href="https://github.com/vdmeer/asciitable">github repo</a>,
     *      <a href="http://www.vandermeer.de/projects/skb/java/asciitable/">docs</a>
     */
    @Bean
    public DefaultAsciiTable studentAsciiTable()
    {
        var asciiTable = new DefaultAsciiTable();
        asciiTable
            .getRenderer()
            .setCWC(new CWC_LongestLine());  // Calc column width by longest line.
                                             // The only option which do not drop out. The others
                                             // are must be performed just before render() call
        return asciiTable;
    }

    @Bean
    public PrintFormatter printFormatter()
    {
        return new DefaultPrintFormatter();
    }
}
