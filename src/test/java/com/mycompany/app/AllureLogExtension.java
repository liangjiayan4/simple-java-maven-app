package com.mycompany.app;

import io.qameta.allure.Allure;
import org.junit.jupiter.api.extension.AfterEachCallback;
import org.junit.jupiter.api.extension.BeforeEachCallback;
import org.junit.jupiter.api.extension.ExtensionContext;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.OutputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;

/**
 * 捕获每个测试用例执行期间的 stdout/stderr，
 * 并在用例结束时作为名为 "log" 的文本附件写入 Allure 报告。
 */
public class AllureLogExtension implements BeforeEachCallback, AfterEachCallback {

    private static final ExtensionContext.Namespace NAMESPACE =
            ExtensionContext.Namespace.create(AllureLogExtension.class);
    private static final String CAPTURE_KEY = "logCapture";

    @Override
    public void beforeEach(ExtensionContext context) {
        ByteArrayOutputStream buffer = new ByteArrayOutputStream();
        PrintStream originalOut = System.out;
        PrintStream originalErr = System.err;
        PrintStream teeOut = new PrintStream(new TeeOutputStream(buffer, originalOut), true, StandardCharsets.UTF_8);
        PrintStream teeErr = new PrintStream(new TeeOutputStream(buffer, originalErr), true, StandardCharsets.UTF_8);

        System.setOut(teeOut);
        System.setErr(teeErr);

        context.getStore(NAMESPACE).put(CAPTURE_KEY,
                new LogCapture(buffer, originalOut, originalErr, teeOut, teeErr));
    }

    @Override
    public void afterEach(ExtensionContext context) {
        LogCapture capture = context.getStore(NAMESPACE).remove(CAPTURE_KEY, LogCapture.class);
        if (capture == null) {
            return;
        }

        System.setOut(capture.originalOut);
        System.setErr(capture.originalErr);
        capture.teeOut.flush();
        capture.teeErr.flush();

        String log = capture.buffer.toString(StandardCharsets.UTF_8);
        Allure.addAttachment("log", "text/plain", log);
    }

    private static final class LogCapture {
        private final ByteArrayOutputStream buffer;
        private final PrintStream originalOut;
        private final PrintStream originalErr;
        private final PrintStream teeOut;
        private final PrintStream teeErr;

        private LogCapture(ByteArrayOutputStream buffer,
                           PrintStream originalOut,
                           PrintStream originalErr,
                           PrintStream teeOut,
                           PrintStream teeErr) {
            this.buffer = buffer;
            this.originalOut = originalOut;
            this.originalErr = originalErr;
            this.teeOut = teeOut;
            this.teeErr = teeErr;
        }
    }

    /**
     * 同时写入捕获缓冲区和原始输出流，保证控制台（Jenkins 日志）仍能看到输出。
     */
    private static final class TeeOutputStream extends OutputStream {
        private final OutputStream first;
        private final OutputStream second;

        private TeeOutputStream(OutputStream first, OutputStream second) {
            this.first = first;
            this.second = second;
        }

        @Override
        public void write(int b) throws IOException {
            first.write(b);
            second.write(b);
        }

        @Override
        public void write(byte[] b, int off, int len) throws IOException {
            first.write(b, off, len);
            second.write(b, off, len);
        }

        @Override
        public void flush() throws IOException {
            first.flush();
            second.flush();
        }
    }
}
