import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class Validator {
    public static List<String> validate(Object obj) {
        if (obj == null) {
            return Collections.emptyList();
        }

        List<String> violations = new ArrayList<>();
        Class<?> clazz = obj.getClass();
        Field[] fields = clazz.getDeclaredFields();

        for (Field field : fields) {
            if (field.isAnnotationPresent(Range.class)) {
                Range range = field.getAnnotation(Range.class);
                field.setAccessible(true);

                try {
                    Object valObj = field.get(obj);
                    if (valObj instanceof Number) {
                        int val = ((Number) valObj).intValue();
                        if (val < range.min() || val > range.max()) {
                            violations.add(field.getName() + " - " + range.message() + " (actual: " + val + ")");
                        }
                    }
                } catch (IllegalAccessException e) {
                    throw new RuntimeException("Cannot access field for validation: " + field.getName(), e);
                }
            }
        }

        return violations;
    }
}
