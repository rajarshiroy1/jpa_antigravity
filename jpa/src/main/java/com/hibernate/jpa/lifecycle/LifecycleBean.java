package com.hibernate.jpa.lifecycle;

import jakarta.annotation.PostConstruct;
import jakarta.annotation.PreDestroy;
import org.springframework.beans.BeansException;
import org.springframework.beans.factory.BeanFactory;
import org.springframework.beans.factory.BeanFactoryAware;
import org.springframework.beans.factory.BeanNameAware;
import org.springframework.beans.factory.DisposableBean;
import org.springframework.beans.factory.InitializingBean;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationContext;
import org.springframework.context.ApplicationContextAware;
import org.springframework.stereotype.Component;

@Component
public class LifecycleBean implements 
        BeanNameAware, 
        BeanFactoryAware, 
        ApplicationContextAware, 
        InitializingBean, 
        DisposableBean {

    private String beanName;
    private ApplicationContext applicationContext;

    // 1. Constructor
    public LifecycleBean() {
        System.out.println("[LifecycleBean] 1. Constructor called");
    }

    // 2. Dependency Injection
    @Autowired
    public void setDependency() {
        System.out.println("[LifecycleBean] 2. Dependency injection (@Autowired) completed");
    }

    // 3. Aware Methods
    @Override
    public void setBeanName(String name) {
        this.beanName = name;
        System.out.println("[LifecycleBean] 3a. BeanNameAware::setBeanName called with name: " + name);
    }

    @Override
    public void setBeanFactory(BeanFactory beanFactory) throws BeansException {
        System.out.println("[LifecycleBean] 3b. BeanFactoryAware::setBeanFactory called");
    }

    @Override
    public void setApplicationContext(ApplicationContext applicationContext) throws BeansException {
        this.applicationContext = applicationContext;
        System.out.println("[LifecycleBean] 3c. ApplicationContextAware::setApplicationContext called");
    }

    // 4. Post-Processor initialization annotation
    @PostConstruct
    public void postConstruct() {
        System.out.println("[LifecycleBean] 4. @PostConstruct init method called");
    }

    // 5. InitializingBean interface
    @Override
    public void afterPropertiesSet() throws Exception {
        System.out.println("[LifecycleBean] 5. InitializingBean::afterPropertiesSet called");
    }

    // Bean is now active
    public void executeBusinessLogic() {
        System.out.println("[LifecycleBean] -> Bean is READY FOR USE. Executing business logic...");
    }

    // 6. Pre-Destroy annotation
    @PreDestroy
    public void preDestroy() {
        System.out.println("[LifecycleBean] 6. @PreDestroy cleanup annotation called");
    }

    // 7. DisposableBean interface
    @Override
    public void destroy() throws Exception {
        System.out.println("[LifecycleBean] 7. DisposableBean::destroy called");
    }
}
