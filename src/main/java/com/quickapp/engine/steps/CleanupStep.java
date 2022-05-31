package com.quickapp.engine.steps;

import com.quickapp.engine.context.ExecutionContext;
import com.quickapp.engine.context.QuickappProperties;
import com.quickapp.engine.utils.DirectoryUtils;
import lombok.extern.slf4j.Slf4j;

@Slf4j
public class CleanupStep implements Step {

    @Override
    public void execute(ExecutionContext context) {
        log.info("Cleaning up...");
        QuickappProperties properties = context.getProperties();

        DirectoryUtils.removeDir(properties.getTarget().getTmpRepo());
        properties.getSource().getGitTemplate()
                .ifPresent(gitTemplate -> DirectoryUtils.removeDir(gitTemplate.getTmpDirectory()));

        log.debug("Cleaning up finished");
    }
}
