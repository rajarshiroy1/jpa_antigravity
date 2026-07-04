package com.hibernate.jpa.scope;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.config.ConfigurableBeanFactory;
import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Component;

import java.util.UUID;

@Component
@Scope(ConfigurableBeanFactory.SCOPE_PROTOTYPE)
public class PrototypeBean {

    private final String instanceId;

    @Autowired
    private MySingletonHelper singletonHelper;

    public PrototypeBean() {
        this.instanceId = UUID.randomUUID().toString().substring(0, 8);
        System.out.println("[PrototypeBean] Constructor called. Created instance: " + instanceId);
    }

    public String getInstanceId() {
        return instanceId;
    }

    public void execute() {
        System.out.println("[PrototypeBean-" + instanceId + "] executing. Accessing singleton helper...");
        singletonHelper.doSomething();
    }
}
