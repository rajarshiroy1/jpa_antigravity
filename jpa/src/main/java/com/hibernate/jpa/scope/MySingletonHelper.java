package com.hibernate.jpa.scope;

import org.springframework.stereotype.Component;

@Component
public class MySingletonHelper {
    public MySingletonHelper() {
        System.out.println("[MySingletonHelper] Created (Singleton Scope)");
    }

    public void doSomething() {
        System.out.println("[MySingletonHelper] Singleton helper is processing task.");
    }
}
