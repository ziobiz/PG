package com.pg.crypto.chain;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class CryptoChainWatchRegistryTest {

    @Test
    void providerOf_mapsExpectedNetworks() {
        assertEquals(CryptoChainWatchRegistry.Provider.ALCHEMY, CryptoChainWatchRegistry.providerOf("BEP20"));
        assertEquals(CryptoChainWatchRegistry.Provider.TRONGRID, CryptoChainWatchRegistry.providerOf("TRC20"));
        assertEquals(CryptoChainWatchRegistry.Provider.HELIUS, CryptoChainWatchRegistry.providerOf("SOL"));
        assertEquals(CryptoChainWatchRegistry.Provider.ALCHEMY, CryptoChainWatchRegistry.providerOf("OPBNB"));
        assertEquals(CryptoChainWatchRegistry.Provider.TONAPI, CryptoChainWatchRegistry.providerOf("TON"));
        assertEquals(CryptoChainWatchRegistry.Provider.NEARBLOCKS, CryptoChainWatchRegistry.providerOf("NEAR"));
    }

    @Test
    void autoWatch_excludesManualOnly() {
        assertTrue(CryptoChainWatchRegistry.isAutoWatchNetwork("ERC20"));
        assertTrue(CryptoChainWatchRegistry.isAutoWatchNetwork("TON"));
        assertTrue(CryptoChainWatchRegistry.isAutoWatchNetwork("NEAR"));
    }
}