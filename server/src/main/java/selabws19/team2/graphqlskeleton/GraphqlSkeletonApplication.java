package selabws19.team2.graphqlskeleton;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication
@EnableScheduling
public class GraphqlSkeletonApplication {

	public static void main(String[] args) {
		SpringApplication.run(GraphqlSkeletonApplication.class, args);
	}
}
