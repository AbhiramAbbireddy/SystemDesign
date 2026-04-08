package com.abhiram.ratelimiterlb.controller;

import com.abhiram.ratelimiterlb.router.Router;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestTemplate;

@RestController
@RequestMapping("/api")
public class LoadBalancerController {

    private Router router=new Router();
    private RestTemplate rest=new RestTemplate();

    @GetMapping("/request")
    public String route(@RequestParam String userId){

        String node = router.getNode(userId);

        try {
            ResponseEntity<String> response = rest.getForEntity(
                    node + "/node/check?userId=" + userId,
                    String.class
            );

            return "User="+userId+
                    " | RoutedTo="+node+
                    " | Status="+response.getStatusCode()+
                    " | Result="+response.getBody();

        } catch (HttpClientErrorException e) {

            return "User="+userId+
                    " | RoutedTo="+node+
                    " | Status="+e.getStatusCode()+
                    " | Result=Rejected";
        }
    }
}
