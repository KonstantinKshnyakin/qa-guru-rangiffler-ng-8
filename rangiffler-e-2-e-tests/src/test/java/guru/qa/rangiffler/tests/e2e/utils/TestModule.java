package guru.qa.rangiffler.tests.e2e.utils;

import com.google.inject.AbstractModule;
import guru.qa.rangiffler.tests.e2e.db.repository.CountryRepository;
import guru.qa.rangiffler.tests.e2e.db.repository.PhotoRepository;
import guru.qa.rangiffler.tests.e2e.db.repository.UserRepository;
import guru.qa.rangiffler.tests.e2e.db.repository.impl.CountryRepositoryJdbc;
import guru.qa.rangiffler.tests.e2e.db.repository.impl.PhotoRepositoryJdbc;
import guru.qa.rangiffler.tests.e2e.db.repository.impl.UserRepositoryJdbc;

public class TestModule extends AbstractModule {

    @Override
    protected void configure() {
        bind(CountryRepository.class).to(CountryRepositoryJdbc.class);
        bind(UserRepository.class).to(UserRepositoryJdbc.class);
        bind(PhotoRepository.class).to(PhotoRepositoryJdbc.class);
    }
}
