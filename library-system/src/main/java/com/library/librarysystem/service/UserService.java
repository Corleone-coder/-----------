package com.library.librarysystem.service;

import com.library.librarysystem.entity.SysUser;
import com.library.librarysystem.enums.Role;
import com.library.librarysystem.exception.BusinessException;
import com.library.librarysystem.repository.SysUserRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class UserService {

    private final SysUserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public UserService(SysUserRepository userRepository, PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    public List<SysUser> findAll() {
        return userRepository.findAll();
    }

    public SysUser getById(Long id) {
        return userRepository.findById(id).orElseThrow(() -> new BusinessException("账号不存在"));
    }

    @Transactional
    public SysUser create(String username, String rawPassword, Role role) {
        if (userRepository.existsByUsername(username)) {
            throw new BusinessException("账号已存在：" + username);
        }
        SysUser user = new SysUser();
        user.setUsername(username);
        user.setPasswordHash(passwordEncoder.encode(rawPassword));
        user.setRole(role);
        user.setEnabled(true);
        return userRepository.save(user);
    }

    @Transactional
    public void setEnabled(Long id, boolean enabled) {
        SysUser user = getById(id);
        user.setEnabled(enabled);
        userRepository.save(user);
    }

    @Transactional
    public void changePassword(Long id, String rawPassword) {
        SysUser user = getById(id);
        user.setPasswordHash(passwordEncoder.encode(rawPassword));
        userRepository.save(user);
    }
}
