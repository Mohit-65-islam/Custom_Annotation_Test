import java.lang.reflect.Method;

public class Router {
    public static String dispatch(Container c, String path) {
        if (c == null || path == null) {
            return "404 Not Found: " + path;
        }

        for (Object bean : c.getBeans()) {
            Class<?> clazz = bean.getClass();
            Method[] methods = clazz.getDeclaredMethods();

            for (Method method : methods) {
                if (method.isAnnotationPresent(Route.class)) {
                    Route route = method.getAnnotation(Route.class);
                    String routePath = !route.path().isEmpty() ? route.path() : route.value();
                    if (path.equals(routePath)) {
                        method.setAccessible(true);
                        try {
                            Object result = method.invoke(bean);
                            return result != null ? result.toString() : "";
                        } catch (Exception e) {
                            throw new RuntimeException("Error executing route method: " + method.getName(), e);
                        }
                    }
                }
            }
        }

        return "404 Not Found: " + path;
    }
}
