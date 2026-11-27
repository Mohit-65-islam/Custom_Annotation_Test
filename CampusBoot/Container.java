import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.Map;

public class Container {
    private final Map<String, Object> beans = new LinkedHashMap<>();

    public void scan(Class<?>... classes) {
        if (classes == null) {
            return;
        }

        for (Class<?> clazz : classes) {
            if (clazz.isAnnotationPresent(Component.class)) {
                Component component = clazz.getAnnotation(Component.class);
                String beanName = component.value().trim();
                if (beanName.isEmpty()) {
                    String simpleName = clazz.getSimpleName();
                    beanName = Character.toLowerCase(simpleName.charAt(0)) + simpleName.substring(1);
                }

                try {
                    Constructor<?> constructor = clazz.getDeclaredConstructor();
                    constructor.setAccessible(true);
                    Object instance = constructor.newInstance();
                    beans.put(beanName, instance);
                    System.out.println("[Container] Registered: " + beanName + " (" + clazz.getSimpleName() + ")");
                } catch (Exception e) {
                    throw new RuntimeException("Failed to instantiate bean for class: " + clazz.getName(), e);
                }
            } else {
                System.out.println("[Container] Skipped: " + clazz.getSimpleName() + " (no @Component)");
            }
        }
    }

    public void injectValues(Map<String, String> config) {
        if (config == null) {
            return;
        }

        for (Object bean : beans.values()) {
            Class<?> clazz = bean.getClass();
            Field[] fields = clazz.getDeclaredFields();

            for (Field field : fields) {
                if (field.isAnnotationPresent(Value.class)) {
                    Value valueAnnotation = field.getAnnotation(Value.class);
                    String configKey = valueAnnotation.value();

                    if (config.containsKey(configKey)) {
                        String rawValue = config.get(configKey);
                        field.setAccessible(true);

                        try {
                            if (field.getType() == int.class || field.getType() == Integer.class) {
                                field.set(bean, Integer.parseInt(rawValue));
                            } else if (field.getType() == String.class) {
                                field.set(bean, rawValue);
                            }
                            System.out.println("[Container] Injected: " + configKey + " -> " + clazz.getSimpleName() + "." + field.getName());
                        } catch (Exception e) {
                            throw new RuntimeException("Failed to inject field: " + field.getName(), e);
                        }
                    }
                }
            }
        }
    }

    public Object getBean(String name) {
        return beans.get(name);
    }

    public Collection<Object> getBeans() {
        return beans.values();
    }
}
