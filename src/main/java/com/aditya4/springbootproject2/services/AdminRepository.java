package com.aditya4.springbootproject2.services;

import com.aditya4.springbootproject2.model.Admin;
import org.springframework.data.jpa.repository.JpaRepository;

public interface AdminRepository extends JpaRepository<Admin,String> {
}
