package com.API_TestSuite.utils;

import java.io.IOException;

import org.testng.IAnnotationTransformer;
import org.testng.annotations.ITestAnnotation;

import java.lang.reflect.Constructor;
import java.lang.reflect.Method;

public class DynamicTestConfigTransformer implements IAnnotationTransformer {
	private static int threads;
	private static int loopCount;
    @Override
    public void transform(ITestAnnotation annotation, Class testClass, Constructor testConstructor, Method testMethod) {
			try {
				threads = ExcelUtils.getIntConfigValue("numberOfThreads");
				System.out.println("The number of thread is : "+threads);
				
			} catch (IOException e) {
				e.printStackTrace();
			}
			try {
				loopCount = ExcelUtils.getIntConfigValue("loopCount");
				System.out.println("The number of loop count is : "+loopCount);
			} catch (IOException e) {
				e.printStackTrace();
			}

            annotation.setThreadPoolSize(threads);
            annotation.setInvocationCount(loopCount);
    }
}

