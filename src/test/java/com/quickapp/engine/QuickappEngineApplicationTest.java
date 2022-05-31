package com.quickapp.engine;

import com.quickapp.engine.utils.Archive;
import org.apache.commons.io.FileUtils;
import org.assertj.core.util.Lists;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.io.File;
import java.io.IOException;
import java.util.LinkedList;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

class QuickappEngineApplicationTest {

    private static final File PROJECT_ZIP_FILE = new File("target/project.zip");
    private static final File TARGET_DIRECTORY = new File("target");

    private static final List<String> EXAMPLE_TEMPLATE_FIELS = Lists.newArrayList(
            "copiedFile.txt",
            "exampleFile.txt",
            "This is example/directory.txt",
            "This is example.txt"
    );

    private static final List<String> GRADLE_EXPECTED_FILES = Lists.newArrayList(
            ".gitignore",
            "build.gradle",
            "gradle/wrapper/gradle-wrapper.jar",
            "gradle/wrapper/gradle-wrapper.properties",
            "gradlew",
            "gradlew.bat",
            "settings.gradle",
            "src/main/java/com/test/app/Application.java",
            "src/main/resources/application.properties",
            "src/test/java/com/test/app/ApplicationTests.java");

    private static final List<String> MAVEN_EXPECTED_FILES = Lists.newArrayList(
            ".gitignore",
            ".mvn/wrapper/maven-wrapper.jar",
            ".mvn/wrapper/maven-wrapper.properties",
            ".mvn/wrapper/MavenWrapperDownloader.java",
            "mvnw",
            "mvnw.cmd",
            "pom.xml",
            "src/main/java/com/test/app/Application.java",
            "src/main/resources/application.properties",
            "src/test/java/com/test/app/ApplicationTests.java");

    @BeforeEach
    @AfterEach
    void cleanup() throws IOException {
        if (TARGET_DIRECTORY.exists()) {
            FileUtils.deleteDirectory(TARGET_DIRECTORY);
        }
    }

    @Test
    void should_Process_ExampleTemplate_FromDirectory() {
        // given
        QuickappEngineApplication.main(new String[]{
                "-pr", "classpath:example-template-from-directory-application.yml",
                "-pa", "classpath:parameters.json"
        });

        // when
        assertThat(PROJECT_ZIP_FILE).exists();
        List<String> zippedFiles = Archive.listFiles(PROJECT_ZIP_FILE);

        // then
        assertThat(zippedFiles).containsExactlyElementsOf(EXAMPLE_TEMPLATE_FIELS);
    }

    @Test
    void shouldProcess_ExampleTemplate_FromGit() {
        // given
        QuickappEngineApplication.main(new String[]{
                "-pr", "classpath:example-template-from-git-application.yml",
                "-pa", "classpath:parameters.json"
        });
        // when
        assertThat(PROJECT_ZIP_FILE).exists();
        List<String> zippedFiles = Archive.listFiles(PROJECT_ZIP_FILE);

        // then
        assertThat(zippedFiles).containsExactlyElementsOf(EXAMPLE_TEMPLATE_FIELS);
    }

    @Test
    void shouldProcess_GradleProject_FromDirectory() {
        // given
        QuickappEngineApplication.main(new String[]{
                "-pr", "classpath:gradle-java8-spring-from-directory-application.yml",
                "-pa", "classpath:parameters.json"
        });

        // when
        assertThat(PROJECT_ZIP_FILE).exists();
        List<String> zippedFiles = Archive.listFiles(PROJECT_ZIP_FILE);

        // then
        LinkedList<String> copied = new LinkedList<>(GRADLE_EXPECTED_FILES);
        copied.remove(".gitignore"); // gradle does not move .gitignore to build directory
        assertThat(zippedFiles).containsExactlyElementsOf(copied);
    }

    @Test
    void shouldProcess_GradleProject_FromGit() {
        // given
        QuickappEngineApplication.main(new String[]{
                "-pr", "classpath:gradle-java8-spring-from-git-application.yml",
                "-pa", "classpath:parameters.json"
        });
        // when
        assertThat(PROJECT_ZIP_FILE).exists();
        List<String> zippedFiles = Archive.listFiles(PROJECT_ZIP_FILE);

        // then
        assertThat(zippedFiles).containsExactlyElementsOf(GRADLE_EXPECTED_FILES);
    }

    @Test
    void shouldProcess_MavenProject_FromDirectory() {
        // given
        QuickappEngineApplication.main(new String[]{
                "-pr", "classpath:maven-java8-spring-from-directory-application.yml",
                "-pa", "classpath:parameters.json"
        });

        // when
        assertThat(PROJECT_ZIP_FILE).exists();
        List<String> zippedFiles = Archive.listFiles(PROJECT_ZIP_FILE);

        // then
        LinkedList<String> copied = new LinkedList<>(MAVEN_EXPECTED_FILES);
        copied.remove(".gitignore"); // gradle does not move .gitignore to build directory
        assertThat(zippedFiles).containsExactlyElementsOf(copied);
    }

    @Test
    void shouldProcess_MavenProject_FromGit() {
        // given
        QuickappEngineApplication.main(new String[]{
                "-pr", "classpath:maven-java8-spring-from-git-application.yml",
                "-pa", "classpath:parameters.json"
        });
        // when
        assertThat(PROJECT_ZIP_FILE).exists();
        List<String> zippedFiles = Archive.listFiles(PROJECT_ZIP_FILE);

        // then
        assertThat(zippedFiles).containsExactlyElementsOf(MAVEN_EXPECTED_FILES);
    }
}