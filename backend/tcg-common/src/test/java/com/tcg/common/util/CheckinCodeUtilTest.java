package com.tcg.common.util;

import com.tcg.common.exception.BusinessException;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class CheckinCodeUtilTest {

    private final CheckinCodeUtil util = new CheckinCodeUtil("test-secret");

    @Test
    void parsesGeneratedCheckinCode() {
        String code = util.generate(11L, 22L, 33L);

        Long[] parsed = util.parse(code);

        assertArrayEquals(new Long[] {11L, 22L, 33L}, parsed);
    }

    @Test
    void rejectsTamperedCheckinCode() {
        String code = util.generate(11L, 22L, 33L);
        int firstDash = code.indexOf('-', "TCG-CHECKIN-".length());
        int lastDash = code.lastIndexOf('-');
        String payload = code.substring("TCG-CHECKIN-".length(), lastDash);
        String changed = payload.charAt(0) == 'A' ? "B" : "A";
        String tampered = code.substring(0, firstDash + 1) + changed
                + payload.substring(1) + code.substring(lastDash);

        assertThrows(BusinessException.class, () -> util.parse(tampered));
    }
}
