package guru.qa.rangiffler.gateway.controller;

import guru.qa.rangiffler.gateway.client.CountryClient;
import guru.qa.rangiffler.gateway.model.GqlCountry;
import guru.qa.rangiffler.gateway.model.GqlPhoto;
import guru.qa.rangiffler.gateway.model.GqlStat;
import guru.qa.rangiffler.gateway.model.GqlUser;
import lombok.RequiredArgsConstructor;
import org.springframework.graphql.data.method.annotation.QueryMapping;
import org.springframework.graphql.data.method.annotation.SchemaMapping;
import org.springframework.stereotype.Controller;

import java.util.List;

@RequiredArgsConstructor
@Controller
public class CountryController {

    private final CountryClient countryClient;

    @QueryMapping
    public List<GqlCountry> countries() {
        return countryClient.getAllCountries();
    }

    @SchemaMapping(typeName = "User", field = "location")
    public GqlCountry userCountry(GqlUser user) {
        return countryClient.getCountryByCode(user.location().code());
    }

    @SchemaMapping(typeName = "Photo", field = "country")
    public GqlCountry country(GqlPhoto photo) {
        return countryClient.getCountryByCode(photo.country().code());
    }

    @SchemaMapping(typeName = "Stat", field = "country")
    public GqlCountry country(GqlStat stat) {
        return countryClient.getCountryByCode(stat.country().code());
    }
}
