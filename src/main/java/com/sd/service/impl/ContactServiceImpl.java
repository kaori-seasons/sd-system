package com.sd.service.impl;

import com.sd.entity.Contact;
import com.sd.mapper.ContactMapper;
import com.sd.service.ContactService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class ContactServiceImpl implements ContactService {

    @Autowired
    private ContactMapper contactMapper;

    @Override
    public List<Contact> getContactsByCustomerId(Long customerId) {
        return contactMapper.selectByCustomerId(customerId);
    }

    @Override
    public Contact getContactById(Long id) {
        return contactMapper.selectById(id);
    }

    @Override
    @Transactional
    public void createContact(Contact contact) {
        contact.setCreatedTime(LocalDateTime.now());
        contact.setUpdatedTime(LocalDateTime.now());
        
        // 如果设置为主要联系人，需要将其他联系人设置为非主要
        if (contact.getIsPrimary() != null && contact.getIsPrimary() == 1) {
            // 这里可以添加逻辑将同一客户的其他联系人设置为非主要
        }
        
        contactMapper.insert(contact);
    }

    @Override
    @Transactional
    public void updateContact(Contact contact) {
        Contact existingContact = contactMapper.selectById(contact.getId());
        if (existingContact == null) {
            throw new RuntimeException("联系人不存在");
        }
        
        contact.setUpdatedTime(LocalDateTime.now());
        contactMapper.update(contact);
    }

    @Override
    @Transactional
    public void deleteContact(Long id) {
        Contact contact = contactMapper.selectById(id);
        if (contact == null) {
            throw new RuntimeException("联系人不存在");
        }
        
        contactMapper.deleteById(id);
    }
} 