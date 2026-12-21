package vn.rms.adapters.cv;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.net.InetSocketAddress;
import java.net.Socket;
import java.nio.ByteBuffer;
import java.nio.charset.StandardCharsets;

/** Bounded PDF structure checks and optional ClamAV INSTREAM inspection. */
public final class PdfSafetyInspector {
    public enum Verdict { CLEAN, MALFORMED, ENCRYPTED, MALWARE }

    private static final int MAX_BYTES = 10_485_760;
    private static final String EICAR = "X5O!P%@AP[4\\PZX54(P^)7CC)7}$EICAR-STANDARD-ANTIVIRUS-TEST-FILE!$H+H*";
    private final String clamHost;
    private final int clamPort;
    private final int timeoutMillis;

    public PdfSafetyInspector() {
        this(null, 0, 5_000);
    }

    public PdfSafetyInspector(String clamHost, int clamPort, int timeoutMillis) {
        this.clamHost = clamHost;
        this.clamPort = clamPort;
        this.timeoutMillis = timeoutMillis;
    }

    public Verdict inspect(byte[] bytes) {
        if (bytes == null || bytes.length < 8 || bytes.length > MAX_BYTES) return Verdict.MALFORMED;
        String text = new String(bytes, StandardCharsets.ISO_8859_1);
        if (!text.matches("(?s)^%PDF-[0-9]\\.[0-9].*")) return Verdict.MALFORMED;
        if (text.contains(EICAR)) return Verdict.MALWARE;
        if (text.matches("(?s).*?/Encrypt(?:\\s|/|<|\\[).*")) return Verdict.ENCRYPTED;
        String tail = text.substring(Math.max(0, text.length() - 2048));
        if (!tail.contains("%%EOF") || !text.matches("(?s).*(?:\\bendobj\\b|\\bstartxref\\b|\\btrailer\\b|/Root\\b).*")) {
            return Verdict.MALFORMED;
        }
        return clamHost == null || clamHost.isBlank() ? Verdict.CLEAN : scanWithClamAv(bytes);
    }

    private Verdict scanWithClamAv(byte[] bytes) {
        try (Socket socket = new Socket()) {
            socket.connect(new InetSocketAddress(clamHost, clamPort), timeoutMillis);
            socket.setSoTimeout(timeoutMillis);
            var output = socket.getOutputStream();
            var input = socket.getInputStream();
            output.write("zINSTREAM\0".getBytes(StandardCharsets.US_ASCII));
            for (int offset = 0; offset < bytes.length; offset += 65_536) {
                int length = Math.min(65_536, bytes.length - offset);
                output.write(ByteBuffer.allocate(4).putInt(length).array());
                output.write(bytes, offset, length);
            }
            output.write(new byte[] {0, 0, 0, 0});
            output.flush();
            ByteArrayOutputStream response = new ByteArrayOutputStream();
            byte[] chunk = new byte[256];
            int read;
            while ((read = input.read(chunk)) >= 0) response.write(chunk, 0, read);
            String verdict = response.toString(StandardCharsets.UTF_8).replace("\0", "").trim();
            if (verdict.endsWith("OK")) return Verdict.CLEAN;
            if (verdict.contains("FOUND")) return Verdict.MALWARE;
            throw new IllegalStateException("Unexpected ClamAV response");
        } catch (IOException exception) {
            throw new IllegalStateException("CV scanner unavailable", exception);
        }
    }
}
