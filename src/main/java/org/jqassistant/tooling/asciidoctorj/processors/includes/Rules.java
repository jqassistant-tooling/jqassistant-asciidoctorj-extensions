package org.jqassistant.tooling.asciidoctorj.processors.includes;

import java.util.List;

import org.jqassistant.tooling.asciidoctorj.freemarker.TemplateRepo;
import org.jqassistant.tooling.asciidoctorj.reportrepo.ReportRepo;

public class Rules extends AbstractIncludeProcessor {

    public Rules(ReportRepo repo, TemplateRepo templateRepo) {
        super(repo, templateRepo, "Rules", List.of("RulesConstraint", "RulesConcept"));
    }
}
