package com.edwardjones.droolsdemo.config;


import org.kie.api.KieServices;
import org.kie.api.builder.*;
import org.kie.api.runtime.KieContainer;
import org.kie.internal.io.ResourceFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;

import java.io.File;
import java.util.concurrent.atomic.AtomicReference;

@Configuration
public class DroolsConfig {

    private final AtomicReference<KieContainer> containerRef = new AtomicReference<>();
    private final KieServices ks = KieServices.Factory.get();

    @Value("${drools.rulesDir}")
    private String rulesDir;

    public synchronized void rebuild() {
        KieFileSystem kfs = ks.newKieFileSystem();

        File dir = new File(rulesDir);
        File[] files = dir.listFiles((d, name) -> name.endsWith(".drl"));
        if (files != null) {
            for (File f : files) {
                kfs.write(ResourceFactory.newFileResource(f));
            }
        }

        KieBuilder kieBuilder = ks.newKieBuilder(kfs);
        kieBuilder.buildAll();

        Results results = kieBuilder.getResults();

        if (results.hasMessages(Message.Level.ERROR)) {
            throw new IllegalStateException("Drools build errors: " + results.getMessages());
        }

        KieContainer kieContainer = ks.newKieContainer(ks.getRepository().getDefaultReleaseId());
        containerRef.set(kieContainer);
    }

    public KieContainer getContainer() {
        KieContainer kc = containerRef.get();
        if (kc == null) {
            rebuild();
            kc = containerRef.get();
        }
        return kc;
    }
}
