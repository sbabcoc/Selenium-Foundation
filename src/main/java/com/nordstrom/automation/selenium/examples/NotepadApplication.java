package com.nordstrom.automation.selenium.examples;

import org.openqa.selenium.By;
import org.openqa.selenium.Keys;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.interactions.Actions;
import com.nordstrom.automation.selenium.model.Page;

/**
 * This class is the model for the target view of the sample application used by the Appium Windows unit test.
 */
public class NotepadApplication extends Page {

    /**
     * Constructor for main view context.
     * 
     * @param driver driver object
     */
    public NotepadApplication(WebDriver driver) {
        super(driver);
    }
    
    /**
     * This enumeration defines element locator constants.
     */
    protected enum Using implements ByEnum {
        /** text field */
        EDIT_FIELD(By.className("Edit"));
        
        private final By locator;
        
        Using(By locator) {
            this.locator = locator;
        }

        @Override
        public By locator() {
            return locator;
        }
    }
    
    /**
     * Populate text field with the specified string.
     * 
     * @param keys string to type into text field
     */
    public void modifyDocument(String keys) {
        findElement(Using.EDIT_FIELD).sendKeys(keys);
    }
    
    /**
     * Undo the last edit (Ctrl+Z).
     * <p>
     * <b>NOTE</b>: This uses W3C actions rather than {@code sendKeys(Keys.CONTROL + "z")}. The Appium
     * <b>Wincore</b> driver sends element text separately from modifier key events, so a modifier chord
     * sent via {@code sendKeys} isn't recognized as a hotkey.
     * 
     * @since [next-major]
     */
    public void undoChanges() {
        new Actions(getWrappedDriver()).keyDown(Keys.CONTROL).sendKeys("z").keyUp(Keys.CONTROL).perform();
    }
    
    /**
     * Get document content.
     * <p>
     * <b>NOTE</b>: This reads the UI Automation {@code Value.Value} property. The Appium <b>Wincore</b> driver's
     * {@code getText} uses the text pattern if available, otherwise the element's {@code Name}, which for the
     * Notepad edit field is "Text Editor" rather than the document content.
     * 
     * @return document content
     */
    public String getDocumentContent() {
        return findElement(Using.EDIT_FIELD).getAttribute("Value.Value");
    }
    
}
