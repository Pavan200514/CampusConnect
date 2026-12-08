package com.campusconnect.controller;

import com.campusconnect.entity.Department;
import com.campusconnect.service.DepartmentService;
import org.springframework.beans.factory.parsing.BeanDefinitionParsingException;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/departments")
public class DepartmentController {
    private final DepartmentService departmentService;
    public DepartmentController(DepartmentService departmentService, DepartmentService departmentService1){
        this.departmentService=departmentService;
    }

    @PostMapping
    public Department createDepartment(@RequestBody Department department){
        return departmentService.createDepartment(department);
    }
    @GetMapping
    public List<Department> getAllDepartment(){
        return departmentService.getAllDepartments();
    }
}
