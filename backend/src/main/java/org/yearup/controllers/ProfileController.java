package org.yearup.controllers;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.yearup.models.Profile;
import org.yearup.models.User;
import org.yearup.service.ProfileService;
import org.yearup.service.UserService;

import java.security.Principal;

@RestController
@RequestMapping("/profile")
@CrossOrigin
public class ProfileController {

    private ProfileService profileService;
    private UserService userService;

    @Autowired
    public ProfileController(ProfileService profileService, UserService userService) {
        this.profileService = profileService;
        this.userService = userService;
    }

    @GetMapping("")
    @PreAuthorize("hasRole('ROLE_ADMIN') || hasRole('ROLE_USER')")
    public Profile getProfile (Principal principal) {
        String userName = principal.getName();
        User user = this.userService.getByUserName(userName);
        int userId = user.getId();

        return this.profileService.getProfile(userId);
    }

    @PutMapping("")
    @PreAuthorize("hasRole('ROLE_ADMIN') || hasRole('ROLE_USER')")
    public ResponseEntity<Profile> updateProfile (@RequestBody Profile updatedProfile,
                                                  Principal principal) {
        String userName = principal.getName();
        User user = this.userService.getByUserName(userName);
        int userId = user.getId();

        Profile userProfile = this.profileService.updateProfile(userId, updatedProfile);
        if (userProfile == null) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(this.profileService.getProfile(userId));
        }
        return ResponseEntity.status(HttpStatus.OK).body(userProfile);
    }
}
