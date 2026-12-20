package com.myblog.controller;

import com.myblog.dto.Result;
import com.myblog.model.Experience;
import com.myblog.service.ExperienceService;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("experiences")
public class ExperienceController {

    private final ExperienceService experienceService;

    public ExperienceController(ExperienceService experienceService) {
        this.experienceService = experienceService;
    }

    @GetMapping
    public Result<List<Experience>> list() {
        return Result.ok(experienceService.findAll());
    }

    @GetMapping("/{id}")
    public Result<Experience> getOne(@PathVariable Long id) {
        return Result.ok(experienceService.getById(id));
    }

    @PostMapping
    public Result<Experience> create(@RequestBody Experience experience) {
        return Result.ok(experienceService.create(experience));
    }

    @PutMapping("/{id}")
    public Result<Experience> update(
            @PathVariable Long id,
            @RequestBody Experience experience) {
        return Result.ok(experienceService.update(id, experience));
    }

    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        experienceService.delete(id);
        return Result.ok(null);
    }
}
