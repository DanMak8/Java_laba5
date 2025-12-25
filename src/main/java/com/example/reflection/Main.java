package com.example.reflection;

import com.example.reflection.example.SomeBean;
import com.example.reflection.injector.Injector;

/**
 * Демонстрационный класс для работы инжектора.
 */
public class Main {
    public static void main(String[] args) {
        System.out.println("=== Демонстрация работы Injector ===");

        // Создаем и инициализируем объект
        SomeBean bean = new SomeBean();
        SomeBean injectedBean = (new Injector()).inject(bean);

        System.out.print("Результат вызова foo(): ");
        injectedBean.foo();
        System.out.println();

        System.out.println("Тип field1: " + injectedBean.getField1().getClass().getSimpleName());
        System.out.println("Тип field2: " + injectedBean.getField2().getClass().getSimpleName());
    }
}