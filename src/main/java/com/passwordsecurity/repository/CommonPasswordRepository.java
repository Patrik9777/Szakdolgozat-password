package com.passwordsecurity.repository;

import com.passwordsecurity.model.CommonPassword;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CommonPasswordRepository extends JpaRepository<CommonPassword, Long> {
}
