package com.edwardjones.droolsdemo.services;


import com.edwardjones.droolsdemo.config.DroolsConfig;
import org.kie.api.KieServices;
import org.kie.api.builder.KieBuilder;
import org.kie.api.builder.KieFileSystem;
import org.kie.api.builder.Results;
import org.kie.api.definition.rule.Rule;
import org.kie.api.KieBase;
import org.kie.api.runtime.KieContainer;
import org.kie.api.definition.KiePackage;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.time.Instant;
import java.util.*;

@Service
public class RuleService {

    private final DroolsConfig droolsConfig;
    private final String rulesDir;
    private final String rulePackage;

    public RuleService(DroolsConfig droolsConfig,
                       @Value("${drools.rulesDir}") String rulesDir,
                       @Value("${drools.package}") String rulePackage) {
        this.droolsConfig = droolsConfig;
        this.rulesDir = rulesDir;
        this.rulePackage = rulePackage;
    }

    public void addRuleToSingleFile(String ruleBody) throws IOException {
        File target = new File(rulesDir, "main.drl");
        if (!target.exists()) {
            try (FileWriter fw = new FileWriter(target, false)) {
                fw.write("package " + rulePackage + "\n\n");
            }
        }
        try (FileWriter fw = new FileWriter(target, true)) {
            fw.write("\n");
            fw.write(ruleBody.trim());
            fw.write("\n");
        }
        droolsConfig.rebuild();
    }


    public List<Map<String, String>> listRules() {
        KieServices ks = KieServices.Factory.get();
        KieFileSystem kfs = ks.newKieFileSystem();

        File dir = new File(rulesDir);
        File[] drls = dir.listFiles((d, n) -> n.endsWith(".drl"));
        if (drls == null || drls.length == 0) {
            throw new IllegalStateException("No DRL files found in " + dir.getAbsolutePath());
        }
        for (File f : drls) {
            kfs.write(org.kie.internal.io.ResourceFactory.newFileResource(f));
        }

        KieBuilder builder = ks.newKieBuilder(kfs);
        builder.buildAll();

        Results res = builder.getResults();
        if (res.hasMessages(org.kie.api.builder.Message.Level.ERROR)) {
            throw new IllegalStateException("Drools compile errors:\n" + res.getMessages());
        }

        KieContainer kc = ks.newKieContainer(ks.getRepository().getDefaultReleaseId());
        org.kie.api.KieBase kb = kc.getKieBase();
        List<Map<String, String>> out = new ArrayList<>();
        for (org.kie.api.definition.KiePackage pkg : kb.getKiePackages()) {
            for (org.kie.api.definition.rule.Rule r : pkg.getRules()) {
                out.add(Map.of("package", pkg.getName(), "name", r.getName()));
            }
        }
        return out;
    }
}
