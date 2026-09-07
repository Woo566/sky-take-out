package com.sky.service.impl;

import com.sky.context.BaseContext;
import com.sky.entity.AddressBook;
import com.sky.mapper.AddressBookMapper;
import com.sky.service.AddressBookService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class AddressBookServiceImpl implements AddressBookService {

    @Autowired
    private AddressBookMapper addressBookMapper;

    @Override
    public void add(AddressBook addressBook) {
        // 从当前登录上下文取用户id,前端不传,防止伪造
        Long userId = BaseContext.getCurrentId();
        addressBook.setUserId(userId);
        // 如果新地址被标记为默认,先把该用户所有已有地址的默认标志清 0,保证唯一性
        if (addressBook.getIsDefault() != null && addressBook.getIsDefault() == 1) {
            addressBookMapper.updateDefaultByUserId(userId, 0);
        }
        addressBookMapper.insert(addressBook);
    }

    @Override
    public List<AddressBook> list() {
        // 只查当前登录用户自己的地址
        return addressBookMapper.list(BaseContext.getCurrentId());
    }

    @Override
    public AddressBook findById(Long id) {
        AddressBook addressBook = addressBookMapper.findById(id);
        // 查不到说明 id 无效,抛出业务异常给前端
        if (addressBook == null) {
            throw new com.sky.exception.AddressBookBusinessException("地址不存在");
        }
        return addressBook;
    }

    @Override
    public void update(AddressBook addressBook) {
        // 补 userId,update SQL 的 WHERE 带 and user_id = ?,防止越权修改别人的地址
        addressBook.setUserId(BaseContext.getCurrentId());
        // 同上:设为默认前先清掉其他默认
        if (addressBook.getIsDefault() != null && addressBook.getIsDefault() == 1) {
            addressBookMapper.updateDefaultByUserId(addressBook.getUserId(), 0);
        }
        addressBookMapper.update(addressBook);
    }

    @Override
    public void deleteById(Long id) {
        // delete SQL 的 WHERE 也带 user_id,防止越权
        addressBookMapper.deleteById(id);
    }

    @Override
    public AddressBook findDefault() {
        // 查当前用户 is_default = 1 的那一条,没有则返回 null
        return addressBookMapper.findDefault(BaseContext.getCurrentId());
    }

    @Override
    @Transactional
    public void setDefault(Long id) {
        Long userId = BaseContext.getCurrentId();
        // 第一步:把该用户所有地址的默认标志清 0
        addressBookMapper.updateDefaultByUserId(userId, 0);
        // 第二步:把目标地址设为默认
        // 两步必须在同一事务内,否则中途失败会出现多个默认地址
        AddressBook addressBook = AddressBook.builder()
                .id(id)
                .userId(userId)
                .isDefault(1)
                .build();
        addressBookMapper.update(addressBook);
    }
}