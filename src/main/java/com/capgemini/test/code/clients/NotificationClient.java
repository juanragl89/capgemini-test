package com.capgemini.test.code.clients;

import com.capgemini.test.code.dto.EmailRequest;
import com.capgemini.test.code.dto.SmsRequest;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

@FeignClient(name = "notificationClient", url = "${external.service.url}")
public interface NotificationClient {
    @PostMapping("/email")
    void sendEmail(@RequestBody EmailRequest request);

    @PostMapping("/sms")
    void sendSms(@RequestBody SmsRequest request);
}
