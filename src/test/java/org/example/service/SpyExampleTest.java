package org.example.service;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Spy;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class SpyExampleTest {

    @Spy
    private List<String> spyList = new ArrayList<>();

    @Test
    void shouldVerifyAddMethodCall() {
        // Вызываем метод add у списка
        spyList.add("First Element");
        spyList.add("Second Element");

        // Проверяем, что метод add был вызван ровно 2 раза
        verify(spyList, times(2)).add(anyString());

        // Проверяем, что метод add был вызван с конкретными аргументами
        verify(spyList, times(1)).add("First Element");
        verify(spyList, times(1)).add("Second Element");

        // Проверяем, что список содержит ожидаемые элементы
        assertEquals(2, spyList.size());
        assertEquals("First Element", spyList.get(0));
        assertEquals("Second Element", spyList.get(1));
    }

    @Test
    void shouldVerifyAddMethodCallWithSpecificArgument() {
        // Вызываем метод add у списка
        spyList.add("Specific Element");

        // Проверяем, что метод add был вызван ровно 1 раз с конкретным аргументом
        verify(spyList, times(1)).add("Specific Element");

        // Проверяем, что список содержит ожидаемый элемент
        assertEquals(1, spyList.size());
        assertEquals("Specific Element", spyList.get(0));
    }
}