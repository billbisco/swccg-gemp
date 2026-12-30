package com.gempukku.swccgo.async.handler;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class DeployRequestHandlerTests {
    @Test
    public void OnlyThisMachineMayPauseOrResume() {
        assertTrue(DeployRequestHandler.local("127.0.0.1"));
        assertTrue(DeployRequestHandler.local("::1"));
        assertFalse(DeployRequestHandler.local("8.8.8.8"));
        assertFalse(DeployRequestHandler.local(""));
    }
}
