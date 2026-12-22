package com.library.librarysystem.service;

import com.library.librarysystem.entity.Reader;
import com.library.librarysystem.entity.SysUser;
import com.library.librarysystem.enums.Role;
import com.library.librarysystem.exception.BusinessException;
import com.library.librarysystem.repository.ReaderRepository;
import com.library.librarysystem.repository.SysUserRepository;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

@Service
public class CurrentUserService {

    private final SysUserRepository userRepository;
    private final ReaderRepository readerRepository;

    public CurrentUserService(SysUserRepository userRepository, ReaderRepository readerRepository) {
        this.userRepository = userRepository;
        this.readerRepository = readerRepository;
    }

    public SysUser currentUser() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null || auth.getName() == null || "anonymousUser".equals(auth.getName())) {
            throw new BusinessException("请先登录");
        }
        return userRepository.findByUsername(auth.getName())
                .orElseThrow(() -> new BusinessException("当前账号不存在"));
    }

    public boolean isAdmin() {
        return currentUser().getRole() == Role.ADMIN;
    }

    public boolean isLibrarian() {
        Role role = currentUser().getRole();
        return role == Role.LIBRARIAN || role == Role.ADMIN;
    }

    /** 返回当前账号关联的读者档案；管理员账号可能没有关联档案。 */
    public Reader currentReader() {
        SysUser user = currentUser();
        return readerRepository.findByUserId(user.getId())
                .orElseThrow(() -> new BusinessException("当前账号未关联读者档案，请联系管理员"));
    }

    public Long currentReaderId() {
        return currentReader().getId();
    }
}
