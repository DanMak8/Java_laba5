package com.example.reflection.example;

import com.example.reflection.annotation.AutoInjectable;

/**
 * Класс с полями для автоматического внедрения зависимостей.
 * Демонстрирует работу инжектора.
 */
public class SomeBean {
    @AutoInjectable
    private SomeInterface field1;

    @AutoInjectable
    private SomeOtherInterface field2;

    /**
     * Метод, использующий внедренные зависимости.
     */
    public void foo() {
        if (field1 != null) {
            field1.doSomething();
        }
        if (field2 != null) {
            field2.doSomeOther();
        }
    }

    // Геттеры для тестирования
    public SomeInterface getField1() {
        return field1;
    }

    public SomeOtherInterface getField2() {
        return field2;
    }
}