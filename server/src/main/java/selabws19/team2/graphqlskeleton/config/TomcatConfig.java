package selabws19.team2.graphqlskeleton.config;

import org.apache.catalina.valves.rewrite.RewriteValve;
import org.springframework.boot.web.embedded.tomcat.TomcatServletWebServerFactory;
import org.springframework.boot.web.server.WebServerFactoryCustomizer;
import org.springframework.stereotype.Component;


/**
 * Component to configure embedded Tomcat.
 * @author Lukas Dötlinger
 */
@Component
public class TomcatConfig  implements WebServerFactoryCustomizer<TomcatServletWebServerFactory> {

    @Override
    public void customize(TomcatServletWebServerFactory factory) {
        factory.setPort(8080);
        factory.addContextValves(new RewriteValve());
    }
}
