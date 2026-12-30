package com.pg.controller.api;

import com.pg.crypto.chain.CryptoChainWebhookIngressService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/** 공개 온체인 입금 웹훅 (Alchemy·Helius). 폴링 감시와 병행. */
@RestController
@RequestMapping("/api/pay/crypto/chain-webhook")
public class ApiCryptoChainWebhookController {

    private static final Logger log = LoggerFactory.getLogger(ApiCryptoChainWebhookController.class);

    private final CryptoChainWebhookIngressService ingressService;

    public ApiCryptoChainWebhookController(CryptoChainWebhookIngressService ingressService) {
        this.ingressService = ingressService;
    }

    @PostMapping("/alchemy")
    public ResponseEntity<String> alchemy(
            @RequestBody(required = false) byte[] body,
            @RequestHeader(value = "X-Alchemy-Signature", required = false) String signature) {
        byte[] raw = body != null ? body : new byte[0];
        if (!ingressService.verifyAlchemySignature(raw, signature)) {
            return ResponseEntity.status(401).body("invalid signature");
        }
        int n = ingressService.handleAlchemyPayload(raw);
        if (n > 0) {
            log.info("alchemy webhook: confirmed {} deposit(s)", n);
        }
        return ResponseEntity.ok("ok");
    }

    @PostMapping("/helius")
    public ResponseEntity<String> helius(
            @RequestBody(required = false) byte[] body,
            @RequestHeader(value = "Authorization", required = false) String authorization) {
        byte[] raw = body != null ? body : new byte[0];
        if (!ingressService.verifyHeliusAuth(authorization)) {
            return ResponseEntity.status(401).body("invalid auth");
        }
        int n = ingressService.handleHeliusPayload(raw);
        if (n > 0) {
            log.info("helius webhook: confirmed {} deposit(s)", n);
        }
        return ResponseEntity.ok("ok");
    }
}