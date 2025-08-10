package com.sd.controller;

import com.sd.common.Result;
import com.sd.entity.Contact;
import com.sd.service.ContactService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/contacts")
@CrossOrigin
public class ContactController {

    @Autowired
    private ContactService contactService;

    /**
     * 根据客户ID查询联系人列表
     */
    @GetMapping("/customer/{customerId}")
    public Result<List<Contact>> getContactsByCustomerId(@PathVariable Long customerId) {
        try {
            List<Contact> contacts = contactService.getContactsByCustomerId(customerId);
            return Result.success(contacts);
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    /**
     * 根据ID查询联系人
     */
    @GetMapping("/{id}")
    public Result<Contact> getContactById(@PathVariable Long id) {
        try {
            Contact contact = contactService.getContactById(id);
            if (contact == null) {
                return Result.error("联系人不存在");
            }
            return Result.success(contact);
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    /**
     * 创建联系人
     */
    @PostMapping
    public Result<Void> createContact(@RequestBody Contact contact) {
        try {
            contactService.createContact(contact);
            return Result.success();
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    /**
     * 更新联系人
     */
    @PutMapping("/{id}")
    public Result<Void> updateContact(@PathVariable Long id, @RequestBody Contact contact) {
        try {
            contact.setId(id);
            contactService.updateContact(contact);
            return Result.success();
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    /**
     * 删除联系人
     */
    @DeleteMapping("/{id}")
    public Result<Void> deleteContact(@PathVariable Long id) {
        try {
            contactService.deleteContact(id);
            return Result.success();
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }
} 