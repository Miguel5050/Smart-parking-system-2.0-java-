package smartparking.client.controller;

import smartparking.client.SocketClient;
import smartparking.common.Request;
import smartparking.common.Response;
import smartparking.common.User;

import java.util.HashMap;
import java.util.Map;

public class LoginController {
    public User authenticate(String username, String password) throws Exception {
        Map<String, String> credentials = new HashMap<>();
        credentials.put("username", username);
        credentials.put("password", password);
        
        Request request = new Request("LOGIN", credentials);
        Response response = SocketClient.getInstance().sendRequest(request);
        
        if (response.isSuccess()) {
            return (User) response.getData();
        } else {
            throw new Exception(response.getMessage());
        }
    }
}
