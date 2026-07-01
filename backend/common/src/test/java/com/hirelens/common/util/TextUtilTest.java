package com.hirelens.common.util;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class TextUtilTest {

    @Test
    void isBlankReturnsTrueForNullAndWhitespace() {
        assertTrue(TextUtil.isBlank(null));
        assertTrue(TextUtil.isBlank(""));
        assertTrue(TextUtil.isBlank("   "));
    }

    @Test
    void trimToNullReturnsNullForBlankValues() {
        assertNull(TextUtil.trimToNull(null));
        assertNull(TextUtil.trimToNull("   "));
    }

    @Test
    void trimToNullReturnsTrimmedValue() {
        assertEquals("hirelens", TextUtil.trimToNull("  hirelens  "));
    }
}
