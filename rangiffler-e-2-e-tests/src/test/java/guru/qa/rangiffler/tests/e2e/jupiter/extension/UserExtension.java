package guru.qa.rangiffler.tests.e2e.jupiter.extension;


import com.google.inject.Inject;
import guru.qa.rangiffler.grpc.userdata.FriendStatus;
import guru.qa.rangiffler.tests.e2e.db.entity.country.CountryEntity;
import guru.qa.rangiffler.tests.e2e.db.entity.userdata.UserdataUserEntity;
import guru.qa.rangiffler.tests.e2e.db.repository.CountryRepository;
import guru.qa.rangiffler.tests.e2e.db.repository.PhotoRepository;
import guru.qa.rangiffler.tests.e2e.db.repository.UserRepository;
import guru.qa.rangiffler.tests.e2e.jupiter.annotation.TPhoto;
import guru.qa.rangiffler.tests.e2e.jupiter.annotation.TUsDetails;
import guru.qa.rangiffler.tests.e2e.jupiter.annotation.TUser;
import guru.qa.rangiffler.tests.e2e.jupiter.annotation.TUsers;
import guru.qa.rangiffler.tests.e2e.mapper.CountryMapper;
import guru.qa.rangiffler.tests.e2e.testdata.TestLike;
import guru.qa.rangiffler.tests.e2e.testdata.TestPhoto;
import guru.qa.rangiffler.tests.e2e.testdata.TestUser;
import guru.qa.rangiffler.tests.e2e.utils.Generator;
import org.apache.commons.lang3.ArrayUtils;
import org.junit.jupiter.api.extension.*;
import org.junit.platform.commons.support.AnnotationSupport;

import java.time.LocalDate;
import java.util.*;
import java.util.stream.IntStream;


public class UserExtension implements BeforeEachCallback, AfterEachCallback, ParameterResolver {

    public static final ExtensionContext.Namespace NAMESPACE = ExtensionContext.Namespace.create(UserExtension.class);
    @Inject
    private CountryRepository countryRepository;
    @Inject
    private UserRepository userRepository;
    @Inject
    private PhotoRepository photoService;

    public UserExtension() {
        GuiceExtension.injectMembers(this);
    }

    @Override
    public void beforeEach(ExtensionContext extensionContext) {
        AnnotationSupport.findAnnotation(
            extensionContext.getRequiredTestMethod(),
            TUser.class
        ).ifPresent(tUserAnno -> {
            TestUser createdUser = createTUser(tUserAnno);
            extensionContext.getStore(NAMESPACE).put(extensionContext.getUniqueId(), createdUser);
        });
    }

    @Override
    public void afterEach(ExtensionContext extensionContext) {
        TestUser createdUser = extensionContext.getStore(NAMESPACE).get(extensionContext.getUniqueId(), TestUser.class);
        if (createdUser != null) {
            deleteUsers(createdUser.getFriends());
            deleteUsers(createdUser.getIncomeInvitations());
            deleteUsers(createdUser.getOutcomeInvitations());
            deleteUsers(createdUser.getAllPeople());
            deleteUser(createdUser);
        }
    }

    @Override
    public boolean supportsParameter(ParameterContext parameterContext, ExtensionContext extensionContext)
        throws ParameterResolutionException {
        return parameterContext.getParameter().getType().isAssignableFrom(TestUser.class)
            && extensionContext.getRequiredTestMethod().isAnnotationPresent(TUser.class);
    }

    @Override
    public TestUser resolveParameter(ParameterContext parameterContext, ExtensionContext extensionContext)
        throws ParameterResolutionException {
        return extensionContext.getStore(NAMESPACE).get(extensionContext.getUniqueId(), TestUser.class);
    }

    public static TestUser getTestUser() {
        final ExtensionContext context = TestMethodContextExtension.context();
        return context.getStore(NAMESPACE).get(context.getUniqueId(), TestUser.class);
    }


    private void deleteUsers(List<TestUser> users) {
        users.forEach(this::deleteUser);
    }

    public void deleteUser(TestUser testUser) {
        testUser.getPhotos().forEach(s -> photoService.deletePhoto(s.getId()));
        testUser.getPhotos().stream()
            .flatMap(photo -> photo.getLikes().stream())
            .forEach(like -> {
                userRepository.deleteUser(like.getUserId());
            });
        userRepository.deleteUser(testUser.getId());
    }

    public TestUser createTUser(TUser tUser) {
        String username = tUser.username().isEmpty()
            ? Generator.genUsername()
            : tUser.username();
        String password = tUser.password().isEmpty()
            ? "123"
            : tUser.password();

        byte[] avatar = tUser.avatar().toBase64Bytes();
        TestUser createdUser = Generator.genTUser()
            .setUsername(username)
            .setPassword(password)
            .setCountryCode(tUser.country().getCode())
            .setAvatar(avatar);
        createTUser(createdUser, tUser.photos());

        fillOtherUsers(createdUser, tUser);
        return createdUser;
    }

    private void fillOtherUsers(TestUser currentUser, TUser tUser) {
        fillOtherUsers(currentUser, tUser.friends(), FriendStatus.FRIEND);
        fillOtherUsers(currentUser, tUser.incomeInvite(), FriendStatus.INVITATION_RECEIVED);
        fillOtherUsers(currentUser, tUser.outcomeInvite(), FriendStatus.INVITATION_SENT);
        fillOtherUsers(currentUser, tUser.allPeople(), FriendStatus.NOT_FRIEND);
    }

    private void fillOtherUsers(
        TestUser currentUser,
        TUsers TUsers,
        FriendStatus status
    ) {
        int quantity = TUsers.quantity();
        if (quantity < 1) {
            return;
        }
        TUsDetails[] personDetails = TUsers.userDetails();
        Iterator<TUsDetails> personDetailsIterator = Arrays.asList(personDetails).iterator();

        List<TestUser> tUsers = IntStream.range(0, quantity)
            .mapToObj(i -> {
                TestUser tUser = Generator.genTUser();
                TPhoto[] photos = personDetailsIterator.hasNext()
                    ? personDetailsIterator.next().photos()
                    : null;
                createTUser(tUser, photos);
                tUser.setFriendStatus(status);
                return tUser;
            })
            .toList();

        if (status == FriendStatus.FRIEND) {
            tUsers.forEach(tUser -> userRepository.createFriendship(currentUser.getId(), tUser.getId(), false));
            currentUser.getFriends().addAll(tUsers);
        } else if (status == FriendStatus.INVITATION_RECEIVED) {
            tUsers.forEach(tUser -> userRepository.createFriendship(tUser.getId(), currentUser.getId(), true));
            currentUser.getIncomeInvitations().addAll(tUsers);
        } else if (status == FriendStatus.INVITATION_SENT) {
            tUsers.forEach(tUser -> userRepository.createFriendship(currentUser.getId(), tUser.getId(), true));
            currentUser.getOutcomeInvitations().addAll(tUsers);
        } else if (status == FriendStatus.NOT_FRIEND) {
            currentUser.getAllPeople().addAll(tUsers);
        }
    }

    private void createTUser(TestUser tUser, TPhoto[] photos) {
        createTUser(tUser);
        if (ArrayUtils.isNotEmpty(photos)) {
            List<TestPhoto> testPhoto = createPhotos(tUser.getId(), photos);
            tUser.getPhotos().addAll(testPhoto);
        }
    }

    private void createTUser(TestUser tUser) {
        userRepository.createAuthUser(tUser.getDefaultAuthUser());
        UserdataUserEntity userdataUser = userRepository.createInUserdata(tUser.getUserdataUser());
        CountryEntity userCountry = countryRepository.findCountryByCode(tUser.getCountryCode());

        tUser.setId(userdataUser.getId());
        tUser.setCountry(CountryMapper.toTestCountry(userCountry));
    }

    public List<TestPhoto> createPhotos(UUID userId, TPhoto[] photos) {
        List<TestPhoto> createdPhotos = new ArrayList<>();
        for (TPhoto photoParameters : photos) {
            CountryEntity photoCountry = countryRepository.findCountryByCode(photoParameters.countryCode().getCode());
            String photoDescription = photoParameters.description().isBlank()
                ? Generator.genUUID()
                : photoParameters.description();
            TestPhoto createdPhoto = photoService.createPhoto(userId,
                photoParameters.countryCode().getCode(),
                photoParameters.image().toBase64Bytes(),
                photoDescription
            );
            createdPhoto.setCountry(CountryMapper.toTestCountry(photoCountry));

            List<TestLike> likes = new ArrayList<>();
            for (int i = 0; i < photoParameters.likes(); i++) {
                TestUser likeUser = Generator.genTUser();
                likeUser.setUsername(Generator.genUUID());
                likeUser.setFirstname(Generator.genUUID());
                likeUser.setLastname(Generator.genUUID());
                createTUser(likeUser);
                LocalDate now = LocalDate.now();
                photoService.likePhoto(likeUser.getId(), createdPhoto.getId(), now);
                likes.add(new TestLike(likeUser.getId(), now.atStartOfDay()));
            }
            createdPhoto.setLikes(likes);
            createdPhotos.add(createdPhoto);
        }
        return createdPhotos;
    }
}
