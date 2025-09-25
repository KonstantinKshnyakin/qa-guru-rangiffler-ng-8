package guru.qa.rangiffler.tests.e2e.jupiter.extension;

import com.google.inject.Guice;
import com.google.inject.Injector;
import guru.qa.rangiffler.tests.e2e.utils.TestModule;
import org.junit.jupiter.api.extension.ExtensionContext;
import org.junit.jupiter.api.extension.TestInstancePostProcessor;
import org.junit.jupiter.api.extension.TestInstancePreDestroyCallback;

public class GuiceExtension implements TestInstancePostProcessor, TestInstancePreDestroyCallback {

  private static final ThreadLocal<Injector> INJECTOR = ThreadLocal.withInitial(() -> Guice.createInjector(new TestModule()));

  @Override
  public void postProcessTestInstance(Object testInstance, ExtensionContext context) {
    injectMembers(testInstance);
  }

  @Override
  public void preDestroyTestInstance(ExtensionContext context) {
    INJECTOR.remove();
  }

  public static void injectMembers(Object instance) {
    INJECTOR.get().injectMembers(instance);
  }
}
