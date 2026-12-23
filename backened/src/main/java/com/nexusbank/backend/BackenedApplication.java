package com.nexusbank.backend;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.ConfigurableApplicationContext;

@SpringBootApplication
public class BackenedApplication {

	public static void main(String[] args) {

		ConfigurableApplicationContext context =
		SpringApplication.run(BackenedApplication.class, args);

//		System.out.println("CountOfBean : " + context.getBeanDefinitionCount());
//		System.out.println("ContextType : " + context.getClass().getName());
//
//		String[] beanNames = context.getBeanDefinitionNames();
//		for(String bean : beanNames){
//			System.out.println(bean);
//		}
	}

}
