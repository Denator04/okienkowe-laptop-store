package rest;

import dao.Database;
import data.DataGenerator;
import facade.StoreFacade;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class StoreConfig {
    @Bean(destroyMethod = "close")
    public Database database(@Value("${store.database:file}") String mode) {
        return "memory".equals(mode) ? Database.inMemory("rest") : Database.fromConfig();
    }

    @Bean
    public StoreFacade storeFacade(Database database) {
        return new StoreFacade(database);
    }

    @Bean
    public ApplicationRunner seedData(StoreFacade facade) {
        return args -> facade.seedIfEmpty(DataGenerator.getInstance());
    }
}
