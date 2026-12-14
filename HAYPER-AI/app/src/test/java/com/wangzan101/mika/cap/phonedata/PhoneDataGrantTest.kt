package com.wangzan101.mika.cap.phonedata

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Assert.fail
import org.junit.Test

/** 手机数据补授权的通用规则:看不见别的应用不算读到;厂商另加的权限按系统里有没有算;碰到 SecurityException 时不信「设过了」的记录。 */
class PhoneDataGrantTest {
    private val own = "com.wangzan101.mika"

    @Test fun appListWithOnlyMikaIsNotASuccessfulRead() {
        for (list in listOf(listOf(own), emptyList())) {
            try {
                requireOtherApps(list, own) { it }
                fail("a list with no app but Mika must not count as read: $list")
            } catch (_: SecurityException) {
            }
        }
    }

    @Test fun appListWithOtherAppsPassesThrough() {
        val list = listOf(own, "android", "com.android.systemui")
        assertEquals(list, requireOtherApps(list, own) { it })
    }

    @Test fun vendorPermissionsCountOnlyWhereTheSystemDefinesThem() {
        assertEquals(emptyList<String>(), Access.Apps.applicablePermissions { false })
        assertEquals(listOf(GET_INSTALLED_APPS), Access.Apps.applicablePermissions { it == GET_INSTALLED_APPS })
        // 读存储占用、使用时长也要看得见别的应用
        assertEquals(listOf(GET_INSTALLED_APPS), Access.Usage.applicablePermissions { true })
        // 原版权限不受影响
        assertEquals(Access.ContactsRead.permissions, Access.ContactsRead.applicablePermissions { false })
    }

    @Test fun phoneDataAccessFailsClosedWhenAnyRequiredPermissionIsMissing() {
        assertTrue(allPermissionsGranted(listOf("sms.read", "sms.send")) { it.startsWith("sms.") })
        assertEquals(false, allPermissionsGranted(listOf("sms.read", "sms.send")) { it == "sms.read" })
    }

    @Test fun emptyPermissionSetDoesNotRequestAnyGrant() {
        assertTrue(allPermissionsGranted(emptyList()) { false })
    }
}
