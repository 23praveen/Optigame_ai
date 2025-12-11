package com.billingapp

import com.billingapp.billing.model.EntitlementState
import com.billingapp.billing.model.SubscriptionTier
import org.junit.Test
import org.junit.Assert.*

class BillingIntegrationTest {

    @Test
    fun testSubscriptionTierParsing() {
        assertEquals(SubscriptionTier.FREE, SubscriptionTier.fromProductId(null))
        assertEquals(SubscriptionTier.FREE, SubscriptionTier.fromProductId("unknown"))
        assertEquals(SubscriptionTier.PRO, SubscriptionTier.fromProductId("pro_subscription"))
        assertEquals(SubscriptionTier.ELITE, SubscriptionTier.fromProductId("elite_subscription"))
    }

    @Test
    fun testEntitlementState() {
        val entitlement = EntitlementState(
            tier = SubscriptionTier.PRO,
            purchaseToken = "test_token",
            isActive = true,
            expiryTimeMillis = System.currentTimeMillis() + 1000000,
            lastVerifiedMillis = System.currentTimeMillis()
        )

        assertTrue(entitlement.isActive)
        assertEquals(SubscriptionTier.PRO, entitlement.tier)
        assertEquals("test_token", entitlement.purchaseToken)
        assertNotNull(entitlement.expiryTimeMillis)
    }

    @Test
    fun testFreeEntitlement() {
        val entitlement = EntitlementState(tier = SubscriptionTier.FREE)
        
        assertFalse(entitlement.isActive)
        assertEquals(SubscriptionTier.FREE, entitlement.tier)
        assertNull(entitlement.purchaseToken)
    }
}
