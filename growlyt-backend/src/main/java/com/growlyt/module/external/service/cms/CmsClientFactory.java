package com.growlyt.module.external.service.cms;

import com.growlyt.common.exception.BusinessException;
import com.growlyt.module.external.entity.ExternalSiteType;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * Factory for creating CMS clients based on platform type.
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class CmsClientFactory {

    private final List<CmsClient> cmsClients;
    private Map<String, CmsClient> clientMap;

    /**
     * Get CMS client for a specific platform type.
     */
    public CmsClient getClient(ExternalSiteType cmsType) {
        return getClient(cmsType.name());
    }

    /**
     * Get CMS client for a specific platform type string.
     */
    public CmsClient getClient(String cmsType) {
        initClientMapIfNeeded();

        CmsClient client = clientMap.get(cmsType);
        if (client == null) {
            // Fall back to custom webhook client for unknown types
            client = clientMap.get(ExternalSiteType.CUSTOM.name());
        }
        if (client == null) {
            throw new BusinessException("UNSUPPORTED_CMS", "No client available for CMS type: " + cmsType);
        }
        return client;
    }

    /**
     * Check if a CMS type is supported.
     */
    public boolean isSupported(String cmsType) {
        initClientMapIfNeeded();
        return clientMap.containsKey(cmsType);
    }

    /**
     * Get list of supported CMS types.
     */
    public List<String> getSupportedTypes() {
        initClientMapIfNeeded();
        return List.copyOf(clientMap.keySet());
    }

    private void initClientMapIfNeeded() {
        if (clientMap == null) {
            clientMap = cmsClients.stream()
                    .collect(Collectors.toMap(
                            CmsClient::getCmsType,
                            Function.identity()
                    ));
            log.info("Initialized CMS client factory with {} clients: {}",
                    clientMap.size(), clientMap.keySet());
        }
    }
}
