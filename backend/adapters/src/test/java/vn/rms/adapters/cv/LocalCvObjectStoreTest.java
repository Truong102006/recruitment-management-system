package vn.rms.adapters.cv;

import static org.assertj.core.api.Assertions.assertThat;

import java.nio.file.Path;
import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class LocalCvObjectStoreTest {
    @TempDir Path root;

    @Test
    void verifiesExistingNodeSignedUrlAndRejectsTampering() {
        LocalCvObjectStore store = new LocalCvObjectStore(root, "example-session-secret-long-enough", "");
        String token = "eyJrIjoiY3YvZXhhbXBsZS9pdGVtL2F0dGVtcHQiLCJ2IjoidmVyc2lvbi0xIiwiZXhwIjo0MTAyNDQ0ODAwMDAwfQ"
                + ".VxcJieAxjtHfHXM_yCSf3f5sXRQmxbyjP0YuNz5s8Xw";
        assertThat(store.verifySignedDownload(token)).contains(
                new CvObjectStore.SignedObject("cv/example/item/attempt", "version-1"));
        assertThat(store.verifySignedDownload(token + "x")).isEmpty();
    }

    @Test
    void generatedSignedUrlMatchesNodeSerializationAndHmacAtSameClock() {
        Clock clock = Clock.fixed(Instant.ofEpochMilli(1767225600000L), ZoneOffset.UTC);
        LocalCvObjectStore store = new LocalCvObjectStore(root, "example-session-secret-long-enough", "", clock);
        assertThat(store.signedDownload("cv/example/item/attempt", "version-1", 300)).isEqualTo(
                "/api/cv/signed/eyJrIjoiY3YvZXhhbXBsZS9pdGVtL2F0dGVtcHQiLCJ2IjoidmVyc2lvbi0xIiwiZXhwIjoxNzY3MjI1OTAwMDAwfQ"
                        + ".xPqUiL2LH9ADdlNRhGKrpY_e6IybHiaYcBy-bkd5IwA");
    }
}
