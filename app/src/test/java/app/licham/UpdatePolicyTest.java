package app.licham;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

public class UpdatePolicyTest {

    @Test
    public void newerVersionComparesNumbers() {
        assertTrue(UpdatePolicy.isNewerVersion("v1.1", "1.0"));
        assertTrue(UpdatePolicy.isNewerVersion("v2.0", "1.9"));
        assertTrue(UpdatePolicy.isNewerVersion("v1.10", "1.9"));
        assertFalse(UpdatePolicy.isNewerVersion("v1.0", "1.0"));
        assertFalse(UpdatePolicy.isNewerVersion("v1.0", "v1.0"));
        assertFalse(UpdatePolicy.isNewerVersion("v1.0", "1.1"));
        assertFalse(UpdatePolicy.isNewerVersion("", "1.0"));
        assertFalse(UpdatePolicy.isNewerVersion(null, "1.0"));
    }

    @Test
    public void demoSuffixDoesNotCountAsNewer() {
        assertFalse(UpdatePolicy.isNewerVersion("v1.0", "1.0-demo"));
        assertTrue(UpdatePolicy.isNewerVersion("v1.1", "1.0-demo"));
    }

    @Test
    public void recheckAfterThreeHours() {
        long h = 60L * 60 * 1000;
        assertTrue(UpdatePolicy.shouldRecheck(10 * h, 0, UpdatePolicy.RECHECK_INTERVAL_MS));
        assertFalse(UpdatePolicy.shouldRecheck(10 * h, 8 * h, UpdatePolicy.RECHECK_INTERVAL_MS));
        assertTrue(UpdatePolicy.shouldRecheck(10 * h, 7 * h, UpdatePolicy.RECHECK_INTERVAL_MS));
        assertTrue(UpdatePolicy.shouldRecheck(5 * h, 8 * h, UpdatePolicy.RECHECK_INTERVAL_MS)); // đồng hồ lùi
        assertEquals(3 * h, UpdatePolicy.RECHECK_INTERVAL_MS);
    }

    @Test
    public void notifyOncePerVersion() {
        assertTrue(UpdatePolicy.shouldNotify("v1.1", null));
        assertTrue(UpdatePolicy.shouldNotify("v1.2", "v1.1"));
        assertFalse(UpdatePolicy.shouldNotify("v1.1", "v1.1"));
        assertFalse(UpdatePolicy.shouldNotify("", null));
    }
}
