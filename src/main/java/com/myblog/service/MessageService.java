package com.myblog.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.myblog.dto.PageResult;
import com.myblog.mapper.MessageMapper;
import com.myblog.model.Message;
import com.myblog.model.MessageRequest;
import com.myblog.repository.MessageRepository;
import org.springframework.stereotype.Service;
import java.util.List;
import java.util.Optional;


@Service
public class MessageService{
    private final MessageRepository repo;
    private final MessageMapper messageMapper;


    public MessageService(MessageRepository repo, MessageMapper messageMapper){// 构造器注入
        this.repo = repo;
        this.messageMapper = messageMapper;
    }

    public Message create(MessageRequest request){
        if(request.content == null || request.content.isBlank())
            throw new IllegalArgumentException("content must not be empty");// 校验：业务规则在这

        Message m = new Message();
        m.setContent(request.content);
        return repo.save(m); // id / createdAt 由仓库发号，访客说了不算

    }
    public PageResult<Message> search(String keyword,long page,long size){
        LambdaQueryWrapper<Message> qw = new LambdaQueryWrapper<>();

        if(keyword != null && !keyword.isBlank()){
            qw.like(Message::getContent, keyword);
        }

        qw.orderByDesc(Message::getCreatedAt);

        Page<Message> mpPage = messageMapper.selectPage(new Page<> (page,size),qw);
        return PageResult.of(mpPage);

    }

    public Optional<Message> findById(Long id){

        return repo.findById(id);
    }
}
