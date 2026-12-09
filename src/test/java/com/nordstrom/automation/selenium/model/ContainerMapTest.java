package com.nordstrom.automation.selenium.model;

import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;
import static org.testng.Assert.assertEquals;
import static org.testng.Assert.assertTrue;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import org.openqa.selenium.By;
import org.openqa.selenium.WebElement;
import org.testng.annotations.DataProvider;
import org.testng.annotations.Test;

public class ContainerMapTest {
    
    private static final By LOCATOR = By.cssSelector("tr.row");
    
    @Test(dataProvider = "sizes")
    public void keySetIteratesEachKeyOnce(int count) {
        ComponentMap<Row> map = newMap(count);
        assertEquals(map.size(), count);
        assertEquals(new ArrayList<>(map.keySet()), expectedKeys(count));
    }
    
    @Test(dataProvider = "sizes")
    public void entrySetIteratesEachEntryOnce(int count) {
        ComponentMap<Row> map = newMap(count);
        List<Object> keys = new ArrayList<>();
        for (Map.Entry<Object, Row> entry : map.entrySet()) {
            keys.add(entry.getKey());
        }
        assertEquals(keys, expectedKeys(count));
    }
    
    @Test(dataProvider = "sizes")
    public void lookupsAgreeWithIteration(int count) {
        ComponentMap<Row> map = newMap(count);
        for (Object key : map.keySet()) {
            assertTrue(map.containsKey(key));
        }
        assertEquals(map.keySet().size(), count);
    }
    
    @DataProvider(name = "sizes")
    public Object[][] sizes() {
        return new Object[][] {{0}, {1}, {2}, {3}, {5}};
    }
    
    private static List<Object> expectedKeys(int count) {
        List<Object> keys = new ArrayList<>();
        for (int i = 0; i < count; i++) {
            keys.add("key-" + i);
        }
        return keys;
    }
    
    private static ComponentMap<Row> newMap(int count) {
        List<WebElement> elements = new ArrayList<>();
        for (int i = 0; i < count; i++) {
            RobustWebElement element = mock(RobustWebElement.class);
            when(element.getAttribute("data-key")).thenReturn("key-" + i);
            elements.add(element);
        }
        ComponentContainer parent = mock(ComponentContainer.class);
        when(parent.findElements(LOCATOR)).thenReturn(elements);
        return new ComponentMap<>(parent, Row.class, LOCATOR);
    }
    
    /** Minimal collectible component: its key comes from the context element. */
    public static class Row extends PageComponent {
        
        public Row(RobustWebElement element, ComponentContainer parent) {
            super(element, parent);
        }
        
        public static Object getKey(RobustWebElement element) {
            return element.getAttribute("data-key");
        }
    }
}
