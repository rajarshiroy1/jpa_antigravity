package com.hibernate.jpa;

import com.hibernate.jpa.lifecycle.LifecycleBean;
import com.hibernate.jpa.scope.PrototypeBean;
import com.hibernate.jpa.scope.SingletonBean;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.ApplicationContext;
import org.springframework.stereotype.Component;

@Component
public class LifecycleAndScopeDemoRunner implements CommandLineRunner {

    @Autowired
    private ApplicationContext context;

    @Autowired
    private SingletonBean singletonBean;

    @Autowired
    private LifecycleBean lifecycleBean;

    @Override
    public void run(String... args) throws Exception {
        System.out.println("\n============================================================");
        System.out.println("     STARTING SPRING BEAN LIFECYCLE & SCOPES DEMO");
        System.out.println("============================================================\n");

        // 1. BEAN LIFECYCLE DEMONSTRATION
        System.out.println(">>> 1. SPRING BEAN LIFECYCLE CALLBACKS <<<");
        System.out.println("------------------------------------------");
        System.out.println("[Lifecycle] At this point, the ApplicationContext has initialized LifecycleBean.");
        System.out.println("[Lifecycle] Notice the order of logs printed in the console during startup:");
        System.out.println("   1. Constructor");
        System.out.println("   2. Dependency Injection (@Autowired)");
        System.out.println("   3. Aware interfaces (BeanNameAware, BeanFactoryAware, ApplicationContextAware)");
        System.out.println("   4. @PostConstruct annotation");
        System.out.println("   5. InitializingBean::afterPropertiesSet");
        
        lifecycleBean.executeBusinessLogic();
        System.out.println("[Lifecycle] Note: Destruction callbacks (@PreDestroy, DisposableBean::destroy) will execute");
        System.out.println("[Lifecycle] automatically when the JVM shutdown hook closes the ApplicationContext at exit.");

        System.out.println("\n------------------------------------------------------------\n");

        // 2. SCOPES: SINGLETON INJECTED INTO PROTOTYPE
        System.out.println(">>> 2. INJECTING SINGLETON INTO PROTOTYPE <<<");
        System.out.println("---------------------------------------------");
        System.out.println("[Singleton-in-Prototype] Requesting two PrototypeBean instances from ApplicationContext...");
        
        PrototypeBean prototype1 = context.getBean(PrototypeBean.class);
        PrototypeBean prototype2 = context.getBean(PrototypeBean.class);
        
        System.out.println("[Singleton-in-Prototype] Prototype 1 Instance ID: " + prototype1.getInstanceId());
        System.out.println("[Singleton-in-Prototype] Prototype 2 Instance ID: " + prototype2.getInstanceId());
        
        System.out.println("[Singleton-in-Prototype] Executing operations on Prototype 1:");
        prototype1.execute();
        System.out.println("[Singleton-in-Prototype] Executing operations on Prototype 2:");
        prototype2.execute();
        
        System.out.println("[Singleton-in-Prototype] Summary: Both prototypes are distinct instances, but they both");
        System.out.println("[Singleton-in-Prototype] successfully receive and share the SAME singleton helper bean.");

        System.out.println("\n------------------------------------------------------------\n");

        // 3. SCOPES: PROTOTYPE INJECTED INTO SINGLETON (THE SCOPE PROBLEM)
        System.out.println(">>> 3. INJECTING PROTOTYPE INTO SINGLETON (THE SCOPE PROBLEM) <<<");
        System.out.println("-----------------------------------------------------------------");
        System.out.println("[Scope Problem] When a Prototype bean is directly @Autowired into a Singleton bean,");
        System.out.println("[Scope Problem] the injection occurs only ONCE when the Singleton is created.");
        System.out.println("[Scope Problem] Let's fetch the prototype ID through Singleton three times:");
        
        System.out.println("[Scope Problem] Fetch 1: " + singletonBean.getDirectPrototypeId());
        System.out.println("[Scope Problem] Fetch 2: " + singletonBean.getDirectPrototypeId());
        System.out.println("[Scope Problem] Fetch 3: " + singletonBean.getDirectPrototypeId());
        System.out.println("[Scope Problem] Notice that the ID never changes! The Prototype has become a static dependency.");

        System.out.println("\n------------------------------------------------------------\n");

        // 4. SOLUTIONS TO THE SCOPE PROBLEM
        System.out.println(">>> 4. SOLUTIONS TO REFRESH PROTOTYPES IN SINGLETON BEANS <<<");
        System.out.println("-------------------------------------------------------------");
        
        System.out.println("[Solution 1: ObjectProvider]");
        System.out.println("   - We retrieve the prototype using an ObjectProvider<PrototypeBean> wrapper.");
        System.out.println("   - Fetch 1: " + singletonBean.getProviderPrototypeId());
        System.out.println("   - Fetch 2: " + singletonBean.getProviderPrototypeId());
        System.out.println("   - Fetch 3: " + singletonBean.getProviderPrototypeId());
        System.out.println("   - Success! A new Prototype instance is resolved from the container on each call.");
        
        System.out.println("\n[Solution 2: Method Injection (@Lookup)]");
        System.out.println("   - We retrieve the prototype using a method annotated with @Lookup.");
        System.out.println("   - Spring overrides this method at runtime to query the context.");
        System.out.println("   - Fetch 1: " + singletonBean.getLookupPrototypeId());
        System.out.println("   - Fetch 2: " + singletonBean.getLookupPrototypeId());
        System.out.println("   - Fetch 3: " + singletonBean.getLookupPrototypeId());
        System.out.println("   - Success! Spring's CGLIB subclass overrides the method to return a fresh instance.");
        
        System.out.println("\n============================================================");
        System.out.println("     SPRING DEMO RUN COMPLETED. SHUTTING DOWN CONTEXT...");
        System.out.println("============================================================\n");
    }
}
