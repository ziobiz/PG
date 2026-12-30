package com.pg.crypto.chain;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class CryptoEvmJsonRpcClientAlchemyNetworkTest {

    @Test
    void bep20UsesBnbMainnetAlchemyHost() throws Exception {
        var method = CryptoEvmJsonRpcClient.class.getDeclaredMethod("alchemyNetwork", String.class);
        method.setAccessible(true);
        assertEquals("bnb-mainnet", method.invoke(null, "BEP20"));
        assertEquals("opbnb-mainnet", method.invoke(null, "OPBNB"));
        assertEquals("eth-mainnet", method.invoke(null, "ERC20"));
    }
}