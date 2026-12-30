package com.pg.crypto.chain;

import com.pg.entity.CryptoCustodyAddress;
import com.pg.repository.CryptoCustodyAddressRepository;
import com.pg.crypto.CryptoCustodyAddressUtil;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/** Alchemy Address Activity 웹훅에 본사 수탁 EVM 주소 동기화(Notify API). */
@Component
public class CryptoChainWebhookAddressSyncScheduler {

    private static final Logger log = LoggerFactory.getLogger(CryptoChainWebhookAddressSyncScheduler.class);

    private final CryptoChainCredentialsService credentials;
    private final CryptoCustodyAddressRepository custodyAddressRepository;
    private final CryptoAlchemyNotifyClient alchemyNotifyClient;

    public CryptoChainWebhookAddressSyncScheduler(CryptoChainCredentialsService credentials,
                                                  CryptoCustodyAddressRepository custodyAddressRepository,
                                                  CryptoAlchemyNotifyClient alchemyNotifyClient) {
        this.credentials = credentials;
        this.custodyAddressRepository = custodyAddressRepository;
        this.alchemyNotifyClient = alchemyNotifyClient;
    }

    @Scheduled(fixedDelayString = "${pg.crypto.chain.webhook-sync-ms:21600000}", initialDelayString = "120000")
    public void syncAlchemyCustodyAddresses() {
        if (!credentials.isWebhookFastEnabled() || !credentials.isWatchEnabled()) {
            return;
        }
        String auth = credentials.alchemyNotifyAuthToken();
        Map<String, String> webhookIds = credentials.alchemyWebhookIdsByNetwork();
        if (auth.isBlank() || webhookIds.isEmpty()) {
            return;
        }
        List<String> evmAddresses = new ArrayList<>();
        for (CryptoCustodyAddress row : custodyAddressRepository.findAll()) {
            if (row == null || !"Y".equalsIgnoreCase(String.valueOf(row.getUseYn()))) {
                continue;
            }
            String net = row.getNetworkCode() != null ? row.getNetworkCode().trim().toUpperCase(Locale.ROOT) : "";
            if (!CryptoChainWatchRegistry.ALCHEMY_NETWORKS.contains(net)) {
                continue;
            }
            String addr = row.getAddress();
            if (CryptoCustodyAddressUtil.isUsableDepositAddress(addr)) {
                evmAddresses.add(addr.trim());
            }
        }
        if (evmAddresses.isEmpty()) {
            return;
        }
        int total = 0;
        for (Map.Entry<String, String> e : webhookIds.entrySet()) {
            if (e.getValue() == null || e.getValue().isBlank()) {
                continue;
            }
            total += alchemyNotifyClient.syncCustodyAddresses(auth, e.getValue(), evmAddresses);
        }
        if (total > 0) {
            log.info("alchemy webhook address sync: submitted {} address refs across {} webhooks",
                    evmAddresses.size(), webhookIds.size());
        }
    }
}