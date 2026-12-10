package com.cjackeroo.twinspace.data

import android.content.Intent
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class LabLinkTest {
    @Test fun contractStringsAreFixed() {
        assertEquals("com.cjackeroo.twinspace.lab", LabLink.PACKAGE)
        assertEquals("com.cjackeroo.twinspace.lab.action.ADD_APP", LabLink.ACTION_ADD)
        assertEquals("com.cjackeroo.twinspace.lab.extra.PACKAGE", LabLink.EXTRA_PACKAGE)
    }

    @Test fun addSpecTargetsLabOnly() {
        val spec = LabLink.addSpec("com.example")
        assertEquals("com.cjackeroo.twinspace.lab", spec.targetPackage)
        assertEquals("com.cjackeroo.twinspace.lab.action.ADD_APP", spec.action)
        assertEquals("com.cjackeroo.twinspace.lab.extra.PACKAGE", spec.extraKey)
        assertEquals("com.example", spec.extraValue)
    }

    @Test fun addSpecNeverGrantsAccess() {
        val grants = Intent.FLAG_GRANT_READ_URI_PERMISSION or Intent.FLAG_GRANT_WRITE_URI_PERMISSION or
            Intent.FLAG_GRANT_PERSISTABLE_URI_PERMISSION or Intent.FLAG_GRANT_PREFIX_URI_PERMISSION
        assertEquals(0, LabLink.addSpec("com.example").flags and grants)
    }

    @Test fun onlyValidPackagesAreSent() {
        assertEquals("com.example", LabLink.checked("com.example"))
        assertNull(LabLink.checked("not a package"))
        assertNull(LabLink.checked("--user 0; rm"))
        assertNull(LabLink.checked(null))
        assertNull(LabLink.checked("com.cjackeroo.twinspace"))
        assertTrue(LabLink.checked("com.cjackeroo.twinspace.lab") != null)
    }

    @Test fun getActionTable() {
        for (inApp in listOf(false, true)) for (official in listOf(false, true)) {
            assertEquals(LabGet.OPEN, LabLink.getAction(installed = true, inAppOn = inApp, official = official))
            val expected = if (inApp && official) LabGet.INSTALL_IN_APP else LabGet.OPEN_RELEASE_PAGE
            assertEquals(expected, LabLink.getAction(installed = false, inAppOn = inApp, official = official))
        }
    }
}
