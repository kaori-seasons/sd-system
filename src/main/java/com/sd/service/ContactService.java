package com.sd.service;

import com.sd.entity.Contact;
import java.util.List;

public interface ContactService {
    
    /**
     * 根据客户ID查询联系人列表
     */
    List<Contact> getContactsByCustomerId(Long customerId);
    
    /**
     * 根据ID查询联系人
     */
    Contact getContactById(Long id);
    
    /**
     * 创建联系人
     */
    void createContact(Contact contact);
    
    /**
     * 更新联系人
     */
    void updateContact(Contact contact);
    
    /**
     * 删除联系人
     */
    void deleteContact(Long id);
} 