package com.nordstrom.automation.selenium.model;

import java.util.AbstractSet;
import java.util.Collections;
import java.util.EnumMap;
import java.util.EnumSet;
import java.util.Iterator;
import java.util.Map;
import java.util.Objects;
import java.util.Set;

import org.openqa.selenium.By;

import com.nordstrom.automation.selenium.model.ComponentContainer.ByEnum;

/**
 * This class defines the locators of a page object model: an immutable {@link Set} of locators (backed by an
 * {@link EnumSet}) that can also look up each locator's selector. It serves any model, whether a conventional
 * single-variant one or a resolvable group with a base model and variants.
 * <p>
 * The base model declares <i>all</i> of its locators in one enumeration, and defines the <b>common</b> ones: a
 * constant of an enumeration that implements {@link ByEnum} and overrides {@link ByEnum#locator()} to return a
 * selector keeps that selector, unless a variant overrides it (see {@link #with(Enum, By)}). Any other constant (one
 * that returns {@code null} or throws {@link IllegalStateException}, as the default {@code locator()} does, or one
 * from an enumeration that does not implement {@code ByEnum} at all, which is all an enumeration with no common
 * locators needs to be) is <b>target-specific</b>. Variants may define target-specific locators, but need not: a model
 * that has no variants defines everything in the base, and a variant defines only the target-specific locators its
 * target has.
 * <pre><code>
 * protected enum Using implements ByEnum {
 *     TABLE(By.id("orders")),   // common
 *     ROWS(null),               // target-specific
 *     PAGER(null);              // target-specific
 *     ...
 * }
 * 
 * protected enum Cells { LINK, TITLE }   // no common locators: no ByEnum, no constructor
 * 
 * // defines the common locators plus ROWS; PAGER is undefined here
 * static final LocatorSet&lt;Using&gt; LOCATORS = LocatorSet.of(Using.class)
 *         .with(Using.ROWS, By.cssSelector("tr.row"));
 * </code></pre>
 * A locator is <b>defined</b> for a set if it has a selector there: a common locator (its default, or an override) or
 * a target-specific locator the set adds with {@link #with(Enum, By)}. The set contains exactly the defined locators.
 * A locator the enumeration declares but the set neither inherits nor adds is <b>undefined</b>. That is not an error
 * in itself, and building the set never complains about it, since a model has no reason to define locators for
 * features its target lacks. The error comes when code <i>references</i> an undefined locator: {@link #get(Enum)}
 * throws {@link IllegalStateException}, naming the locator and the ones that are defined, rather than returning
 * {@code null} for a later {@link NullPointerException}.
 * <p>
 * As a {@code Set}, a {@code LocatorSet} is its locators (iteration is in enumeration order). {@code EnumSet} itself
 * cannot be subclassed (its constructors are package-private), hence the delegation. Instances are immutable and
 * thread-safe.
 * 
 * @param <E> locator enumeration
 * @since 38.4.0
 */
public final class LocatorSet<E extends Enum<E>> extends AbstractSet<E> {
    
    private final Class<E> type;
    private final Set<E> locators;
    private final Map<E, By> selectors;
    
    private LocatorSet(final Class<E> type, final EnumSet<E> locators, final EnumMap<E, By> selectors) {
        this.type = type;
        this.locators = Collections.unmodifiableSet(locators);
        this.selectors = Collections.unmodifiableMap(selectors);
    }
    
    /**
     * Build a set of the common locators of the specified enumeration, each with its default selector. Add the
     * target-specific locators (and any overrides) with {@link #with(Enum, By)}.
     * 
     * @param <E> locator enumeration
     * @param type locator enumeration
     * @return set of the common locators
     */
    public static <E extends Enum<E>> LocatorSet<E> of(final Class<E> type) {
        Objects.requireNonNull(type, "[type] must be non-null");
        EnumSet<E> locators = EnumSet.noneOf(type);
        EnumMap<E, By> selectors = new EnumMap<>(type);
        for (E locator : type.getEnumConstants()) {
            By selector = defaultOf(locator);
            if (selector != null) {
                locators.add(locator);
                selectors.put(locator, selector);
            }
        }
        return new LocatorSet<>(type, locators, selectors);
    }
    
    /**
     * Derive a set that also defines the specified locator or, for a locator this set already defines, replaces its
     * selector. This set is not changed.
     * 
     * @param locator the locator to define
     * @param selector the locator's selector
     * @return new set that includes the specified definition
     */
    public LocatorSet<E> with(final E locator, final By selector) {
        Objects.requireNonNull(locator, "[locator] must be non-null");
        Objects.requireNonNull(selector, "[selector] must be non-null");
        EnumSet<E> defined = EnumSet.noneOf(type);
        defined.addAll(locators);
        defined.add(locator);
        EnumMap<E, By> resolved = new EnumMap<>(type);
        resolved.putAll(selectors);
        resolved.put(locator, selector);
        return new LocatorSet<>(type, defined, resolved);
    }
    
    /**
     * Get the selector for the specified locator.
     * 
     * @param locator the locator
     * @return the locator's selector (never {@code null})
     * @throws IllegalStateException if the locator is undefined
     */
    public By get(final E locator) {
        By selector = selectors.get(Objects.requireNonNull(locator, "[locator] must be non-null"));
        if (selector == null) {
            throw new IllegalStateException("Locator " + type.getSimpleName() + "." + locator
                            + " is undefined; defined locators: " + locators);
        }
        return selector;
    }
    
    /**
     * {@inheritDoc}
     */
    @Override
    @SuppressWarnings("NullableProblems") // the JDK is annotated @NotNull for IDEs; this never returns null
    public Iterator<E> iterator() {
        return locators.iterator();
    }
    
    /**
     * {@inheritDoc}
     */
    @Override
    public int size() {
        return locators.size();
    }
    
    /**
     * {@inheritDoc}
     */
    @Override
    public boolean contains(final Object o) {
        return locators.contains(o);
    }
    
    /**
     * {@inheritDoc}
     */
    @Override
    public String toString() {
        return type.getSimpleName() + selectors;
    }
    
    /**
     * Get the default selector of the specified constant.
     * 
     * @param locator enumeration constant
     * @return the constant's selector; {@code null} if it has none (the enumeration is not a {@link ByEnum}, or the
     *         constant's {@code locator()} returns {@code null} or throws {@link IllegalStateException})
     */
    private static By defaultOf(final Enum<?> locator) {
        if (locator instanceof ByEnum) {
            try {
                return ((ByEnum) locator).locator();
            } catch (IllegalStateException e) {
                // the ByEnum default: this constant has no locator of its own
                return null;
            }
        }
        return null;
    }
}
