package com.blog.service;

import com.blog.entity.Tag;
import com.blog.mapper.TagMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class TagService {
    
    @Autowired
    private TagMapper tagMapper;
    
    public List<Tag> findAll() {
        return tagMapper.findAll();
    }
    
    public Tag findById(Long id) {
        return tagMapper.findById(id);
    }
    
    public Tag create(Tag tag) {
        tagMapper.insert(tag);
        return tag;
    }
    
    public Tag update(Tag tag) {
        tagMapper.update(tag);
        return tagMapper.findById(tag.getId());
    }
    
    public void delete(Long id) {
        tagMapper.deleteById(id);
    }
}
