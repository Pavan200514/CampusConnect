package com.campusconnect.service;

import com.campusconnect.dto.StaffCreateRequest;
import com.campusconnect.dto.UserResponse;
import com.campusconnect.entity.User;
import com.campusconnect.repository.UserRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import java.util.List;
import java.util.stream.Collectors;
import java.util.Locale;

@Service
public class AdminService {
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public AdminService(UserRepository userRepository,
                        PasswordEncoder passwordEncoder){
        this.userRepository=userRepository;
        this.passwordEncoder=passwordEncoder;
    }
    public UserResponse createStaff(StaffCreateRequest request){
        String email=request.getEmail()
                .trim()
                .toLowerCase(Locale.ROOT);
        if(userRepository.findByEmail(email).isPresent()){
            throw new IllegalArgumentException(
                    "Email is already registered");
        }
        User staff=new User();
        staff.setName(request.getName());
        staff.setEmail(email);
        staff.setPasswordHash(
                passwordEncoder.encode(request.getPassword()));
        staff.setRole("STAFF");
        User savedStaff=userRepository.save(staff);
        return new UserResponse(
                savedStaff.getId(),
                savedStaff.getName(),
                savedStaff.getEmail(),
                savedStaff.getRole()
        );
    }
    public List<UserResponse> getAllStaff() {

        List<User> staffMembers = userRepository.findByRole("STAFF");

        return staffMembers.stream()
                .map(staff -> new UserResponse(
                        staff.getId(),
                        staff.getName(),
                        staff.getEmail(),
                        staff.getRole()
                ))
                .collect(Collectors.toList());
    }
}