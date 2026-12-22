package org.jqassistant.tooling.asciidoctorj.freemarker;

import java.io.File;
import java.io.IOException;
import java.util.TimeZone;

import freemarker.cache.ClassTemplateLoader;
import freemarker.cache.FileTemplateLoader;
import freemarker.cache.MultiTemplateLoader;
import freemarker.cache.TemplateLoader;
import freemarker.template.Configuration;
import freemarker.template.Template;
import freemarker.template.TemplateExceptionHandler;
import lombok.extern.slf4j.Slf4j;
import org.jqassistant.tooling.asciidoctorj.processors.attributes.ProcessAttributes;

@Slf4j
public class TemplateRepoImpl implements TemplateRepo {

    Configuration cfg;
    TemplateLoader defaultLoader;

    public TemplateRepoImpl() {
        defaultLoader = new ClassTemplateLoader(getClass().getClassLoader(), "templates");
        cfg = setupFreemarker();
    }

    @Override
    public Template findTemplate(ProcessAttributes attributes, String templateName) {
        if (!cfg.isTemplateLoaderExplicitlySet()) {
            String templatesPath = attributes.getTemplatesPath();
            if (templatesPath != null) {
                TemplateLoader fileTemplateLoader;
                try {
                    fileTemplateLoader = new FileTemplateLoader(new File(templatesPath), false);
                } catch (IOException e) {
                    throw new IllegalArgumentException("Cannot locate templates path '" + templatesPath + "'.", e);
                }
                MultiTemplateLoader mtl = new MultiTemplateLoader(new TemplateLoader[] { fileTemplateLoader, defaultLoader });
                cfg.setTemplateLoader(mtl);
                log.info(
                        "Template loading location set to {}. If template is not defined in this location, the extension will default to the respective default template.",
                        templatesPath);
            } else {
                cfg.setTemplateLoader(defaultLoader);
                log.info("Template loading is set default templates. If you want to define your own templates, check the README.adoc for this extension");
            }
        }

        Template template;
        try {
            template = cfg.getTemplate(templateName);
        } catch (Exception e) {
            throw new IllegalStateException(
                    "No valid Template with name \"" + templateName + "\" found neither in custom template location nor in default template location");
        }
        log.debug("Template {} loaded", templateName);
        return template;
    }

    private Configuration setupFreemarker() {
        /*Setup Freemarker Configuration*/
        Configuration temporaryCfg = new Configuration(Configuration.VERSION_2_3_32);
        temporaryCfg.setDefaultEncoding("UTF-8");
        temporaryCfg.setTemplateExceptionHandler(TemplateExceptionHandler.RETHROW_HANDLER);
        temporaryCfg.setLogTemplateExceptions(false);
        temporaryCfg.setWrapUncheckedExceptions(true);
        temporaryCfg.setFallbackOnNullLoopVariable(false);
        temporaryCfg.setSQLDateAndTimeTimeZone(TimeZone.getDefault());

        return temporaryCfg;
    }
}
