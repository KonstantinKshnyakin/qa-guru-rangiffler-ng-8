package guru.qa.rangiffler.tests.e2e.testdata;

import guru.qa.rangiffler.tests.e2e.utils.IOUtil;
import lombok.Getter;
import lombok.RequiredArgsConstructor;

import java.nio.charset.StandardCharsets;

@Getter
@RequiredArgsConstructor
public enum Images {

    CALIFORNIA_PHOTO("California.jpg"),
    CHINA_PHOTO("China.jpg"),
    DEFAULT_AVATAR("defaultAvatar.png"),
    DOG_AVATAR("dog.png");

    private final String fileName;

    public String toBase64String() {
        return IOUtil.getImageAsBase64(fileName);
    }

    public byte[] toBase64Bytes() {
        return toBase64String().getBytes(StandardCharsets.UTF_8);
    }
}
