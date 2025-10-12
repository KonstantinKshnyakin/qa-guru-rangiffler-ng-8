package guru.qa.rangiffler.gateway.model;

public record PhotoInput(String id, String src, CountryInput country, String description, LikeInput like) {

}
