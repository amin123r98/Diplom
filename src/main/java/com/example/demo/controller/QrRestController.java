package com.example.demo.controller;

import com.example.demo.service.QrService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
public class QrRestController {

    private final QrService qrService;

    // Этот эндпоинт будет вызывать JavaScript каждую 15 секунду
    @GetMapping("/api/qr/token/{lessonId}")
    public String getNewQrToken(@PathVariable Long lessonId) {
        return qrService.generateQrToken(lessonId);
    }
}