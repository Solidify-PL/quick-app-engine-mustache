package com.quickapp.engine.context;

import com.google.common.base.Preconditions;
import com.quickapp.engine.utils.FileBrowser;

import java.util.Map;
import java.util.Optional;

public class ExecutionContext {

    private QuickappProperties properties;
    private Manifest manifest;
    private Map<String, String> parameters;

    public QuickappProperties getProperties() {
        return Preconditions.checkNotNull(properties, "QuickappProperties has to be loaded at this point.");
    }

    public Manifest getManifest() {
        return Preconditions.checkNotNull(manifest, "Manifest has to be loaded at this point.");
    }

    public Map<String, String> getParameters() {
        return Preconditions.checkNotNull(parameters, "Parameters have to be loaded at this point.");
    }

    public void setProperties(QuickappProperties properties) {
        Preconditions.checkArgument(this.properties == null, "QuickappProperties was already loaded.");
        this.properties = properties;
    }

    public void setManifest(Manifest manifest) {
        Preconditions.checkArgument(this.manifest == null, "Manifest was already loaded.");
        this.manifest = manifest;
    }

    public void setParameters(Map<String, String> parameters) {
        Preconditions.checkArgument(this.parameters == null, "Parameters were already loaded.");
        this.parameters = parameters;
    }

    public FileBrowser getSourceDirectory() {
        QuickappProperties.Source source = getProperties().getSource();

        Optional<FileBrowser> directory = source.getDirectory();
        Optional<QuickappProperties.GitTemplate> gitTemplate = source.getGitTemplate();

        if (directory.isPresent()) {
            return directory.get();
        } else if (gitTemplate.isPresent()) {
            return new FileBrowser(gitTemplate.get().getTmpDirectory())
                    .cd(gitTemplate.get().getSubDir());
        } else {
            throw new IllegalStateException("Neither 'directory' nor 'gitTemplate' was set.");
        }
    }

    public FileBrowser getTargetDirectory() {
        return new FileBrowser(getProperties().getTarget().getTmpRepo());
    }
}
