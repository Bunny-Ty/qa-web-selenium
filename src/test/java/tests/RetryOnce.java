package tests;

import java.lang.reflect.Constructor;
import java.lang.reflect.Method;
import java.util.Arrays;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

import org.testng.IAnnotationTransformer;
import org.testng.IRetryAnalyzer;
import org.testng.ITestResult;
import org.testng.annotations.ITestAnnotation;

public class RetryOnce implements IRetryAnalyzer, IAnnotationTransformer {

    private static final Map<String, Boolean> RETRIED = new ConcurrentHashMap<>();

    @Override
    public boolean retry(ITestResult result) {
        String key = result.getMethod().getQualifiedName() + Arrays.deepToString(result.getParameters());
        if (RETRIED.putIfAbsent(key, Boolean.TRUE) != null) {
            return false;
        }
        Throwable error = result.getThrowable();
        String message = error == null ? "" : String.valueOf(error.getMessage()).split("\\R", 2)[0];
        System.out.println("RETRY " + key + " first failure: " + message);
        return true;
    }

    @Override
    @SuppressWarnings("rawtypes")
    public void transform(ITestAnnotation annotation, Class testClass, Constructor testConstructor,
                          Method testMethod) {
        annotation.setRetryAnalyzer(RetryOnce.class);
    }
}