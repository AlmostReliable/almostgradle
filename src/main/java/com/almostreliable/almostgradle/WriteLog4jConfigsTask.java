package com.almostreliable.almostgradle;

import org.gradle.api.DefaultTask;
import org.gradle.api.file.DirectoryProperty;
import org.gradle.api.provider.MapProperty;
import org.gradle.api.provider.Property;
import org.gradle.api.tasks.Input;
import org.gradle.api.tasks.OutputDirectory;
import org.gradle.api.tasks.TaskAction;
import org.gradle.work.DisableCachingByDefault;

import org.slf4j.event.Level;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;

@DisableCachingByDefault
public abstract class WriteLog4jConfigsTask extends DefaultTask {

    private static final String TEMPLATE = "log4j2.xml";
    static final String UNIT_TEST_LOG4J_CONFIG = "unit_test.xml";

    @Input
    public abstract MapProperty<String, Level> getRootLevelsByFileName();

    @Input
    public abstract Property<Boolean> getConsoleColors();

    @OutputDirectory
    public abstract DirectoryProperty getOutputDirectory();

    @TaskAction
    public void write() throws IOException {
        var disableAnsi = String.valueOf(!getConsoleColors().get());
        var template = readTemplate().replace("$DISABLE_ANSI$", disableAnsi);
        var outputDirectory = getOutputDirectory().get().getAsFile().toPath();

        for (var entry : getRootLevelsByFileName().get().entrySet()) {
            var config = template.replace("$ROOT_LEVEL$", entry.getValue().name());
            Files.writeString(outputDirectory.resolve(entry.getKey()), config);
        }
    }

    private static String readTemplate() throws IOException {
        try (var stream = WriteLog4jConfigsTask.class.getResourceAsStream(TEMPLATE)) {
            if (stream == null) throw new IllegalStateException("missing log4j2 template " + TEMPLATE);
            return new String(stream.readAllBytes(), StandardCharsets.UTF_8);
        }
    }
}
