package guru.qa.rangiffler.gateway.controller;

import guru.qa.rangiffler.gateway.client.PhotoClient;
import guru.qa.rangiffler.gateway.model.GqlFeed;
import guru.qa.rangiffler.gateway.model.GqlPhoto;
import guru.qa.rangiffler.gateway.model.GqlStat;
import guru.qa.rangiffler.gateway.model.PhotoInput;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Slice;
import org.springframework.graphql.data.method.annotation.Argument;
import org.springframework.graphql.data.method.annotation.MutationMapping;
import org.springframework.graphql.data.method.annotation.QueryMapping;
import org.springframework.graphql.data.method.annotation.SchemaMapping;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.stereotype.Controller;

import java.util.List;

@RequiredArgsConstructor
@Controller
public class PhotoController {

    private final PhotoClient photoClient;

    @QueryMapping
    public GqlFeed feed(@AuthenticationPrincipal Jwt principal,
                        @Argument("withFriends") Boolean withFriends) {
        return new GqlFeed(principal.getClaim("sub"), withFriends, null, null);//TODO
    }

    @MutationMapping
    public GqlPhoto photo(@AuthenticationPrincipal Jwt principal, @Argument("input") PhotoInput input) {
        return photoClient.photo(principal.getClaim("sub"), input);
    }

    @MutationMapping
    public boolean deletePhoto(@AuthenticationPrincipal Jwt principal, @Argument("id") String id) {
        return photoClient.deletePhoto(principal.getClaim("sub"), id);
    }

    @SchemaMapping(typeName = "Feed", field = "photos")
    public Slice<GqlPhoto> photos(GqlFeed feed, @AuthenticationPrincipal Jwt principal,
                                  @Argument("page") int page,
                                  @Argument("size") int size) {
        return photoClient.getPhotos(principal.getClaim("sub"), page, size, feed.withFriends());
    }

    @SchemaMapping(typeName = "Feed", field = "stat")
    public List<GqlStat> stat(GqlFeed feed, @AuthenticationPrincipal Jwt principal) {
        return photoClient.getStatistic(principal.getClaim("sub"), feed.withFriends());
    }
}
