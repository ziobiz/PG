package com.pg.crypto.chain;

import java.util.LinkedHashMap;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;

/** Alchemy Notify 네트워크 코드 ↔ ICOPAY 네트워크 코드 */
public final class CryptoAlchemyWebhookNetworks {

    private static final Map<String, String> ALCHEMY_TO_ICOPAY = Map.ofEntries(
            Map.entry("ETH_MAINNET", "ERC20"),
            Map.entry("MATIC_MAINNET", "POLYGON"),
            Map.entry("POLYGON_MAINNET", "POLYGON"),
            Map.entry("ARB_MAINNET", "ARBITRUM"),
            Map.entry("OPT_MAINNET", "OPTIMISM"),
            Map.entry("BASE_MAINNET", "BASE"),
            Map.entry("AVAX_MAINNET", "AVAXC"),
            Map.entry("BNB_MAINNET", "BEP20"),
            Map.entry("OPBNB_MAINNET", "OPBNB"));

    private CryptoAlchemyWebhookNetworks() {
    }

    public static Optional<String> toIcopayNetwork(String alchemyNetwork) {
        if (alchemyNetwork == null || alchemyNetwork.isBlank()) {
            return Optional.empty();
        }
        String u = alchemyNetwork.trim().toUpperCase(Locale.ROOT);
        String mapped = ALCHEMY_TO_ICOPAY.get(u);
        if (mapped != null) {
            return Optional.of(mapped);
        }
        for (Map.Entry<String, String> e : ALCHEMY_TO_ICOPAY.entrySet()) {
            if (u.contains(e.getKey().replace("_MAINNET", ""))) {
                return Optional.of(e.getValue());
            }
        }
        return Optional.empty();
    }

    /** Address Activity 웹훅 생성 시 Alchemy CHAIN 네트워크 라벨 */
    public static String alchemyNetworkLabel(String icopayNetworkCode) {
        String n = icopayNetworkCode == null ? "" : icopayNetworkCode.trim().toUpperCase(Locale.ROOT);
        return switch (n) {
            case "ERC20" -> "ETH_MAINNET";
            case "POLYGON" -> "MATIC_MAINNET";
            case "ARBITRUM" -> "ARB_MAINNET";
            case "OPTIMISM" -> "OPT_MAINNET";
            case "BASE" -> "BASE_MAINNET";
            case "AVAXC" -> "AVAX_MAINNET";
            case "BEP20" -> "BNB_MAINNET";
            case "OPBNB" -> "OPBNB_MAINNET";
            default -> null;
        };
    }

    public static Map<String, String> defaultWebhookIdTemplate() {
        Map<String, String> m = new LinkedHashMap<>();
        for (String net : CryptoChainWatchRegistry.ALCHEMY_NETWORKS) {
            m.put(net, "");
        }
        return m;
    }
}