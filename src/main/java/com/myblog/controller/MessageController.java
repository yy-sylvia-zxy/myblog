package com.myblog.controller;

import com.myblog.model.Message;
import com.myblog.model.MessageRequest;
import com.myblog.service.MessageService;
import org.springframework.web.bind.annotation.*;
import java.util.List;
import com.myblog.dto.PageResult;


@RestController
public class MessageController{
    private final MessageService messageService;

    public MessageController(MessageService messageService){
        this.messageService = messageService;
    }

    @PostMapping("/w04/messages")
    public Message create(@RequestBody MessageRequest request){
        return messageService.create(request);
    }


    @GetMapping("/w04/messages/{id}")
    public Message one(@PathVariable Long id){
        return messageService.findById(id).orElse(null);
    }

    @GetMapping("/w04/messages")
    public PageResult<Message> List(
            @RequestParam(required = false) String keyword,
            @RequestParam(defaultValue = "1") long page,
            @RequestParam(defaultValue = "5") long size){
        return messageService.search(keyword,page,size);
    }

}