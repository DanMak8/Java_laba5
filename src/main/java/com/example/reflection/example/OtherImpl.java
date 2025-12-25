package com.example.reflection.example;

/**
 * Другая реализация SomeInterface, выводящая "B".
 */
public class OtherImpl implements SomeInterface {
    @Override
    public void doSomething() {
        System.out.print("B");
    }
}