package com.example.reflection;

import com.example.reflection.example.*;
import com.example.reflection.injector.Injector;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import java.io.ByteArrayOutputStream;
import java.io.PrintStream;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Тесты для класса Injector.
 */
class InjectorTest {

    private Injector injector;

    @BeforeEach
    void setUp() {
        injector = new Injector();
    }

    @Test
    void testInject_ShouldInitializeFields() {
        // Arrange
        SomeBean bean = new SomeBean();

        // Act
        SomeBean injectedBean = injector.inject(bean);

        // Assert
        assertNotNull(injectedBean.getField1(), "Поле field1 должно быть инициализировано");
        assertNotNull(injectedBean.getField2(), "Поле field2 должно быть инициализировано");
        assertInstanceOf(SomeImpl.class, injectedBean.getField1(),
                "field1 должен быть экземпляром SomeImpl");
        assertInstanceOf(SODoer.class, injectedBean.getField2(),
                "field2 должен быть экземпляром SODoer");
    }

    @Test
    void testInject_ShouldNotModifyNonAnnotatedFields() {
        // Arrange
        ObjectWithNonAnnotatedFields obj = new ObjectWithNonAnnotatedFields();
        String initialValue = "initial";
        obj.nonInjectedField = initialValue;

        // Act
        ObjectWithNonAnnotatedFields result = injector.inject(obj);

        // Assert
        assertEquals(initialValue, result.nonInjectedField,
                "Неаннотированное поле не должно изменяться");
        assertNull(result.getInjectedField(),
                "Аннотированное поле без конфигурации должно остаться null");
    }


    @Test
    void testInject_NullObject_ShouldThrowException() {
        // Act & Assert
        assertThrows(IllegalArgumentException.class,
                () -> injector.inject(null),
                "Должно выбрасываться исключение при передаче null");
    }

    @Test
    void testFooMethod_ShouldPrintAC() {
        // Arrange
        SomeBean bean = new SomeBean();
        SomeBean injectedBean = injector.inject(bean);

        // Act & Assert
        // Захватываем вывод в консоль
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        System.setOut(new PrintStream(out));

        injectedBean.foo();

        String output = out.toString().trim();
        assertEquals("AC", output, "Должно выводиться 'AC'");

        // Восстанавливаем стандартный вывод
        System.setOut(System.out);
    }

    /**
     * Вспомогательный класс для тестирования.
     * Используем НЕСУЩЕСТВУЮЩИЙ интерфейс, которого нет в properties-файле
     */
    static class ObjectWithNonAnnotatedFields {
        @com.example.reflection.annotation.AutoInjectable
        private NonExistentInterface injectedField;  // ← Такого интерфейса нет в properties!

        public String nonInjectedField;

        public NonExistentInterface getInjectedField() {
            return injectedField;
        }
    }

    /**
     * Дополнительный интерфейс для теста, которого нет в properties-файле
     */
    interface NonExistentInterface {
        void test();
    }
}