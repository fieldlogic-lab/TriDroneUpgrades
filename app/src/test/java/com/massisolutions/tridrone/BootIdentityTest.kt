package com.massisolutions.tridrone

import org.junit.Assert.assertEquals
import org.junit.Test

class BootIdentityTest {
    @Test fun kernelBootIdIsPreferredAndNormalised() {
        val value = BootIdentity.fromSources(" 3F2A9C1E-5B7D-4E8A-9C21-7D4E5F6A8B90\n", 42)
        assertEquals(BootIdentity.Value("3f2a9c1e-5b7d-4e8a-9c21-7d4e5f6a8b90", "KERNEL_BOOT_ID"), value)
    }

    @Test fun bootCounterIsUsedWhenTheKernelIdIsUnreadableOrMalformed() {
        val expected = BootIdentity.Value("boot_count:42", "SETTINGS_GLOBAL_BOOT_COUNT")
        assertEquals(expected, BootIdentity.fromSources(null, 42))
        assertEquals(expected, BootIdentity.fromSources("not-a-uuid", 42))
        assertEquals(expected, BootIdentity.fromSources("", 42))
    }

    @Test fun noSourceGivesAnEmptyIdRatherThanAnInventedOne() {
        val unavailable = BootIdentity.Value("", "UNAVAILABLE")
        assertEquals(unavailable, BootIdentity.fromSources(null, null))
        assertEquals(unavailable, BootIdentity.fromSources("garbage", -1))
    }
}
