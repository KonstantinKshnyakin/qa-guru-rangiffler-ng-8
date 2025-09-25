package guru.qa.rangiffler.gateway.model;

import org.springframework.data.domain.Slice;

public record GqlUser(
    String id,
    String username,
    String firstname,
    String surname,
    String avatar,
    GqlFriendStatus friendStatus,
    Slice<GqlUser> friends,
    Slice<GqlUser> incomeInvitations,
    Slice<GqlUser> outcomeInvitations,
    GqlCountry location
) {

}
