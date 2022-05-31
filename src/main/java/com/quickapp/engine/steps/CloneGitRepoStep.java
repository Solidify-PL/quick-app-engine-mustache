package com.quickapp.engine.steps;

import com.quickapp.engine.context.ExecutionContext;
import com.quickapp.engine.context.QuickappProperties;
import lombok.extern.slf4j.Slf4j;
import org.eclipse.jgit.api.Git;
import org.eclipse.jgit.api.errors.GitAPIException;

import java.io.File;
import java.util.Optional;

@Slf4j
public class CloneGitRepoStep implements Step {

    @Override
    public void execute(ExecutionContext context) {
        log.info("Cloning repository from GIT...");
        QuickappProperties properties = context.getProperties();

        Optional<QuickappProperties.GitTemplate> gitTemplate = properties.getSource().getGitTemplate();
        if (gitTemplate.isEmpty()) {
            log.info("Skipping clone repository from git");
            return;
        }

        String url = gitTemplate.get().getUrl();
        File tmpDirectory = gitTemplate.get().getTmpDirectory();

        try {
            Git.cloneRepository()
                    .setURI(url)
                    .setDirectory(tmpDirectory)
                    .call()
                    .close();
        } catch (GitAPIException ex) {
            log.error("Could not clone GIT repository from URL '{}'. Cause: {}", url, ex.getMessage(), ex);
            throw new IllegalStateException("Could not clone git repository from URL '" + url + "'. Cause: "
                    + ex.getMessage(), ex);
        }

        log.debug("GIT Repository cloned from URL '{}' into temporary directory '{}'", url, tmpDirectory);
    }
}
