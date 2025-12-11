package com.billingapp.billing

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.billingapp.billing.model.EntitlementState
import com.billingapp.billing.model.SubscriptionTier
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "entitlements")

@Singleton
class EntitlementStore @Inject constructor(
    @ApplicationContext private val context: Context
) {
    private object Keys {
        val TIER = stringPreferencesKey("subscription_tier")
        val PURCHASE_TOKEN = stringPreferencesKey("purchase_token")
        val IS_ACTIVE = booleanPreferencesKey("is_active")
        val EXPIRY_TIME = longPreferencesKey("expiry_time")
        val LAST_VERIFIED = longPreferencesKey("last_verified")
    }

    val entitlementFlow: Flow<EntitlementState> = context.dataStore.data.map { preferences ->
        EntitlementState(
            tier = SubscriptionTier.valueOf(
                preferences[Keys.TIER] ?: SubscriptionTier.FREE.name
            ),
            purchaseToken = preferences[Keys.PURCHASE_TOKEN],
            isActive = preferences[Keys.IS_ACTIVE] ?: false,
            expiryTimeMillis = preferences[Keys.EXPIRY_TIME],
            lastVerifiedMillis = preferences[Keys.LAST_VERIFIED] ?: 0L
        )
    }

    suspend fun updateEntitlement(entitlement: EntitlementState) {
        context.dataStore.edit { preferences ->
            preferences[Keys.TIER] = entitlement.tier.name
            preferences[Keys.PURCHASE_TOKEN] = entitlement.purchaseToken ?: ""
            preferences[Keys.IS_ACTIVE] = entitlement.isActive
            entitlement.expiryTimeMillis?.let { preferences[Keys.EXPIRY_TIME] = it }
            preferences[Keys.LAST_VERIFIED] = entitlement.lastVerifiedMillis
        }
    }

    suspend fun clearEntitlement() {
        updateEntitlement(EntitlementState(tier = SubscriptionTier.FREE))
    }
}
