package com.pg.crypto.chain;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;

/**
 * 본사·가맹이 허용할 「자동 온체인 입금 감시」 가능 네트워크 레지스트리.
 */
public final class CryptoChainWatchRegistry {

    private CryptoChainWatchRegistry() {
    }

    public enum Provider {
        ALCHEMY,
        TRONGRID,
        HELIUS,
        TONAPI,
        NEARBLOCKS,
        MANUAL
    }

    public static final Set<String> ALCHEMY_NETWORKS = Set.of(
            "ERC20", "BEP20", "BASE", "POLYGON", "ARBITRUM", "OPTIMISM", "AVAXC", "OPBNB");

    public static final Set<String> TRONGRID_NETWORKS = Set.of("TRC20");

    public static final Set<String> HELIUS_NETWORKS = Set.of("SOL");

    public static final Set<String> TONAPI_NETWORKS = Set.of("TON");

    public static final Set<String> NEARBLOCKS_NETWORKS = Set.of("NEAR");

    public static final Set<String> MANUAL_NETWORKS = Set.of();

    public static Provider providerOf(String networkCode) {
        String n = nz(networkCode).toUpperCase(Locale.ROOT);
        if (ALCHEMY_NETWORKS.contains(n)) {
            return Provider.ALCHEMY;
        }
        if (TRONGRID_NETWORKS.contains(n)) {
            return Provider.TRONGRID;
        }
        if (HELIUS_NETWORKS.contains(n)) {
            return Provider.HELIUS;
        }
        if (TONAPI_NETWORKS.contains(n)) {
            return Provider.TONAPI;
        }
        if (NEARBLOCKS_NETWORKS.contains(n)) {
            return Provider.NEARBLOCKS;
        }
        return Provider.MANUAL;
    }

    public static boolean isAutoWatchNetwork(String networkCode) {
        return providerOf(networkCode) != Provider.MANUAL;
    }

    public static List<Map<String, Object>> summaryForAdmin() {
        return List.of(
                row(Provider.ALCHEMY, ALCHEMY_NETWORKS,
                        "Ethereum·BSC·opBNB·Base·Polygon·Arbitrum·Optimism·Avalanche C (Alchemy EVM) — Address Activity 웹훅 푸시(무료 5개·CU) + 30초 폴링"),
                row(Provider.TRONGRID, TRONGRID_NETWORKS, "TRON USDT TRC20 — 폴링(공개 웹훅 없음)"),
                row(Provider.HELIUS, HELIUS_NETWORKS, "Solana USDC·USDT SPL — Helius 웹훅 푸시(무료 1M credits) + 폴링"),
                row(Provider.TONAPI, TONAPI_NETWORKS, "TON USDT·USDC Jetton (TonAPI) — 폴링"),
                row(Provider.NEARBLOCKS, NEARBLOCKS_NETWORKS, "NEAR USDC 등 NEP-141 (NearBlocks) — 폴링"));
    }

    private static Map<String, Object> row(Provider p, Set<String> nets, String desc) {
        Map<String, Object> m = new LinkedHashMap<>();
        m.put("provider", p.name());
        m.put("networkCodes", String.join(",", nets.stream().sorted().toList()));
        m.put("description", desc);
        return m;
    }

    private static String nz(String s) {
        return s == null ? "" : s.trim();
    }
}