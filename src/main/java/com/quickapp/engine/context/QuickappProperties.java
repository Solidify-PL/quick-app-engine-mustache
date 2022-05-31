package com.quickapp.engine.context;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.quickapp.engine.utils.DirectoryUtils;
import com.quickapp.engine.utils.FileBrowser;
import lombok.Getter;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;

import java.io.File;
import java.util.Optional;

import static com.google.common.base.Preconditions.checkArgument;
import static com.google.common.base.Preconditions.checkNotNull;

@Slf4j
@Getter
public class QuickappProperties {

    private static final String REFER_TO_README = "Please, refer to the README 'How to use' section.";

    /**
     * Defines the source properties of template.
     */
    private final Source source;

    /**
     * Defines the details about produced project.
     */
    private final Target target;

    @JsonCreator
    public QuickappProperties(
            @JsonProperty("source") Source source,
            @JsonProperty("target") Target target) {
        this.source = checkNotNull(source, "Property 'source' cannot be null. %s", REFER_TO_README);
        this.target = checkNotNull(target, "Property 'target' cannot be null. %s", REFER_TO_README);
    }

    /**
     * Defined possible sources of the template - GIT repository to clone or already prepared directory.
     */
    @Getter
    public static class Source {

        /**
         * Defines the GIT repository to clone the template from.
         */
        private final Optional<GitTemplate> gitTemplate;

        /**
         * Directory where template is located.
         */
        private final Optional<FileBrowser> directory;

        @JsonCreator
        private Source(
                @JsonProperty("git-template") GitTemplate gitTemplate,
                @JsonProperty("directory") String directory) {

            if (StringUtils.isEmpty(directory)) {
                this.gitTemplate = Optional.ofNullable(gitTemplate);
                this.directory = Optional.empty();
            } else {
                this.gitTemplate = Optional.empty();
                this.directory = Optional.of(directory).map(FileBrowser::new);
            }
        }
    }

    /**
     * Allows to define GIT repository to get the templates from.
     */
    @Getter
    public static class GitTemplate {

        public static final String TMP = "tmp";

        /**
         * Required. The URL of the cloned template repository.
         */
        private final String url;


        /**
         * Subdirectory of cloned repository. It allows storing multiple templates within one repository.
         * By default it is empty.
         */
        private final String subDir;

        /**
         * Temporary directory where GIT repository will be cloned into. By default it is 'tmp'.
         */
        File tmpDirectory;

        @JsonCreator
        public GitTemplate(
                @JsonProperty("url") String url,
                @JsonProperty("sub-dir") String subDir,
                @JsonProperty("tmp-directory") String tmpDirectory) {
            checkArgument(StringUtils.isNotEmpty(url), "Property 'source.git-template.url' cannot be empty. It has" +
                    " to point to git repository with template. %s", REFER_TO_README);
            this.url = url;
            this.subDir = getOptionalSubdirectory(subDir);
            this.tmpDirectory = DirectoryUtils.createDirectoryIfNotExists(tmpDirectory == null ? TMP : tmpDirectory);
        }

        private String getOptionalSubdirectory(String subDir) {
            if (StringUtils.isEmpty(subDir)) {
                return "";
            }

            if (subDir.startsWith(File.separator)) {
                return subDir;
            }

            return File.separator + subDir;
        }
    }

    /**
     * Defines the created project location and name.
     */
    @Getter
    public static class Target {

        public static final String TMP_REPO = "tmpRepo";
        public static final String DEFAULT_NAME = "project";

        /**
         * Required. Target directory, where project ZIP will be stored.
         */
        private final File destination;

        /**
         * Temporary place, where template will be assembled and zipped. By default it is 'tmpRepo'.
         */
        private final File tmpRepo;

        /**
         * Generated project ZIP name. By default it is 'project.zip'.
         */
        private final String name;

        @JsonCreator
        public Target(
                @JsonProperty("name") String name,
                @JsonProperty("tmp-directory") String tmpRepo,
                @JsonProperty("destination") String destination) {

            checkArgument(StringUtils.isNotEmpty(destination), "Property 'target.destination' cannot be empty. It has " +
                    "to point to the target directory where template will be compiled to. %s", REFER_TO_README);

            this.destination = DirectoryUtils.createDirectoryIfNotExists(destination);
            this.tmpRepo = DirectoryUtils.createDirectoryIfNotExists(tmpRepo == null ? TMP_REPO : tmpRepo);
            this.name = StringUtils.isEmpty(name) ? DEFAULT_NAME : name;
        }
    }
}
