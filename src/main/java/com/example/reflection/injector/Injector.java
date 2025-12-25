package com.example.reflection.injector;

import com.example.reflection.annotation.AutoInjectable;
import java.io.IOException;
import java.io.InputStream;
import java.lang.reflect.Field;
import java.util.Properties;

/**
 * Класс для внедрения зависимостей на основе рефлексии.
 * Инициализирует поля, помеченные аннотацией @AutoInjectable,
 * используя конфигурацию из файла injector.properties.
 */
public class Injector {

    private static final String PROPERTIES_FILE = "injector.properties";
    private Properties properties;

    /**
     * Конструктор по умолчанию, загружающий properties-файл.
     */
    public Injector() {
        properties = new Properties();
        loadProperties();
    }

    /**
     * Загружает конфигурацию из properties-файла.
     */
    private void loadProperties() {
        try (InputStream input = getClass().getClassLoader()
                .getResourceAsStream(PROPERTIES_FILE)) {
            if (input == null) {
                System.err.println("Не удалось найти файл " + PROPERTIES_FILE);
                return;
            }
            properties.load(input);
        } catch (IOException e) {
            System.err.println("Ошибка при загрузке properties-файла: " + e.getMessage());
        }
    }

    /**
     * Внедряет зависимости в переданный объект.
     *
     * @param object объект для внедрения зависимостей
     * @param <T> тип объекта
     * @return объект с инициализированными зависимостями
     * @throws RuntimeException если возникла ошибка при внедрении
     */
    public <T> T inject(T object) {
        if (object == null) {
            throw new IllegalArgumentException("Объект не может быть null");
        }

        Class<?> clazz = object.getClass();
        Field[] fields = clazz.getDeclaredFields();

        for (Field field : fields) {
            // ПРАВИЛЬНЫЙ СПОСОБ проверки аннотации:
            if (field.isAnnotationPresent(AutoInjectable.class)) {
                Class<?> fieldType = field.getType();

                // Получаем имя реализации из properties-файла
                String implementationClassName = properties.getProperty(fieldType.getName());

                if (implementationClassName != null && !implementationClassName.trim().isEmpty()) {
                    try {
                        // Создаем экземпляр реализации
                        Class<?> implementationClass = Class.forName(implementationClassName.trim());
                        Object implementationInstance = implementationClass.getDeclaredConstructor().newInstance();

                        // Делаем поле доступным и устанавливаем значение
                        field.setAccessible(true);
                        field.set(object, implementationInstance);

                        System.out.println("Инициализировано поле '" + field.getName() +
                                "' типа " + fieldType.getSimpleName() +
                                " реализацией " + implementationClass.getSimpleName());

                    } catch (Exception e) {
                        System.err.println("Ошибка при создании экземпляра для поля " +
                                field.getName() + ": " + e.getMessage());
                        e.printStackTrace();
                    }
                } else {
                    System.err.println("Для типа " + fieldType.getName() +
                            " не найдена реализация в " + PROPERTIES_FILE);
                }
            }
        }

        return object;
    }

    /**
     * Обновляет конфигурацию из properties-файла.
     * Полезно, если файл был изменен во время выполнения.
     */
    public void reloadProperties() {
        loadProperties();
    }
}