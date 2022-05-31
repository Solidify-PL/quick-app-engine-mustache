# Description 

This is a QA-Engine.

It is a simple command-line Java application. It transforms templates and parameters into working projects. 

# Configuration

QA-Engine requires two files to be passed in params to be able to run:
 - pr - (properties) path to the YML properties to configure the behavior of the QA-Engine application
 - pa - (parameters) path to the JSON parameters file that is being used to full templates with required data.

## Example

java -jar app.jar -pr application.yml -pa params.yml

## Properties file

Properties file must be in YML format

| parameter name | required | description |
| -------------- | -------- | ------------| 
| source.directory | mutually exclusive with source.git-template | should contain valid template to compile (with manifest)
| source.git-template | mutually exclusive with source.directory | defines the details of the GIT repository connection to clone the template from
| source.git-template.url | yes | address to the GIT repository that contains template/s
| source.git-template.sub-dir | no | subdirectory that contains required template. Can be used to pick templates, whilst storing multiple templates in one repository
| source.git-template.tmp-directory | no (default: tmp) | defines the temporary output directory to GIT clone repository to
| target.tmp-directory | no (default: tmpDir) | defines the temporary output directory for compiled project
| target.name | no (default: project) | defines name of the zipped project (default - 'project.zip')
| target.destination | yes | defines the output directory where the zipped project will be stored

