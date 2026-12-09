package com.nordstrom.automation.selenium.model;

import static org.testng.Assert.assertEquals;
import static org.testng.Assert.assertFalse;
import static org.testng.Assert.assertThrows;
import static org.testng.Assert.assertTrue;
import static org.testng.Assert.expectThrows;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.EnumSet;
import java.util.Iterator;
import java.util.Set;

import org.openqa.selenium.By;
import org.testng.annotations.Test;

import com.nordstrom.automation.selenium.model.ComponentContainer.ByEnum;

public class LocatorSetTest {
    
    /** Two common locators, three target-specific ones (null). */
    private enum Loc implements ByEnum {
        COMMON_A(By.id("a")),
        COMMON_B(By.id("b")),
        X(null),
        Y(null),
        Z(null);
        
        private final By locator;
        
        Loc(By locator) {
            this.locator = locator;
        }
        
        @Override
        public By locator() {
            return locator;
        }
    }
    
    /** All target-specific, relying on the {@link ByEnum} default: no field, no constructor. */
    private enum Bare implements ByEnum {
        P, Q
    }
    
    /** Not a {@link ByEnum} at all. */
    private enum Plain {
        M, N
    }
    
    private enum Stranger implements ByEnum {
        UNKNOWN(By.id("?"));
        
        private final By locator;
        
        Stranger(By locator) {
            this.locator = locator;
        }
        
        @Override
        public By locator() {
            return locator;
        }
    }
    
    // defines X and Y, but not Z
    private static LocatorSet<Loc> xy() {
        return LocatorSet.of(Loc.class).with(Loc.X, By.id("x")).with(Loc.Y, By.id("y"));
    }
    
    @Test
    public void commonOnlySetNeedsNothingElse() {
        assertEquals(LocatorSet.of(Loc.class), EnumSet.of(Loc.COMMON_A, Loc.COMMON_B));
    }
    
    @Test
    public void aSetHasTheCommonLocatorsPlusItsOwn() {
        LocatorSet<Loc> set = xy();
        assertEquals(set.get(Loc.COMMON_A), By.id("a"));
        assertEquals(set.get(Loc.X), By.id("x"));
        assertEquals(set, EnumSet.of(Loc.COMMON_A, Loc.COMMON_B, Loc.X, Loc.Y));
    }
    
    @Test
    public void undefinedLocatorsAreNotAnErrorUntilReferenced() {
        LocatorSet<Loc> set = xy();
        assertFalse(set.contains(Loc.Z));
        assertEquals(set.size(), 4);
    }
    
    @Test
    public void referencingAnUndefinedLocatorThrows() {
        IllegalStateException e = expectThrows(IllegalStateException.class, () -> xy().get(Loc.Z));
        assertTrue(e.getMessage().contains("Loc.Z") && e.getMessage().contains("undefined"), e.getMessage());
    }
    
    @Test
    public void aSetCanOverrideACommonLocator() {
        LocatorSet<Loc> set = LocatorSet.of(Loc.class).with(Loc.COMMON_B, By.id("b2"));
        assertEquals(set.get(Loc.COMMON_A), By.id("a"));
        assertEquals(set.get(Loc.COMMON_B), By.id("b2"));
        assertEquals(set.size(), 2);
    }
    
    @Test
    public void withDerivesANewSetAndLeavesTheOriginalAlone() {
        LocatorSet<Loc> base = xy();
        LocatorSet<Loc> derived = base.with(Loc.X, By.id("x2")).with(Loc.Z, By.id("z"));
        assertEquals(base.get(Loc.X), By.id("x"));
        assertFalse(base.contains(Loc.Z));
        assertEquals(derived.get(Loc.X), By.id("x2"));
        assertEquals(derived.get(Loc.Z), By.id("z"));
        assertEquals(derived.size(), 5);
    }
    
    @Test
    public void nullSelectorIsRejected() {
        assertThrows(NullPointerException.class, () -> LocatorSet.of(Loc.class).with(Loc.X, null));
    }
    
    @Test
    public void nullLocatorIsRejected() {
        assertThrows(NullPointerException.class, () -> LocatorSet.of(Loc.class).with(null, By.id("n")));
        assertThrows(NullPointerException.class, () -> xy().get(null));
    }
    
    @Test
    public void enumerationThatReliesOnTheByEnumDefaultHasNoCommonLocators() {
        LocatorSet<Bare> set = LocatorSet.of(Bare.class);
        assertTrue(set.isEmpty());
        assertEquals(set.with(Bare.Q, By.id("q")).get(Bare.Q), By.id("q"));
        IllegalStateException e = expectThrows(IllegalStateException.class, () -> set.get(Bare.P));
        assertTrue(e.getMessage().contains("Bare.P"), e.getMessage());
    }
    
    @Test
    public void enumerationThatIsNotAByEnumHasNoCommonLocators() {
        LocatorSet<Plain> set = LocatorSet.of(Plain.class).with(Plain.M, By.id("m"));
        assertEquals(set, EnumSet.of(Plain.M));
        assertEquals(set.get(Plain.M), By.id("m"));
    }
    
    @Test
    public void isAnImmutableSetOfLocatorsInEnumerationOrder() {
        LocatorSet<Loc> set = xy();
        assertTrue(set instanceof Set);
        assertEquals(new ArrayList<>(set), Arrays.asList(Loc.COMMON_A, Loc.COMMON_B, Loc.X, Loc.Y));
        assertThrows(UnsupportedOperationException.class, () -> set.add(Loc.Z));
        assertThrows(UnsupportedOperationException.class, () -> set.remove(Loc.X));
        Iterator<Loc> it = set.iterator();
        it.next();
        assertThrows(UnsupportedOperationException.class, it::remove);
    }
    
    @Test
    @SuppressWarnings({"rawtypes", "unchecked"})
    public void aLocatorOfAnotherEnumerationThrowsInsteadOfReturningNull() {
        LocatorSet raw = xy();
        IllegalStateException e = expectThrows(IllegalStateException.class, () -> raw.get(Stranger.UNKNOWN));
        assertTrue(e.getMessage().contains("UNKNOWN"), e.getMessage());
    }
    
}
