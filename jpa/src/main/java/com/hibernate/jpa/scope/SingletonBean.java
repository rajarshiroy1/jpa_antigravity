package com.hibernate.jpa.scope;

import org.springframework.beans.factory.ObjectProvider;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Lookup;
import org.springframework.stereotype.Component;

@Component
public class SingletonBean {

    // 1. Direct Injection (Causes the Scope Problem)
    @Autowired
    private PrototypeBean directlyInjectedPrototype;

    // 2. Injection via ObjectProvider (Solution 1)
    @Autowired
    private ObjectProvider<PrototypeBean> prototypeProvider;

    public SingletonBean() {
        System.out.println("[SingletonBean] Created (Singleton Scope)");
    }

    /**
     * Demonstrates the scoping problem with standard direct injection.
     */
    public String getDirectPrototypeId() {
        return directlyInjectedPrototype.getInstanceId();
    }

    /**
     * Solution 1: Dynamically fetches a fresh Prototype instance from the Spring container.
     */
    public String getProviderPrototypeId() {
        PrototypeBean freshBean = prototypeProvider.getObject();
        return freshBean.getInstanceId();
    }

    /**
     * Solution 2: Method Lookup (Spring overrides this method at runtime to return a fresh bean).
     * The method must be non-private and non-final.
     */
    @Lookup
    public PrototypeBean lookupPrototypeBean() {
        // Spring's runtime proxy overrides this return statement to query the BeanFactory.
        return null; 
    }

    public String getLookupPrototypeId() {
        PrototypeBean freshBean = lookupPrototypeBean();
        return freshBean.getInstanceId();
    }
}
