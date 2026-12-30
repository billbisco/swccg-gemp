package com.gempukku.swccgo.async.handler;

import com.alibaba.fastjson.JSON;
import com.gempukku.swccgo.async.HttpProcessingException;
import com.gempukku.swccgo.async.ResponseWriter;
import com.gempukku.swccgo.hall.HallServer;
import io.netty.handler.codec.http.HttpMethod;
import io.netty.handler.codec.http.HttpRequest;

import java.lang.reflect.Type;
import java.net.InetAddress;
import java.util.Map;

/**
 * Play deploy control. GET /deploy/notice is public so the hall and the game page can show the pause.
 * POST /deploy/pause, GET /deploy/status and POST /deploy/resume answer only a caller on this machine.
 */
public class DeployRequestHandler extends SwccgoServerRequestHandler implements UriRequestHandler {
    private final HallServer _hallServer;

    public DeployRequestHandler(Map<Type, Object> context) {
        super(context);
        _hallServer = extractObject(context, HallServer.class);
    }

    @Override
    public void handleRequest(String uri, HttpRequest request, Map<Type, Object> context, ResponseWriter responseWriter, String remoteIp) throws Exception {
        if (uri.equals("/notice") && request.method() == HttpMethod.GET) {
            responseWriter.writeJsonResponse(JSON.toJSONString(_hallServer.deployNotice()));
            return;
        }
        if (!local(remoteIp))
            throw new HttpProcessingException(403);
        if (uri.equals("/status") && request.method() == HttpMethod.GET) {
            responseWriter.writeJsonResponse(JSON.toJSONString(_hallServer.deployStatus()));
        } else if (uri.equals("/pause") && request.method() == HttpMethod.POST) {
            _hallServer.pauseForDeploy();
            responseWriter.writeJsonResponse(JSON.toJSONString(_hallServer.deployStatus()));
        } else if (uri.equals("/resume") && request.method() == HttpMethod.POST) {
            _hallServer.setOperational();
            responseWriter.writeJsonResponse(JSON.toJSONString(_hallServer.deployStatus()));
        } else {
            throw new HttpProcessingException(404);
        }
    }

    static boolean local(String remoteIp) {
        if (remoteIp == null || remoteIp.isEmpty())
            return false;
        try {
            InetAddress address = InetAddress.getByName(remoteIp);
            return address.isLoopbackAddress();
        } catch (Exception exp) {
            return false;
        }
    }
}
