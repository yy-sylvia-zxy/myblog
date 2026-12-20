package com.myblog.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.myblog.mapper.ExperienceMapper;
import com.myblog.model.Experience;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.NoSuchElementException;

@Service
public class ExperienceService {

    private final ExperienceMapper experienceMapper;

    public ExperienceService(ExperienceMapper experienceMapper) {
        this.experienceMapper = experienceMapper;
    }

    public List<Experience> findAll() {
        LambdaQueryWrapper<Experience> wrapper = new LambdaQueryWrapper<>();
        wrapper.orderByDesc(Experience::getYear)
                .orderByDesc(Experience::getId);
        return experienceMapper.selectList(wrapper);
    }

    public Experience getById(Long id) {
        Experience experience = experienceMapper.selectById(id);
        if (experience == null) {
            throw new NoSuchElementException("experience not found");
        }
        return experience;
    }

    public Experience create(Experience experience) {
        validate(experience);
        experience.setId(null);
        experience.setCreatedAt(LocalDateTime.now());
        experienceMapper.insert(experience);
        return experience;
    }

    public Experience update(Long id, Experience form) {
        Experience existing = getById(id);
        validate(form);

        existing.setYear(form.getYear());
        existing.setTitle(form.getTitle().trim());
        existing.setCategory(form.getCategory().trim());
        existing.setDescription(form.getDescription().trim());

        experienceMapper.updateById(existing);
        return existing;
    }

    public void delete(Long id) {
        int rows = experienceMapper.deleteById(id);
        if (rows == 0) {
            throw new NoSuchElementException("experience not found");
        }
    }

    private void validate(Experience experience) {
        if (experience.getYear() == null) {
            throw new IllegalArgumentException("year 不能为空");
        }
        if (experience.getYear() < 1900 || experience.getYear() > 2100) {
            throw new IllegalArgumentException("year 年份不合理");
        }
        if (isBlank(experience.getTitle())) {
            throw new IllegalArgumentException("title 不能为空");
        }
        if (isBlank(experience.getCategory())) {
            throw new IllegalArgumentException("category 不能为空");
        }
        if (isBlank(experience.getDescription())) {
            throw new IllegalArgumentException("description 不能为空");
        }
    }

    private boolean isBlank(String value) {
        return value == null || value.isBlank();
    }
}
