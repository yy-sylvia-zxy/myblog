package com.myblog.controller;
import com.myblog.model.MessageRequest;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;


//@RestController
public class W04ListeningController {

    private final java.util.List<MessageRequest> messages = new java.util.ArrayList<>();



    @PostMapping("/w04/messages")
    public MessageRequest create(@RequestBody MessageRequest request){
        messages.add(request);//←把这句话收进列表
        return request;// ← 再回显给访客看
    }

    //1.列出所有听到的消息
    @GetMapping("/w04/messages")
    public java.util.List<MessageRequest> all(){
        return messages;
    }

    //2.按位置取一条（@PathVariable：从 URL 路径里取参数）
    @GetMapping("/w04/messages/{index}")
    public MessageRequest one(@PathVariable int index){
    return messages.get(index);
    }






}
