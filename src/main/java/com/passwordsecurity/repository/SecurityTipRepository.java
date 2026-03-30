package com.passwordsecurity.repository;

import com.passwordsecurity.model.SecurityTip;
import org.springframework.data.jpa.repository.JpaRepository;

public interface SecurityTipRepository extends JpaRepository<SecurityTip, Long> {
}
