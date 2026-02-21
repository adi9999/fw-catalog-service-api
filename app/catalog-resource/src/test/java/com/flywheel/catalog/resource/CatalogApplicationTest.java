package com.flywheel.catalog.resource;

import com.flywheel.catalog.CatalogApplication;
import org.slf4j.MDC;
import org.springframework.scheduling.concurrent.ConcurrentTaskExecutor;
import org.springframework.web.context.request.RequestAttributes;
import org.springframework.web.context.request.RequestContextHolder;
import org.testng.Assert;
import org.testng.annotations.Test;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.*;

/**
 * This test is limited to the functions that do not require a Spring context.
 * This test does NOT instantiate the CatalogApplication as a Spring bean and does NOT
 * create the full application context needed by the CatalogApplication.
 */
public class CatalogApplicationTest {

    /**
     * Test that the AsynchWebExecutor is instantiated, capable of
     * processing a simple task and that the request attributes is correctly copied.
     * @throws InterruptedException
     * @throws ExecutionException
     * @throws TimeoutException
     */
    @Test
    public void testAsynchWebExecutorRequestParameterTransitivity() throws InterruptedException, ExecutionException, TimeoutException, NoSuchFieldException, IllegalAccessException {
        // make sure that these are clear before testing
        MDC.clear();
        RequestContextHolder.resetRequestAttributes();

        final CatalogApplication application = new CatalogApplication();

        Assert.assertNotNull(application);
        ConcurrentTaskExecutor taskExecutor = application.asynchWebConcurrentTaskExecutor(application.asynchWebThreadPoolTaskExecutor());
        Assert.assertNotNull(taskExecutor);

        // both the MDC context and the Request Attributes (a NamedThreadLocal) must
        // be set for testing the thread context copying
        setMockRequestContext();

        // set a request attribute and assure that it is available in the worker thread
        RequestContextHolder.getRequestAttributes().setAttribute("hello", "world", RequestAttributes.SCOPE_SESSION);
        Future<String> future = taskExecutor.submit(new TestRequestAttributeTask());
        // the value of the "hello" request parameter should be returned from the Callable
        Assert.assertEquals("world", future.get(1, TimeUnit.SECONDS));
    }

    /**
     * Test that the AsynchWebExecutor is instantiated, capable of
     * processing a simple task and that the MDC context is correctly copied.
     * @throws InterruptedException
     * @throws ExecutionException
     * @throws TimeoutException
     */
    @Test
    public void testAsynchWebExecutorMDCTransitivity() throws InterruptedException, ExecutionException, TimeoutException, NoSuchFieldException, IllegalAccessException {
        // make sure that these are clear before testing
        MDC.clear();
        RequestContextHolder.resetRequestAttributes();

        final CatalogApplication application = new CatalogApplication();

        Assert.assertNotNull(application);
        ConcurrentTaskExecutor taskExecutor = application.asynchWebConcurrentTaskExecutor(application.asynchWebThreadPoolTaskExecutor());
        Assert.assertNotNull(taskExecutor);

        // both the MDC context and the Request Attributes (a NamedThreadLocal) must
        // be set for testing the thread context copying
        setMockRequestContext();

        // set an MDC key and assure that it is available in the worker thread
        MDC.put("hello", "world");
        Future<String> future = taskExecutor.submit(new TestMDCTask());
        // the value of the "hello" MDC key should be returned from the Callable
        Assert.assertEquals("world", future.get(1, TimeUnit.SECONDS));
    }

    /**
     * Test that the AsynchWebExecutor will work without a request attribute or MDC context,
     * though this is not supposed to occur in production.
     * @throws InterruptedException
     * @throws ExecutionException
     * @throws TimeoutException
     */
    @Test
    public void testAsynchWebExecutorWithoutContext() throws InterruptedException, ExecutionException, TimeoutException {
        final CatalogApplication catalogApplication = new CatalogApplication();

        Assert.assertNotNull(catalogApplication);
        ConcurrentTaskExecutor taskExecutor = catalogApplication.asynchWebConcurrentTaskExecutor(catalogApplication.asynchWebThreadPoolTaskExecutor());
        Assert.assertNotNull(taskExecutor);

        Future<String> future = taskExecutor.submit(new TestNoContextTask());
        Assert.assertEquals("world", future.get(1, TimeUnit.SECONDS));
    }

    /**
     * A Callable that returns the "hello" request attribute as its result
     */
    public static class TestRequestAttributeTask implements Callable<String> {
        private String helloAttribute;

        @Override
        public String call() throws Exception {
            helloAttribute = (String) RequestContextHolder.currentRequestAttributes().getAttribute("hello", RequestAttributes.SCOPE_SESSION);
            return helloAttribute;
        }
    }

    /**
     * A Callable that returns the "hello" MDC key value as its result
     */
    public static class TestMDCTask implements Callable<String> {
        private String helloAttribute;

        @Override
        public String call() throws Exception {
            helloAttribute = (String) MDC.get("hello");
            return helloAttribute;
        }
    }

    /**
     * A Callable that returns "world"
     */
    public static class TestNoContextTask implements Callable<String> {
        @Override
        public String call() {
            return "world";
        }
    }

    /**
     * Creates an MDC and RequestContext on the current thread.
     * These are required for testing
     */
    public static void setMockRequestContext() {
        MDC.setContextMap(new HashMap<>());
        RequestContextHolder.setRequestAttributes(new RequestAttributes() {
            final Object sessionMutex = new Object();
            final String sessionId = UUID.randomUUID().toString();
            final Map<String, Object> attributes[] = new Map[]{
                    new HashMap<>(),        // SCOPE_REQUEST
                    new HashMap<>()         // SCOPE_SESSION
            };

            @Override
            public Object getAttribute(String key, int scope) {
                if (scope < attributes.length)
                    return attributes[scope].get(key);
                return null;
            }

            @Override
            public void setAttribute(String key, Object value, int scope) {
                if (scope < attributes.length)
                    attributes[scope].put(key, value);
            }

            @Override
            public void removeAttribute(String key, int scope) {
                if (scope < attributes.length)
                    attributes[scope].remove(key);
            }

            @Override
            public String[] getAttributeNames(int scope) {
                if (scope < attributes.length)
                    return attributes[scope].keySet().toArray(new String[attributes[scope].size()]);
                return null;
            }

            @Override
            public void registerDestructionCallback(String s, Runnable runnable, int scope) {

            }

            @Override
            public Object resolveReference(String s) {
                return null;
            }

            @Override
            public String getSessionId() {
                return sessionId;
            }

            @Override
            public Object getSessionMutex() {
                return sessionMutex;
            }
        });
    }
}
